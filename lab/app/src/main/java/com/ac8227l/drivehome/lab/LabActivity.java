package com.ac8227l.drivehome.lab;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.media.session.MediaController;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import com.ac8227l.drivehome.lab.actions.*;
import com.ac8227l.drivehome.lab.audio.AudioPort;
import com.ac8227l.drivehome.lab.audio.MuteRestore;
import com.ac8227l.drivehome.lab.diagnostics.*;
import com.ac8227l.drivehome.lab.media.AndroidSessionBackend;
import com.ac8227l.drivehome.lab.ui.*;
import java.io.*;
import java.util.*;

public class LabActivity extends Activity implements LabController.Host {
    private LabEnvironment environment;private LabController controller;private SkinView skin;private LabPreferences preferences;
    private ActivityLauncher launcher;private AlertDialog dialog;private final Handler handler=new Handler(Looper.getMainLooper());
    private JancarDiagnostic jancar;private MuteRestore mute;private String pendingReport;private TextView diagnosticText;
    private final Runnable diagnosticRefresh=new Runnable(){public void run(){if(diagnosticText!=null&&dialog!=null&&dialog.isShowing()){diagnosticText.setText(diagnosticPanelText());handler.postDelayed(this,750);}}};
    private final Runnable clock=new Runnable(){public void run(){render();handler.postDelayed(this,30000);}};
    protected LabEnvironment createEnvironment(){return EnvironmentFactory.create(this);}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        environment=createEnvironment();preferences=new LabPreferences(this);launcher=new ActivityLauncher(this);controller=new LabController(environment,this);mute=new MuteRestore(environment.audio());jancar=new JancarDiagnostic(createDiagnosticEndpoint());loadSkin(preferences.skin());applyNight();
    }
    protected JancarDiagnostic.Endpoint createDiagnosticEndpoint(){return DiagnosticFactory.create(this);}
    public JancarDiagnostic jancarDiagnostic(){return jancar;}
    public String diagnosticReport(){return DiagnosticReport.create(this,jancar.snapshot(),controller.state(),environment.audio().read());}
    private String diagnosticPanelText(){JancarDiagnostic.Snapshot s=jancar.snapshot();return getString(R.string.diagnostic_status,s.state,s.source,s.playback,s.callbacks,s.title,s.artist,s.art,s.error,s.cleanup)+"\n\n"+diagnosticReport();}
    public LabController controller(){return controller;}public LabEnvironment environment(){return environment;}public SkinView skin(){return skin;}
    public void loadSkin(String id){
        if(!"reference".equals(id)&&!"split".equals(id))throw new IllegalArgumentException("Skin whitelist");
        try(InputStream input=getAssets().open("skins/"+id+".json")){
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buffer=new byte[4096];int n;while((n=input.read(buffer))!=-1){bytes.write(buffer,0,n);if(bytes.size()>SkinSpec.MAX_BYTES)throw new IllegalArgumentException("Skin too large");}
            SkinSpec spec=SkinSpec.parse(bytes.toString("UTF-8"));if(!id.equals(spec.id))throw new IllegalArgumentException("Skin id mismatch");
            skin=new SkinView(this,spec,controller);setContentView(skin);preferences.skin(id);render();
        }catch(IOException|IllegalArgumentException e){throw new IllegalStateException("Bundled skin unavailable",e);}
    }
    @Override protected void onStart(){super.onStart();controller.start();}
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(clock);handler.post(clock);}
    @Override protected void onPause(){handler.removeCallbacks(clock);dismissDialog();super.onPause();}
    @Override protected void onStop(){jancar.stop();controller.stop();super.onStop();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);jancar.close();controller.stop();dismissDialog();super.onDestroy();}
    @Override public void render(){if(skin!=null)skin.update(environment.scenarioName());}
    private void dismissDialog(){handler.removeCallbacks(diagnosticRefresh);diagnosticText=null;if(dialog!=null){dialog.dismiss();dialog=null;}}
    private void show(AlertDialog value){dismissDialog();dialog=value;dialog.show();}
    protected boolean openTarget(String pkg,String cls){return launcher.open(pkg,cls);}
    private void target(String pkg,String cls){if(!openTarget(pkg,cls))message("Aplicación no disponible o acceso no permitido");}
    private void message(String message){Toast.makeText(this,message,Toast.LENGTH_SHORT).show();controller.diagnostics.record(message);}
    @Override public void open(Action action){
        switch(action){
            case OPEN_MUSIC:target("com.jancar.music","com.jancar.music.activity.MainActivity");break;
            case OPEN_RADIO:target("com.jancar.radio","com.jancar.radio.activity.RadioMainActivity");break;
            case OPEN_BLUETOOTH:target("com.jancar.bluetooth","com.jancar.bluetooth.ui.MainActivity");break;
            case OPEN_NAVIGATION:target("com.google.android.apps.maps",null);break;
            case DRAWER:drawer();break;
            case VOLUME:volume();break;
            case CHANGE_SKIN:loadSkin("reference".equals(preferences.skin())?"split":"reference");break;
            case SOURCE:sourcePicker();break;
            case SCENARIOS:scenarioPicker();break;
            case TOOLS:tools();break;
            default:break;
        }
    }
    public void scenarioPicker(){
        String[] scenarios=environment.scenarios();if(scenarios.length==0)return;
        show(new AlertDialog.Builder(this).setTitle("SIMULACIÓN · escenario de prueba").setItems(scenarios,(d,i)->{environment.scenario(scenarios[i]);render();}).setNegativeButton("Cerrar",null).create());
    }
    public void sourcePicker(){
        if(BuildConfig.SIMULATION){scenarioPicker();return;}
        if(!(environment.media() instanceof AndroidSessionBackend))return;
        AndroidSessionBackend backend=(AndroidSessionBackend)environment.media();List<MediaController> sessions=backend.discover();
        if(sessions.isEmpty()){show(new AlertDialog.Builder(this).setTitle("Sesiones Android").setMessage("No hay sesiones accesibles. Podés revisar el acceso a notificaciones en Herramientas. Tener acceso no garantiza metadatos OEM.").setPositiveButton("Cerrar",null).create());return;}
        String[] labels=new String[sessions.size()];for(int i=0;i<labels.length;i++)labels[i]=sessions.get(i).getPackageName()+" · sesión "+(i+1);
        show(new AlertDialog.Builder(this).setTitle("Elegir sesión explícitamente").setItems(labels,(d,i)->backend.select(sessions.get(i))).setNegativeButton("Cancelar",null).create());
    }
    public void volume(){
        AudioPort.Volume value=environment.audio().read();LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(30,18,30,18);
        TextView label=new TextView(this);label.setText(getString(R.string.volume_scope,value.scope,value.current,value.max));label.setTextSize(18);panel.addView(label);
        SeekBar slider=new SeekBar(this);slider.setTag("volume-slider");slider.setMax(value.max);slider.setProgress(value.current);slider.setEnabled(value.max>0);panel.addView(slider,new LinearLayout.LayoutParams(-1,70));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int p,boolean fromUser){if(!fromUser)return;if(!environment.audio().set(p))message("No se pudo ajustar volumen");AudioPort.Volume actual=environment.audio().read();label.setText(getString(R.string.volume_scope,actual.scope,actual.current,actual.max));b.setProgress(actual.current);}});
        TextView scope=new TextView(this);scope.setText(R.string.volume_warning);panel.addView(scope);
        LinearLayout buttons=new LinearLayout(this);Button silence=new Button(this),restore=new Button(this);silence.setText(R.string.mute_music);restore.setText(R.string.restore_music);silence.setTag("mute");restore.setTag("restore");buttons.addView(silence);buttons.addView(restore);panel.addView(buttons);
        Runnable readBack=()->{AudioPort.Volume actual=environment.audio().read();label.setText(getString(R.string.volume_readback,actual.scope,actual.current,actual.max,actual.muted));slider.setProgress(actual.current);restore.setEnabled(mute.canRestore());};
        silence.setOnClickListener(v->{if(!mute.mute())message("No se pudo silenciar o ya estaba silenciado");readBack.run();});restore.setOnClickListener(v->{if(!mute.restore())message("Sin restauracion segura: volumen externo cambiado o fallo");readBack.run();});readBack.run();
        show(new AlertDialog.Builder(this).setTitle("Volumen multimedia").setView(panel).setPositiveButton("Cerrar",null).create());
    }
    private void applyNight(){WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=preferences.night()?.22f:WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;getWindow().setAttributes(p);}
    public void tools(){
        String[] labels={"Cambiar carátula propia","Modo nocturno de esta ventana","Ecualizador / ajustes de audio disponibles","Ajustes Android","Acceso a sesiones (manual)","Diagnostico Jancar (solo lectura)","Disponibilidad de aplicaciones originales"};
        show(new AlertDialog.Builder(this).setTitle("Herramientas").setItems(labels,(d,i)->{
            switch(i){case 0:open(Action.CHANGE_SKIN);break;case 1:preferences.night(!preferences.night());applyNight();break;case 2:equalizer();break;case 3:if(!launcher.open(new Intent(Settings.ACTION_SETTINGS)))message("Ajustes no disponibles");break;case 4:if(!launcher.open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)))message("Acceso no disponible");break;case 5:diagnosticPanel();break;case 6:availability();break;}
        }).setNegativeButton("Cerrar",null).create());
    }
    private void equalizer(){if(launcher.open("com.jancar.audiosettings","com.jancar.audiosettings.ui.activity.MainActivity"))return;Intent intent=new Intent(android.media.audiofx.AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).putExtra(android.media.audiofx.AudioEffect.EXTRA_PACKAGE_NAME,getPackageName()).putExtra(android.media.audiofx.AudioEffect.EXTRA_CONTENT_TYPE,android.media.audiofx.AudioEffect.CONTENT_TYPE_MUSIC);if(!launcher.open(intent))message("Ecualizador no disponible o sin permiso");}
    public void availability(){StringBuilder text=new StringBuilder();for(String p:DiagnosticReport.PACKAGES){try{ApplicationInfo a=getPackageManager().getApplicationInfo(p,0);text.append(p).append(a.enabled?": encontrada":": deshabilitada");}catch(PackageManager.NameNotFoundException e){text.append(p).append(": no encontrada");}text.append('\n');}show(new AlertDialog.Builder(this).setTitle("Disponibilidad (no prueba funcional)").setMessage(text).setPositiveButton("Cerrar",null).create());}
    public void diagnosticPanel(){
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(18,8,18,8);
        TextView warning=new TextView(this);warning.setText(BuildConfig.SIMULATION?R.string.diagnostic_sim_warning:R.string.diagnostic_warning);panel.addView(warning);
        LinearLayout buttons=new LinearLayout(this);Button start=new Button(this),stop=new Button(this),export=new Button(this);start.setText(R.string.diagnostic_start);start.setTag("diagnostic-start");stop.setText(R.string.diagnostic_stop);stop.setTag("diagnostic-stop");export.setText(R.string.diagnostic_export);export.setTag("diagnostic-export");buttons.addView(start);buttons.addView(stop);buttons.addView(export);panel.addView(buttons);
        start.setOnClickListener(v->{if(!jancar.start())message("Diagnostico activo u operacion pendiente; no se duplica enlace");});stop.setOnClickListener(v->jancar.stop());export.setOnClickListener(v->exportDiagnostic());
        if(BuildConfig.SIMULATION){Button scenarios=new Button(this);scenarios.setText(R.string.diagnostic_scenarios);panel.addView(scenarios);scenarios.setOnClickListener(v->{String[] names=DiagnosticFactory.scenarios();show(new AlertDialog.Builder(this).setTitle("Conexion SIMULADA").setItems(names,(d,i)->{jancar.close();selectDiagnosticScenario(names[i]);jancar=new JancarDiagnostic(createDiagnosticEndpoint());diagnosticPanel();}).setNegativeButton("Cerrar",null).create());});}
        ScrollView scroll=new ScrollView(this);TextView content=new TextView(this);content.setTag("diagnostic-report");content.setTextSize(14);content.setText(diagnosticPanelText());scroll.addView(content);panel.addView(scroll,new LinearLayout.LayoutParams(-1,240));
        show(new AlertDialog.Builder(this).setTitle("Jancar Lab v0.2 - Diagnostico").setView(panel).setPositiveButton("Cerrar",null).create());diagnosticText=content;handler.post(diagnosticRefresh);
    }
    private void selectDiagnosticScenario(String name){DiagnosticFactory.select(name);}
    public void exportDiagnostic(){pendingReport=diagnosticReport();Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"JancarLab-diagnostico-"+System.currentTimeMillis()+".json");try{startActivityForResult(intent,202);}catch(ActivityNotFoundException|SecurityException e){pendingReport=null;message("No hay selector de documentos. Revisar gestor de archivos Android.");}}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=202)return;String report=pendingReport;pendingReport=null;if(result!=RESULT_OK||data==null||data.getData()==null||report==null)return;android.net.Uri uri=data.getData();android.content.ContentResolver resolver=getContentResolver();Thread writer=new Thread(()->{boolean ok=false;try(OutputStream out=resolver.openOutputStream(uri,"wt")){if(out!=null){out.write(report.getBytes(java.nio.charset.StandardCharsets.UTF_8));ok=true;}}catch(IOException|RuntimeException ignored){}final boolean success=ok;handler.post(()->{if(!isDestroyed())message(success?"Informe saneado exportado":"No se pudo exportar informe");});},"lab-export");writer.setDaemon(true);writer.start();}
    protected List<ResolveInfo> queryApps(){return getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);}
    public void drawer(){
        List<ResolveInfo> apps=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(ResolveInfo info:queryApps()){ActivityInfo a=info.activityInfo;if(!ActivityLauncher.allowed(getPackageManager(),a,getPackageName())||a.packageName.equals(getPackageName()))continue;String key=a.packageName+"/"+a.name;if(seen.add(key))apps.add(info);if(apps.size()>=250)break;}
        apps.sort((a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        GridView grid=new GridView(this);grid.setTag("app-drawer");grid.setNumColumns(4);grid.setVerticalSpacing(12);grid.setHorizontalSpacing(12);grid.setPadding(18,18,18,18);
        grid.setAdapter(new BaseAdapter(){public int getCount(){return apps.size();}public Object getItem(int p){return apps.get(p);}public long getItemId(int p){return p;}public View getView(int p,View recycled,ViewGroup parent){TextView v=recycled instanceof TextView?(TextView)recycled:new TextView(LabActivity.this);ResolveInfo info=apps.get(p);v.setText(info.loadLabel(getPackageManager()));v.setTextColor(Color.WHITE);v.setTextSize(16);v.setGravity(Gravity.CENTER);v.setPadding(10,10,10,10);android.graphics.drawable.Drawable icon=info.loadIcon(getPackageManager());if(icon!=null){icon.setBounds(0,0,42,42);v.setCompoundDrawables(null,icon,null,null);}v.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1,96));return v;}});
        grid.setOnItemClickListener((parent,view,position,id)->{ActivityInfo a=apps.get(position).activityInfo;target(a.packageName,a.name);});
        show(new AlertDialog.Builder(this).setTitle("Aplicaciones · "+apps.size()).setView(grid).setNegativeButton("Cerrar",null).create());
        if(dialog.getWindow()!=null)dialog.getWindow().setLayout(900,460);
    }
}
