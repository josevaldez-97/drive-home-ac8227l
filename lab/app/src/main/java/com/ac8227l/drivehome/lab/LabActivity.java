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
import com.ac8227l.drivehome.lab.media.AndroidSessionBackend;
import com.ac8227l.drivehome.lab.ui.*;
import java.io.*;
import java.util.*;

public class LabActivity extends Activity implements LabController.Host {
    private LabEnvironment environment;private LabController controller;private SkinView skin;private LabPreferences preferences;
    private ActivityLauncher launcher;private AlertDialog dialog;private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable clock=new Runnable(){public void run(){render();handler.postDelayed(this,30000);}};
    protected LabEnvironment createEnvironment(){return EnvironmentFactory.create(this);}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        environment=createEnvironment();preferences=new LabPreferences(this);launcher=new ActivityLauncher(this);controller=new LabController(environment,this);loadSkin(preferences.skin());applyNight();
    }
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
    @Override protected void onStop(){controller.stop();super.onStop();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);controller.stop();dismissDialog();super.onDestroy();}
    @Override public void render(){if(skin!=null)skin.update(environment.scenarioName());}
    private void dismissDialog(){if(dialog!=null){dialog.dismiss();dialog=null;}}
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
        show(new AlertDialog.Builder(this).setTitle("Volumen multimedia").setView(panel).setPositiveButton("Cerrar",null).create());
    }
    private void applyNight(){WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=preferences.night()?.22f:WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;getWindow().setAttributes(p);}
    public void tools(){
        String[] labels={"Cambiar carátula propia","Modo nocturno de esta ventana","Ajustes de audio OEM","Ajustes Android","Acceso a sesiones (manual)","Diagnóstico del laboratorio"};
        show(new AlertDialog.Builder(this).setTitle("Herramientas").setItems(labels,(d,i)->{
            switch(i){case 0:open(Action.CHANGE_SKIN);break;case 1:preferences.night(!preferences.night());applyNight();break;case 2:target("com.jancar.audiosettings","com.jancar.audiosettings.ui.activity.MainActivity");break;case 3:if(!launcher.open(new Intent(Settings.ACTION_SETTINGS)))message("Ajustes no disponibles");break;case 4:if(!launcher.open(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)))message("Acceso no disponible");break;case 5:show(new AlertDialog.Builder(this).setTitle("Diagnóstico · "+(BuildConfig.SIMULATION?"SIMULACIÓN":"Android")).setMessage(environment.bluetooth().status()+"\n"+controller.state().detail+"\n"+controller.diagnostics.summary()).setPositiveButton("Cerrar",null).create());break;}
        }).setNegativeButton("Cerrar",null).create());
    }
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
