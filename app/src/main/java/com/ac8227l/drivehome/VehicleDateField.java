package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.widget.Button;
import android.widget.LinearLayout;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/** Civil date input backed by the existing epoch-millisecond fields. */
final class VehicleDateField {
 private final ZoneId zone=ZoneId.systemDefault();
 private final DateTimeFormatter display=DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault());
 private long value;
 private DatePickerDialog picker;

 VehicleDateField(Activity activity,LinearLayout parent,String label,String tag,long initial,boolean optional){
  value=initial;
  Button button=NativeUi.action(activity,"",tag);
  button.setAllCaps(false);
  Runnable bind=()->button.setText(label+" · "+(value==0?"Sin fecha":display.format(day(value,zone))));
  bind.run();
  parent.addView(button);
  if(!optional&&(value<=0||day(value,zone).getYear()<2000||day(value,zone).getYear()>2100)){
   android.widget.TextView hint=new android.widget.TextView(activity);
   hint.setText("Revise la fecha del dispositivo o elija una fecha.");
   parent.addView(hint);
  }
  button.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(android.view.View view){}
   @Override public void onViewDetachedFromWindow(android.view.View view){if(picker!=null)picker.dismiss();}
  });
  button.setOnClickListener(v->{
   if(picker!=null&&picker.isShowing())return;
   LocalDate selected=value==0?LocalDate.now(zone):day(value,zone);
   picker=new DatePickerDialog(activity,(view,y,m,d)->{
    try{
     LocalDate date=LocalDate.of(y,m+1,d);
     if(value==0||!day(value,zone).equals(date))value=startOfDay(date,zone);
     bind.run();
    }catch(DateTimeException e){
     android.widget.Toast.makeText(activity,"Esa fecha no existe en la zona local",android.widget.Toast.LENGTH_LONG).show();
    }
   },selected.getYear(),selected.getMonthValue()-1,selected.getDayOfMonth());
   if(optional)picker.setButton(DatePickerDialog.BUTTON_NEUTRAL,"Sin fecha",(dialog,which)->{value=0;bind.run();});
   picker.show();
  });
 }

 long value(){return value;}
 static LocalDate day(long time,ZoneId zone){return Instant.ofEpochMilli(time).atZone(zone).toLocalDate();}
 static long startOfDay(LocalDate date,ZoneId zone){
  java.time.ZonedDateTime first=date.atStartOfDay(zone);
  if(!first.toLocalDate().equals(date)||first.toInstant().toEpochMilli()<=0)throw new DateTimeException("Fecha inválida");
  return first.toInstant().toEpochMilli();
 }
}