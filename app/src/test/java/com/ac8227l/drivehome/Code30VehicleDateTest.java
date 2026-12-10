package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.View;

import android.widget.EditText;
import com.ac8227l.drivehome.driving.VehicleRepository;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class) @Config(sdk=27,qualifiers="w1024dp-h600dp-land-mdpi")
public class Code30VehicleDateTest {
 @Test public void civilDateSurvivesAMidnightGapAndRejectsAnInvalidDay(){
  ZoneId midnightGap=ZoneId.of("America/Sao_Paulo");
  LocalDate day=LocalDate.of(2018,11,4);
  java.text.SimpleDateFormat old=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.ROOT);
  old.setLenient(false);
  old.setTimeZone(java.util.TimeZone.getTimeZone(midnightGap.getId()));
  assertNull(old.parse("2018-11-04 00:00",new java.text.ParsePosition(0)));
  long stored=VehicleDateField.startOfDay(day,midnightGap);
  assertEquals(day,VehicleDateField.day(stored,midnightGap));
  assertThrows(DateTimeException.class,()->LocalDate.of(2026,2,30));
  assertThrows(DateTimeException.class,()->VehicleDateField.startOfDay(
      LocalDate.of(2011,12,30),ZoneId.of("Pacific/Apia")));
 }

 @Test public void savesFuelAndMaintenanceWithoutATimeAndRoundTripsTheHistory(){
  ActivityController<Activity> controller=Robolectric.buildActivity(Activity.class).setup().visible();
  VehicleRepository repository=new VehicleRepository(controller.get());
  VehiclePanel panel=new VehiclePanel(controller.get(),repository,()->{});
  try{
   repository.correctKm(120000,null);
   drain(repository);
   panel.open(1);
   AlertDialog parent=ShadowAlertDialog.getLatestAlertDialog();
   click(parent,"vehicle:add-fuel");
   AlertDialog fuel=ShadowAlertDialog.getLatestAlertDialog();
   assertNotNull(fuel.getWindow().getDecorView().findViewWithTag("vehicle:fuel-date"));
   field(fuel.getWindow().getDecorView(),"Monto (PYG)").setText("50000");
   field(fuel.getWindow().getDecorView(),"Litros").setText("7,5");
   fuel.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
   drain(repository);
   assertFalse(fuel.isShowing());
   assertEquals(1,repository.snapshot().fuel.size());
   assertEquals(120000,repository.snapshot().fuel.get(0).km,.001);
   assertEquals(50000,repository.snapshot().fuel.get(0).total,.001);
   assertEquals(7.5,repository.snapshot().fuel.get(0).litres,.001);

   panel.open(2);
   click(parent,"vehicle:add-service");
   AlertDialog maintenance=ShadowAlertDialog.getLatestAlertDialog();
   assertNotNull(maintenance.getWindow().getDecorView().findViewWithTag("vehicle:service-date"));
   field(maintenance.getWindow().getDecorView(),"Servicio o documento").setText("Aceite");
   click(maintenance,"vehicle:service-due-date");
   android.app.DatePickerDialog date=(android.app.DatePickerDialog)ShadowAlertDialog.getLatestAlertDialog();
   date.getDatePicker().updateDate(2026,11,12);
   date.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
   shadowOf(Looper.getMainLooper()).idle();
   assertFalse(date.isShowing());
   maintenance.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
   drain(repository);
   assertFalse(maintenance.isShowing());
   assertEquals("Aceite",repository.snapshot().maintenance.get(0).name);
   assertEquals("2026-12-12",VehicleRepository.day(repository.snapshot().maintenance.get(0).dueAt));

   String[] backup={null};
   repository.exportData(json->backup[0]=json);
   drain(repository);
   repository.importData(backup[0],null);
   drain(repository);
   assertEquals(1,repository.snapshot().fuel.size());
   assertEquals(1,repository.snapshot().maintenance.size());
  }finally{
   panel.close();
   repository.close();
   repository.awaitClosed();
   controller.pause().stop().destroy();
  }
 }

 private static void click(AlertDialog dialog,String tag){
  View button=dialog.getWindow().getDecorView().findViewWithTag(tag);
  assertNotNull(tag,button);
  button.performClick();
 }
 private static EditText field(View root,String description){
  java.util.ArrayList<View> matches=new java.util.ArrayList<>();
  root.findViewsWithText(matches,description,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
  for(View view:matches)if(view instanceof EditText&&description.contentEquals(view.getContentDescription()))return (EditText)view;
  throw new AssertionError(description);
 }
 private static void drain(VehicleRepository repository){
  repository.awaitIdle();
  shadowOf(Looper.getMainLooper()).idle();
 }
}