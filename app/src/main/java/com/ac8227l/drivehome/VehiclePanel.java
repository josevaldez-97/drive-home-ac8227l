package com.ac8227l.drivehome;
import com.ac8227l.drivehome.driving.*;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.text.InputType;import android.view.*;import android.widget.*;
import org.json.*;import java.util.*;import java.io.*;import java.util.concurrent.*;

/** Functional native sections backed by the shared repository; no independent GPS or player. */
final class VehiclePanel {
 private final UniversalBackupFlow backupFlow;
 private final Activity activity;private final VehicleRepository repository;private final Runnable enableGps;private AlertDialog dialog,editor;private LinearLayout body;private int page;private boolean editing;private final Runnable changed=()->{if(!editing)refresh();};private final List<Runnable> bindings=new ArrayList<>();private VehicleRepository.Snapshot rendered;private ScrollView scroll;private LinearLayout navigation,tabBar;private final ExecutorService files=Executors.newSingleThreadExecutor();private boolean closed;
 VehiclePanel(Activity a,VehicleRepository r,Runnable gps){activity=a;repository=r;enableGps=gps;
  backupFlow=new UniversalBackupFlow(a,r,files,this::toast,()->{
   if(activity instanceof NativeDriveActivity)((NativeDriveActivity)activity).applyTheme(new ConfigStore(activity).theme());
  });
 }
 void open(int section){if(closed)return;if(backupFlow.busy()){toast("Hay una operación de respaldo en curso");return;}page=section;if(dialog!=null){render();scroll.scrollTo(0,0);return;}body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(18,8,18,8);scroll=new ScrollView(activity);scroll.setTag("vehicle:scroll");scroll.setFillViewport(true);scroll.addView(body);LinearLayout shell=new LinearLayout(activity);shell.setOrientation(LinearLayout.VERTICAL);tabBar=new LinearLayout(activity);shell.addView(tabBar);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));dialog=NativeUi.dialog(activity).setView(shell).setPositiveButton("Cerrar",null).create();dialog.setOnDismissListener(d->{repository.unobserve(changed);dialog=null;body=null;scroll=null;bindings.clear();rendered=null;navigation=null;tabBar=null;});dialog.show();dialog.getWindow().setLayout(Math.min(980,activity.getResources().getDisplayMetrics().widthPixels),-1);repository.observe(changed);render();}
 void pause(){backupFlow.pause();if(editor!=null){editor.dismiss();editor=null;}if(dialog!=null)dialog.dismiss();}
 void close(){closed=true;backupFlow.close();pause();files.shutdown();}
 private void line(String text){TextView label=VehicleUi.text(activity,text,16,0xffa5bcd0);label.setPadding(10,10,10,10);body.addView(label);}
 private void heading(String title,String subtitle){body.addView(VehicleUi.text(activity,title,26,0xfff4f8fc));line(subtitle);}
 private void metrics(String... entries){LinearLayout row=new LinearLayout(activity);row.setPadding(0,6,0,6);body.addView(row);for(int i=0;i<entries.length;i+=2){LinearLayout card=VehicleUi.card(activity);TextView label=VehicleUi.text(activity,entries[i],14,0xffa5bcd0);TextView value=VehicleUi.text(activity,entries[i+1],27,0xff39c6e8);value.setContentDescription(entries[i]+": "+entries[i+1]);value.setSingleLine(true);value.setAutoSizeTextTypeUniformWithConfiguration(16,27,1,android.util.TypedValue.COMPLEX_UNIT_SP);value.setTag("vehicle:value:"+entries[i]);card.addView(label);card.addView(value,new LinearLayout.LayoutParams(-1,48));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(4,0,4,0);row.addView(card,lp);}}
 private void live(String label,java.util.function.Function<VehicleRepository.Snapshot,String> value){LinearLayout card=VehicleUi.card(activity);TextView title=VehicleUi.text(activity,label,14,0xffa5bcd0),text=VehicleUi.text(activity,"",26,0xff39c6e8);text.setTag("vehicle:value:"+label);text.setSingleLine(true);text.setAutoSizeTextTypeUniformWithConfiguration(16,26,1,android.util.TypedValue.COMPLEX_UNIT_SP);card.addView(title);card.addView(text,new LinearLayout.LayoutParams(-1,44));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(4,5,4,5);navigation.addView(card,lp);Runnable bind=()->{String next=value.apply(repository.snapshot());if(!next.contentEquals(text.getText())){text.setText(next);text.setContentDescription(label+": "+next);}};bindings.add(bind);bind.run();}
 private void liveRow(){navigation=new LinearLayout(activity);body.addView(navigation);}
 private void refresh(){if(body==null)return;VehicleRepository.Snapshot s=repository.snapshot();if(rendered==null||rendered.ready!=s.ready||rendered.trip.recording!=s.trip.recording||rendered.trips!=s.trips||!rendered.fuel.equals(s.fuel)||!rendered.maintenance.equals(s.maintenance)||!rendered.profile.toString().equals(s.profile.toString())){int y=scroll.getScrollY();render();ScrollView owner=scroll;owner.post(()->{if(scroll==owner)owner.scrollTo(0,y);});}else for(Runnable update:bindings)update.run();}
 private Button action(String title,String tag,Runnable run){Button button=new Button(activity);button.setText(title);button.setTag(tag);button.setMinHeight(52);button.setAllCaps(false);button.setGravity(Gravity.CENTER_VERTICAL);button.setPadding(18,8,18,8);button.setOnClickListener(v->{if(backupFlow.busy())toast("Hay una operación de respaldo en curso");else run.run();});body.addView(button);return button;}
 private static final int ODOMETER=7, ESTIMATES=8;
 private Button tab(int section,String name){
  Button button=NativeUi.action(activity,name,"vehicle:tab:"+section);
  button.setTextSize(14);
  button.setPadding(3,0,3,0);
  button.setSelected(page==section);
  button.setTextColor(page==section?0xff66e3ff:0xffdae7f1);
  button.setBackgroundColor(page==section?0xff164561:0xff102337);
  button.setContentDescription(name+(page==section?", seleccionado":""));
  button.setOnClickListener(v->open(section));
  return button;
 }
 private void tabs(){
  tabBar.removeAllViews();
  tabBar.setOrientation(LinearLayout.VERTICAL);
  LinearLayout header=new LinearLayout(activity);
  TextView title=VehicleUi.text(activity,"Mi vehículo",22,0xfff4f8fc);
  title.setGravity(Gravity.CENTER_VERTICAL);
  title.setPadding(14,0,0,0);
  header.addView(title,new LinearLayout.LayoutParams(0,48,1));
  header.addView(tab(ESTIMATES,"Estimaciones"),new LinearLayout.LayoutParams(142,48));
  header.addView(tab(4,"Instrumentos GPS"),new LinearLayout.LayoutParams(180,48));
  header.addView(tab(5,"Respaldo"),new LinearLayout.LayoutParams(130,48));
  tabBar.addView(header);
  LinearLayout row=new LinearLayout(activity);
  tabBar.addView(row);
  String[] names={"Perfil","Odómetro","Viajes","Combustible","Estadísticas","Mantenimiento"};
  int[] sections={3,ODOMETER,0,1,6,2};
  for(int i=0;i<names.length;i++)
   row.addView(tab(sections[i],names[i]),new LinearLayout.LayoutParams(0,56,1));
 }
 private void odometer(){
  heading("Odómetro","Referencia manual del tablero más distancia GPS acumulada");
  metrics("Última lectura manual",number(repository.snapshot().trip.vehicleBaseKm,"km"));
  liveRow();
  live("Odómetro estimado",v->number(v.trip.vehicleKm(),"km"));
  live("GPS acumulado",v->number(v.trip.totalM/1000,"km"));
  live("Parcial",v->number(v.trip.partialM/1000,"km"));
  odometerActions();
 }
 private void estimates(VehicleRepository.Snapshot s){
  heading("Estimaciones","Cálculos a partir de tus registros y la referencia manual. El nivel físico del tanque se desconoce.");
  estimateCards();
  metrics("Rendimiento manual",number(s.profile.optDouble("efficiency",Double.NaN),"km/L"),
          "Consumo estimado entre llenados",number(s.consumption().kmPerL,"km/L"));
  action("Editar referencia de combustible","vehicle:profile",this::profileEditor);
 }
 private void render(){if(body==null)return;bindings.clear();body.removeAllViews();body.setBackgroundColor(0xff091827);tabs();VehicleRepository.Snapshot s=repository.snapshot();rendered=s;if(page==5){backup();return;}if(!s.ready){line(s.error.isEmpty()?"Cargando datos…":"Datos del vehículo no disponibles; se conservaron los archivos existentes.");return;}if(page==ODOMETER)odometer();else if(page==ESTIMATES)estimates(s);else if(page==0)trip(s);else if(page==1)fuel(s);else if(page==2)maintenance(s);else if(page==3)profile(s);else if(page==4)instruments(s);else if(page==6){heading("Estadísticas","Distancia y velocidad durante movimiento registrado");action("Distancia por período","vehicle:stats-distance",this::dailyHistory);action("Tiempo y velocidades por período","vehicle:stats-motion",this::motionHistory);action("Gastos de combustible por período","vehicle:stats-fuel",this::fuelFilter);action("Ver estimaciones","vehicle:estimates",()->open(ESTIMATES));}else backup();}
 static String number(double n,String unit){return Double.isFinite(n)?String.format(Locale.getDefault(),"%.1f %s",n,unit):"No disponible";}
 private void trip(VehicleRepository.Snapshot s){
 action(repository.automaticDistance()?"Desactivar distancia diaria automática":"Activar distancia diaria · GPS también fuera del HOME","vehicle:auto-distance",()->{boolean enable=!repository.automaticDistance();repository.automaticDistance(enable);if(enable)enableGps.run();render();});
 heading("Mis viajes",s.trip.recording?"Viaje en registro · lectura GPS compartida":"Computadora de viaje · distancias y referencias manuales");
 action(s.trip.recording?"Finalizar y guardar viaje":"Iniciar viaje · GPS también fuera del HOME","vehicle:trip-toggle",()->{if(s.trip.recording)repository.finishTrip(this::result);else{repository.startTrip(true,this::result);enableGps.run();}});
 liveRow();live("Viaje actual",v->number(v.trip.tripM/1000,"km"));live("Distancia de hoy",v->number(v.todayM/1000,"km"));live("Odómetro estimado",v->number(v.trip.vehicleKm(),"km"));
 liveRow();live("GPS acumulado",v->number(v.trip.totalM/1000,"km"));live("Parcial",v->number(v.trip.partialM/1000,"km"));live("Tiempo de viaje",v->minutes(v.trip.elapsedMs));
 liveRow();live("En movimiento",v->minutes(v.trip.movingMs));live("Promedio en movimiento",v->number(v.trip.averageKmh(),"km/h"));live("Máxima registrada",v->number((v.trip.movingMs>0||v.trip.stoppedMs>0||v.trip.maxKmh>0)?v.trip.maxKmh:Double.NaN,"km/h"));
 liveRow();live("Detenido con GPS",v->minutes(v.trip.stoppedMs));live("Tiempo sin clasificar",v->minutes(v.trip.unobservedMs()));
 live("Recepción GPS",v->!v.error.isEmpty()?v.error:Double.isFinite(v.speed)?"Velocidad recibida":v.validUntil>SystemClock.elapsedRealtime()?"Posición sin velocidad":"Sin señal válida");
 liveRow();live("GPS en segundo plano",v->TripTrackingService.running()?"Activo":TripTrackingService.recordingAuthorized(activity)?"Sin servicio activo":"Desactivado");
 if((s.trip.recording||repository.automaticDistance())&&!TripTrackingService.recordingAuthorized(activity))
  action("Autorizar GPS fuera del HOME","vehicle:background-opt-in",()->{enableGps.run();render();});
 action("Historial y estadísticas por período","vehicle:daily-history",this::dailyHistory);
 action("Historial de viajes ("+s.trips+")","vehicle:trip-history",()->history("trips"));
 odometerActions();
 line("El odómetro estimado usa su referencia del tablero y la distancia GPS. Iniciar un viaje o activar la distancia diaria autoriza su registro fuera del HOME. Requiere permiso de ubicación.");
 }
 private void odometerActions(){
 action("Odómetro · corregir referencia del tablero…","vehicle:odometer",this::correctOdometer);
 action("Reiniciar solo el parcial","vehicle:partial",()->confirm("¿Reiniciar el parcial? El acumulado se conserva.",()->repository.resetPartial(this::result)));
 action("Historial de correcciones","vehicle:corrections",()->history("corrections"));
 }
 private static String minutes(long ms){return String.format(Locale.ROOT,"%d:%02d",ms/60000,(ms/1000)%60);}
 private void estimateCards(){
 liveRow();live("Autonomía estimada",v->number(v.range(),"km"));live("Combustible estimado",v->number(v.remaining(),"L"));live("Tanque completo estimado",v->number(v.profile.optDouble("tank",Double.NaN)*v.efficiency(),"km"));
 }
 private void fuel(VehicleRepository.Snapshot s){
 heading("Combustible","Cargas registradas en litros y guaraníes. El consumo entre llenados es una estimación.");action("+ Registrar carga","vehicle:add-fuel",()->fuelEditor(null));action("Carga rápida en guaraníes","vehicle:quick-fuel",this::quickFuel);action("Editar montos rápidos","vehicle:fuel-presets",this::editFuelAmounts);FuelMath.Result r=s.consumption();String currency=r.currency==null?"monedas múltiples":r.currency;
 metrics("Consumo estimado entre llenados",number(r.kmPerL,"km/L"),"Estimación cada 100 km",number(r.lPer100(),"L/100 km"),"Costo estimado por km",number(r.costPerKm,currency+"/km"));
 estimateCards();
 metrics("Combustible comprado",number(r.litresPurchased,"L"),"Gasto registrado",number(r.totalCost,currency));
 action("Resumen por mes / año…","vehicle:fuel-filter",this::fuelFilter);
 LinkedHashMap<String,Double> loads=new LinkedHashMap<>();for(int i=Math.max(0,s.fuel.size()-6);i<s.fuel.size();i++){FuelMath.Entry e=s.fuel.get(i);loads.put(date(e.time)+" · #"+e.id,e.litres);}if(!loads.isEmpty())body.addView(VehicleUi.bars(activity,"Últimas cargas · litros comprados",loads,"L"));else line("Aún no hay cargas. Registre sus datos reales para calcular el consumo.");
 for(int i=s.fuel.size()-1;i>=Math.max(0,s.fuel.size()-50);i--){FuelMath.Entry e=s.fuel.get(i);action(date(e.time)+"  ·  "+number(e.litres,"L")+"  ·  "+number(e.km,"km")+(e.full?"  ·  Lleno":"  ·  Parcial"),"vehicle:fuel:"+e.id,()->fuelEditor(e));}if(s.fuel.size()>50)action("Ver todo el historial","vehicle:all-fuel",()->allFuel(s.fuel));
 line("Comprar combustible no equivale a consumirlo. Las estimaciones requieren una referencia vigente en Perfil; registrar una carga la invalida. No se lee el nivel físico del tanque.");
 }
 private void allFuel(List<FuelMath.Entry> entries){String[] labels=new String[entries.size()];for(int i=0;i<entries.size();i++){FuelMath.Entry e=entries.get(i);labels[i]=date(e.time)+" · "+number(e.litres,"L");}editor=new AlertDialog.Builder(activity).setTitle("Historial completo").setItems(labels,(d,n)->fuelEditor(entries.get(n))).setNegativeButton("Cerrar",null).show();}
 private void maintenance(VehicleRepository.Snapshot s){
 heading("Mantenimiento","Servicios y vencimientos definidos por usted");liveRow();live("Registros",v->String.valueOf(v.maintenance.size()));live("Vencidos",v->{int count=0;for(Maintenance m:v.maintenance)if("Vencido".equals(m.status(System.currentTimeMillis(),v.trip.vehicleKm())))count++;return String.valueOf(count);});
 action("+ Agregar servicio o vencimiento","vehicle:add-service",()->serviceEditor(null));
 for(Maintenance m:s.maintenance){Button button=action(m.name,"vehicle:service:"+m.id,()->serviceEditor(m));Runnable update=()->{String status=m.status(System.currentTimeMillis(),repository.snapshot().trip.vehicleKm());String next=m.name+"  ·  "+status+"\n"+(m.dueAt>0?date(m.dueAt):"Sin fecha")+"  ·  "+number(m.dueKm,"km");if(!next.contentEquals(button.getText()))button.setText(next);button.setTextColor("Vencido".equals(status)?0xffffbf75:0xffe5f2fb);};bindings.add(update);update.run();}
 if(s.maintenance.isEmpty())line("Sin servicios. Agregue sus intervalos según su vehículo; Drive Home no asigna intervalos oficiales.");
 }
 private void profile(VehicleRepository.Snapshot s){
  heading("Perfil del vehículo","GPS · distancias registradas");
  showProfilePhoto();
  liveRow();
  live("Distancia de hoy",v->number(v.todayM/1000,"km"));
  live("Viaje actual",v->number(v.trip.tripM/1000,"km"));
  heading(s.profile.optString("brand","Great Wall")+" "+s.profile.optString("model","Voleex C30"),"Perfil del vehículo · referencias manuales");metrics("Capacidad del tanque",number(s.profile.optDouble("tank",Double.NaN),"L"),"Rendimiento manual",number(s.profile.optDouble("efficiency",Double.NaN),"km/L"));metrics("Combustible",s.profile.optString("fuelType","").isEmpty()?"No definido":s.profile.optString("fuelType"),"Moneda",s.profile.optString("currency","PYG"),"Año",s.profile.optString("year","").isEmpty()?"No definido":s.profile.optString("year"));liveRow();live("Odómetro estimado",v->number(v.trip.vehicleKm(),"km"));action("Editar perfil y referencia de combustible","vehicle:profile",this::profileEditor);action("Corregir kilometraje del tablero…","vehicle:profile-km",this::correctOdometer);line("Los campos opcionales vacíos no se sustituyen por datos ficticios. La referencia de combustible es una estimación manual.");}
 private void showProfilePhoto(){
  if(!(activity instanceof NativeDriveActivity))return;
  NativeDriveActivity owner=(NativeDriveActivity)activity;
  int preset=VisualLabState.homePreset(activity);
  int face=preset>=0?preset:100+owner.selectedTheme();
  DashboardStore store=new DashboardStore(activity,face);
  VisualLabState profile=DashboardTemplates.appearance(activity,face);
  if(store.enabled())profile=DashboardStore.profile(profile,store.load().dayImage);
  if(profile.vehicleImage.isEmpty()){
   line("Sin foto personal. Puedes elegirla desde la apariencia del HOME.");
   return;
  }
  WallpaperRenderer photo=new WallpaperRenderer(owner,owner.wallpaperImages(),
          new WallpaperRenderer.Spec(profile.vehicleImage,0,0,true,1,0,0,255,0),true);
  photo.setContentDescription("Foto del vehículo");
  photo.setTag("vehicle:profile-photo");
  body.addView(photo,new LinearLayout.LayoutParams(-1,144));
 }
 private void instruments(VehicleRepository.Snapshot s){heading("Instrumentos GPS","Solo datos recibidos · sin sensores adicionales");liveRow();live("Velocidad GPS",v->number(v.speed,"km/h"));live("Rumbo en movimiento",v->number(v.bearing,"°"));live("Altitud GPS",v->number(v.altitude,"m"));liveRow();live("Promedio en movimiento",v->number(v.trip.averageKmh(),"km/h"));live("Máxima registrada",v->number((v.trip.movingMs>0||v.trip.stoppedMs>0||v.trip.maxKmh>0)?v.trip.maxKmh:Double.NaN,"km/h"));live("Autonomía estimada",v->number(v.range(),"km"));line("El rumbo se oculta en parado o sin señal reciente. Los valores no disponibles no representan cero. No se leen sensores del automóvil.");}
 private void backup(){
  heading("Respaldo universal","Incluye tus registros y las imágenes privadas de fondos y vehículo. Elige las secciones y el destino.");
  action("Exportar respaldo ZIP…","vehicle:zip-export",backupFlow::selectExport);
  action("Revisar y restaurar ZIP…","vehicle:zip-import",()->backupFlow.document(false));
  action("Cantidad de copias locales…","vehicle:zip-rotation",backupFlow::configureRotation);
  if(backupFlow.recoveryPending())line("Quedó una restauración pendiente. Recupera la copia local antes de importar otro ZIP.");
  if(backupFlow.hasRecovery())action("Recuperar copia local anterior…","vehicle:zip-recover",backupFlow::recover);
  heading("Compatibilidad","Formatos JSON de versiones anteriores. Conserva las imágenes privadas junto con el respaldo visual.");
  action("Exportar datos del vehículo…","vehicle:export",()->document(true));
  action("Importar respaldo del vehículo…","vehicle:import",()->confirm("¿Reemplazar los datos del vehículo?",()->document(false)));
  action("Exportar personalización…","vehicle:export-config",()->configDocument(true));
  action("Importar personalización…","vehicle:import-config",()->confirm("¿Reemplazar la personalización?",()->configDocument(false)));
 }
 private void document(boolean export){Intent intent=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);if(export)intent.putExtra(Intent.EXTRA_TITLE,"DriveHome-vehiculo.json");try{activity.startActivityForResult(intent,export?3701:3702);}catch(RuntimeException e){result("Selector de documentos no disponible");}}
 boolean activityResult(int request,int result,Intent data){if(backupFlow.activityResult(request,result,data))return true;if(request<3701||request>3704)return false;if(backupFlow.busy()){toast("Hay una operación de respaldo en curso");return true;}if(result!=Activity.RESULT_OK||data==null||data.getData()==null)return true;Uri uri=data.getData();if(request==3701)repository.exportData(text->writeDocument(uri,text));else if(request==3703){try{writeDocument(uri,PersonalizationBackup.exportData(activity));}catch(JSONException e){toast("No se pudo exportar configuración");}}else files.execute(()->{try(InputStream in=activity.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int read;while((read=in.read(buffer))!=-1){if(out.size()+read>8*1024*1024)throw new IOException();out.write(buffer,0,read);}String text=out.toString("UTF-8");if(request==3702)repository.importData(text,this::result);else{PersonalizationBackup.restore(activity,text);activity.runOnUiThread(()->{if(!closed&&activity instanceof NativeDriveActivity)((NativeDriveActivity)activity).applyTheme(new ConfigStore(activity).theme());});toast("Configuración restaurada");}}catch(Exception e){toast("Respaldo no válido; datos conservados");}});return true;}
 private void writeDocument(Uri uri,String text){files.execute(()->{try(OutputStream out=activity.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException();out.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));toast("Respaldo exportado");}catch(Exception e){toast("No se pudo exportar");}});}
 private void configDocument(boolean export){Intent intent=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);if(export)intent.putExtra(Intent.EXTRA_TITLE,"DriveHome-personalizacion.json");try{activity.startActivityForResult(intent,export?3703:3704);}catch(RuntimeException e){toast("Selector no disponible");}}
 private LinearLayout form(){LinearLayout layout=new LinearLayout(activity);layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(18,4,18,4);return layout;}
 private EditText field(LinearLayout form,String label,String value,boolean numeric){TextView t=new TextView(activity);t.setText(label);t.setTextColor(0xffa5bcd0);t.setTextSize(15);t.setPadding(6,12,6,2);form.addView(t);EditText e=new EditText(activity);e.setSingleLine(true);e.setMinHeight(52);e.setTextSize(20);e.setTextColor(0xfff4f8fc);e.setText(value);e.setContentDescription(label);if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);form.addView(e);return e;}
 private void edit(String title,LinearLayout fields,Runnable save,Runnable delete){editing=true;ScrollView scroll=new ScrollView(activity);scroll.addView(fields);AlertDialog.Builder b=new AlertDialog.Builder(activity).setTitle(title).setView(scroll).setPositiveButton("Guardar",null).setNegativeButton("Cancelar",null);if(delete!=null)b.setNeutralButton("Eliminar",null);editor=b.create();editor.setOnDismissListener(d->{editing=false;render();});editor.show();editor.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);editor.getButton(-1).setOnClickListener(v->{try{save.run();}catch(Exception e){toast("Revise los valores y fechas; no se guardó");}});if(delete!=null)editor.getButton(-3).setOnClickListener(v->confirm("¿Eliminar este registro?",delete));}
 void openQuickFuel(){if(backupFlow.busy()){toast("Hay una operación de respaldo en curso");return;}open(1);quickFuel();}
 private android.content.SharedPreferences fuelAmounts(){return activity.getSharedPreferences("drivehome",0);}
 private int presetAmount(int slot){return fuelAmounts().getInt("fuel_amount_"+slot,new int[]{30000,50000,100000}[slot]);}
 private void editFuelAmounts(){
  LinearLayout fields=form();EditText[] amounts=new EditText[3];
  for(int i=0;i<3;i++)amounts[i]=field(fields,"Monto "+(i+1)+" (Gs.)",String.valueOf(presetAmount(i)),true);
  edit("Montos rápidos",fields,()->{
   android.content.SharedPreferences.Editor preferences=fuelAmounts().edit();
   for(int i=0;i<3;i++){double value=decimal(amounts[i]);if(value<1||value>Integer.MAX_VALUE||value!=Math.floor(value))throw new IllegalArgumentException();preferences.putInt("fuel_amount_"+i,(int)value);}
   if(!preferences.commit())throw new IllegalStateException();
   editor.dismiss();
  },null);
 }
 private void quickFuel(){
  double km=repository.snapshot().trip.vehicleKm();
  if(!Double.isFinite(km)){toast("Registre primero el kilometraje de referencia en Mi vehículo");return;}
  LinearLayout fields=form();
  VehicleDateField day=new VehicleDateField(activity,fields,"Fecha","vehicle:fuel-date",System.currentTimeMillis(),false);
  EditText total=field(fields,"Monto (Gs.)","",true);
  EditText litres=field(fields,"Litros","",true);
  LinearLayout presets=new LinearLayout(activity);fields.addView(presets);
  for(int slot=0;slot<3;slot++){int amount=presetAmount(slot);Button preset=NativeUi.action(activity,java.text.NumberFormat.getIntegerInstance().format(amount)+" Gs.",null);presets.addView(preset,new LinearLayout.LayoutParams(0,-2,1));preset.setOnClickListener(v->total.setText(String.valueOf(amount)));}
  CheckBox full=new CheckBox(activity);full.setText("Tanque lleno");fields.addView(full);
  edit("Carga rápida",fields,()->{
   double amount=decimal(total),quantity=decimal(litres);
   if(amount<=0||quantity<=0)throw new IllegalArgumentException();
   FuelMath.Entry entry=FuelMath.purchase(day.value(),repository.snapshot().trip.vehicleKm(),quantity,amount,full.isChecked());
   entry.currency="PYG";
   entry.type=repository.snapshot().profile.optString("fuelType","");
   entry.validate();
   repository.saveFuel(entry,saveResult());
  },null);
 }
 private void fuelEditor(FuelMath.Entry existing){
  LinearLayout fields=form();
  VehicleRepository.Snapshot snapshot=repository.snapshot();
  String currency=existing==null?"PYG":existing.currency;
  EditText total=field(fields,"Monto ("+currency+")",existing==null?"":raw(existing.total),true);
  EditText litres=field(fields,"Litros",existing==null?"":raw(existing.litres),true);
  VehicleDateField day=new VehicleDateField(activity,fields,"Fecha","vehicle:fuel-date",existing==null?System.currentTimeMillis():existing.time,false);
  CheckBox full=new CheckBox(activity);full.setText("Tanque lleno");full.setChecked(existing!=null&&existing.full);fields.addView(full);

  LinearLayout details=new LinearLayout(activity);details.setOrientation(LinearLayout.VERTICAL);
  double reference=existing==null?snapshot.trip.vehicleKm():existing.km;
  Button more=NativeUi.action(activity,"Kilometraje y detalles de la carga","vehicle:fuel-details");
  fields.addView(more);fields.addView(details);
  details.setVisibility(existing==null&&Double.isFinite(reference)?View.GONE:View.VISIBLE);
  more.setOnClickListener(v->details.setVisibility(details.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
  EditText km=field(details,"Kilometraje del tablero",existing==null?"":raw(existing.km),true);
  if(existing==null&&Double.isFinite(reference))km.setHint("Automático · "+number(reference,"km"));
  EditText station=field(details,"Estación (opcional)",existing==null?"":existing.station,false);
  EditText type=field(details,"Combustible",existing==null?snapshot.profile.optString("fuelType",""):existing.type,false);
  EditText notes=field(details,"Observaciones",existing==null?"":existing.notes,false);
  edit(existing==null?"Nueva carga":"Editar carga",fields,()->{
   double reading=optionalDecimal(km);
   if(!Double.isFinite(reading)&&existing==null)reading=repository.snapshot().trip.vehicleKm();
   if(!Double.isFinite(reading)){details.setVisibility(View.VISIBLE);km.setError("Ingrese el kilometraje del tablero");return;}
   FuelMath.Entry entry=FuelMath.purchase(day.value(),reading,decimal(litres),decimal(total),full.isChecked());
   entry.id=existing==null?0:existing.id;entry.currency=currency;
   entry.station=station.getText().toString();entry.type=type.getText().toString();entry.notes=notes.getText().toString();
   entry.validate();repository.saveFuel(entry,saveResult());
  },existing==null?null:()->repository.deleteFuel(existing.id,saveResult()));
 }

 private void serviceEditor(Maintenance existing){
  LinearLayout fields=form();
  Maintenance old=existing==null?new Maintenance():existing;
  EditText name=field(fields,"Servicio o documento",old.name,false);
  VehicleDateField performed=new VehicleDateField(activity,fields,"Fecha realizada","vehicle:service-date",existing==null?System.currentTimeMillis():old.performedAt,true);
  EditText km=field(fields,"Kilometraje",existing==null?optional(repository.snapshot().trip.vehicleKm()):raw(old.km),true);
  EditText cost=field(fields,"Costo",raw(old.cost),true);
  VehicleDateField dueDate=new VehicleDateField(activity,fields,"Vence el","vehicle:service-due-date",old.dueAt,true);
  EditText dueKm=field(fields,"Vence a kilometraje (opcional)",optional(old.dueKm),true);
  EditText workshop=field(fields,"Taller",old.workshop,false);
  EditText notes=field(fields,"Observaciones",old.notes,false);
  edit(existing==null?"Nuevo servicio / recordatorio":"Editar servicio",fields,()->{
   Maintenance m=new Maintenance();m.id=old.id;m.name=name.getText().toString();
   m.performedAt=performed.value();m.km=decimal(km);m.cost=decimal(cost);m.dueAt=dueDate.value();
   m.dueKm=optionalDecimal(dueKm);m.workshop=workshop.getText().toString();m.notes=notes.getText().toString();
   m.validate();repository.saveMaintenance(m,saveResult());
  },existing==null?null:()->repository.deleteMaintenance(old.id,saveResult()));
 }
 private void correctOdometer(){LinearLayout fields=form();EditText km=field(fields,"Kilometraje real mostrado en el tablero","",true);edit("Corregir referencia del vehículo",fields,()->repository.correctKm(decimal(km),saveResult()),null);}
 private void profileEditor(){VehicleRepository.Snapshot s=repository.snapshot();JSONObject prior=s.profile;LinearLayout f=form();EditText brand=field(f,"Marca",prior.optString("brand","Great Wall"),false),model=field(f,"Modelo",prior.optString("model","Voleex C30"),false),year=field(f,"Año (opcional)",prior.optString("year",""),false),tank=field(f,"Capacidad de tanque (L; opcional)",optional(prior.optDouble("tank",40d)),true),eff=field(f,"Rendimiento manual (km/L; opcional)",optional(prior.optDouble("efficiency",Double.NaN)),true),fuel=field(f,"Combustible",prior.optString("fuelType",""),false),currency=field(f,"Moneda (PYG, USD…)",prior.optString("currency","PYG"),false),remaining=field(f,"Combustible restante estimado AHORA (L; opcional)","",true);edit("Perfil y referencia manual",f,()->{try{JSONObject p=new JSONObject(prior.toString());p.put("brand",brand.getText().toString());p.put("model",model.getText().toString());p.put("year",year.getText().toString());p.put("fuelType",fuel.getText().toString());String code=currency.getText().toString().trim().toUpperCase(Locale.ROOT);if(!code.matches("[A-Z]{3}"))throw new IllegalArgumentException();p.put("currency",code);putOptional(p,"tank",optionalDecimal(tank));putOptional(p,"efficiency",optionalDecimal(eff));double reference=optionalDecimal(remaining);if(Double.isFinite(reference)){p.put("fuelReference",reference);p.put("fuelGpsM",s.trip.totalM);}repository.updateProfile(p,saveResult());}catch(JSONException e){throw new IllegalArgumentException(e);}},null);}
 private void fuelFilter(){LinearLayout f=form();EditText filter=field(f,"AAAA o AAAA-MM","",false);edit("Resumen por fecha",f,()->{String prefix=filter.getText().toString().trim();if(!prefix.matches("\\d{4}(-\\d{2})?"))throw new IllegalArgumentException();double total=0,litres=0;Set<String> currencies=new HashSet<>();for(FuelMath.Entry e:repository.snapshot().fuel)if(VehicleRepository.day(e.time).startsWith(prefix)){total+=e.total;litres+=e.litres;currencies.add(e.currency);}final double money=currencies.size()>1?Double.NaN:total,amount=litres;final String currency=currencies.size()==1?currencies.iterator().next():currencies.isEmpty()?repository.snapshot().profile.optString("currency","PYG"):"Monedas múltiples";editor.dismiss();editor=new AlertDialog.Builder(activity).setTitle(prefix).setMessage(number(amount,"L comprados")+"\n"+number(money,currency)).setPositiveButton("Cerrar",null).show();},null);}
 private void showDetails(String title,LinearLayout content){if(closed||dialog==null)return;ScrollView view=new ScrollView(activity);view.addView(content);editor=new AlertDialog.Builder(activity).setTitle(title).setView(view).setPositiveButton("Cerrar",null).show();}
 private void motionHistory(){
  String[] labels={"Día","Semana (lunes)","Mes"};
  editor=NativeUi.dialog(activity).setTitle("Movimiento registrado").setItems(labels,(d,n)->repository.dailyMotion(days->{
   if(closed||dialog==null)return;
   Map<String,Double> metres=new TreeMap<>(),time=new TreeMap<>();
   Map<String,Double> peaks=new TreeMap<>();
   DistanceHistory.Period period=DistanceHistory.Period.values()[n];
   for(Iterator<String> keys=days.keys();keys.hasNext();){
    String day=keys.next();JSONObject item=days.optJSONObject(day);if(item==null)continue;
    metres.put(day,item.optDouble("metres",0));time.put(day,(double)item.optLong("millis"));
    String group=DistanceHistory.aggregate(Collections.singletonMap(day,1d),period).firstKey();
    peaks.merge(group,item.optDouble("peak",0),Math::max);
   }
   Map<String,Double> durations=DistanceHistory.aggregate(time,period);
   LinearLayout content=form();
   for(Map.Entry<String,Double> row:DistanceHistory.aggregate(metres,period).entrySet()){
    long ms=durations.get(row.getKey()).longValue();
    content.addView(VehicleUi.text(activity,row.getKey()+" · "+number(row.getValue()/1000,"km")+" · "+minutes(ms)+" · media "+number(ms>0?row.getValue()*3600/ms:Double.NaN,"km/h")+" · máx. "+number(peaks.get(row.getKey()),"km/h"),18,0xfff4f8fc));
   }
   if(metres.isEmpty())content.addView(VehicleUi.text(activity,"Sin registros de movimiento",18,0xffa5bcd0));
   showDetails(labels[n],content);
  })).setNegativeButton("Cancelar",null).show();
 }
 private void dailyHistory(){String[] labels={"Día","Semana (lunes)","Mes","Año"};editor=new AlertDialog.Builder(activity).setTitle("Distancia GPS registrada por período").setItems(labels,(d,n)->repository.dailyHistory(days->{if(closed||dialog==null)return;SortedMap<String,Double> totals=DistanceHistory.aggregate(days,DistanceHistory.Period.values()[n]);LinearLayout content=form();LinkedHashMap<String,Double> recent=new LinkedHashMap<>();int skip=Math.max(0,totals.size()-7),i=0;double sum=0,max=0;for(Map.Entry<String,Double> row:totals.entrySet()){double km=row.getValue()/1000;sum+=km;max=Math.max(max,km);if(i++>=skip)recent.put(row.getKey(),km);}content.addView(VehicleUi.text(activity,"Total registrado: "+number(sum,"km")+"  ·  Mayor período: "+number(max,"km"),20,0xfff4f8fc));content.addView(VehicleUi.bars(activity,"Últimos períodos · "+labels[n],recent,"km"));for(Map.Entry<String,Double> row:totals.entrySet())content.addView(VehicleUi.text(activity,row.getKey()+"  ·  "+number(row.getValue()/1000,"km"),18,0xffa5bcd0));showDetails(labels[n],content);})).setNegativeButton("Cancelar",null).show();}
 private void history(String table){repository.history(table,array->{if(closed||dialog==null)return;LinearLayout content=form();if(array.length()==0)content.addView(VehicleUi.text(activity,"Sin registros",20,0xffa5bcd0));for(int i=array.length()-1;i>=0;i--){JSONObject j=array.optJSONObject(i);LinearLayout card=VehicleUi.card(activity);String title=table.equals("trips")?date(j.optLong("finishedAt")):date(j.optLong("time"));String value=table.equals("trips")?number(j.optDouble("tripM")/1000,"km")+"  ·  "+minutes(j.optLong("elapsedMs")):number(j.optDouble("before",Double.NaN),"km")+" · "+number(j.optDouble("after"),"km");card.addView(VehicleUi.text(activity,title,15,0xffa5bcd0));card.addView(VehicleUi.text(activity,value,24,0xfff4f8fc));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,4,0,4);content.addView(card,lp);}showDetails(table.equals("trips")?"Viajes guardados":"Correcciones manuales",content);});}
 private void confirm(String question,Runnable accepted){new AlertDialog.Builder(activity).setMessage(question).setPositiveButton("Confirmar",(d,n)->accepted.run()).setNegativeButton("Cancelar",null).show();}
 private VehicleRepository.Result saveResult(){final AlertDialog owner=editor;return error->{if(error==null&&owner!=null&&editor==owner)owner.dismiss();result(error);};}
 private void result(String error){toast(error==null?"Guardado":error);if(error==null)render();}
 private void toast(String message){activity.runOnUiThread(()->{if(!closed)Toast.makeText(activity,message,Toast.LENGTH_LONG).show();});}
 private static String raw(double value){return String.format(Locale.ROOT,"%.2f",value);}
 private static String optional(double value){return Double.isFinite(value)?raw(value):"";}
 private static double decimal(EditText e){double value=Double.parseDouble(e.getText().toString().trim().replace(',','.'));if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException();return value;}
 private static double optionalDecimal(EditText e){return e.getText().toString().trim().isEmpty()?Double.NaN:decimal(e);}
 private static void putOptional(JSONObject p,String key,double value)throws JSONException{if(Double.isFinite(value))p.put(key,value);else p.remove(key);}
 private static String date(long time){
  return java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)
      .withLocale(Locale.getDefault()).format(VehicleDateField.day(time,java.time.ZoneId.systemDefault()));
 }
}
