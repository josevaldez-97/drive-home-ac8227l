package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import java.util.Map;

/** Small native presentation helpers. Values always come from the existing repository. */
final class VehicleUi {
 private VehicleUi(){}
 static TextView text(Context c,String value,int size,int color){TextView v=new TextView(c);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setPadding(6,4,6,4);return v;}
 static LinearLayout card(Context c){LinearLayout v=new LinearLayout(c);v.setOrientation(LinearLayout.VERTICAL);v.setPadding(12,10,12,10);GradientDrawable bg=new GradientDrawable();bg.setColor(0xff14283b);bg.setCornerRadius(16);bg.setStroke(1,0xff29475f);v.setBackground(bg);return v;}
 static LinearLayout bars(Context c,String title,Map<String,Double> values,String unit){
  LinearLayout card=card(c);card.setTag("vehicle:chart");card.addView(text(c,title,18,0xfff4f8fc));double max=0;for(double n:values.values())if(Double.isFinite(n)&&n>max)max=n;
  if(values.isEmpty()){card.addView(text(c,"Sin registros para este período",18,0xffa5bcd0));return card;}
  for(Map.Entry<String,Double> entry:values.entrySet()){
   double value=entry.getValue();if(!Double.isFinite(value)||value<0)continue;
   String label=entry.getKey()+" · "+VehiclePanel.number(value,unit);card.addView(text(c,label,15,0xffa5bcd0));
   LinearLayout track=new LinearLayout(c);track.setBackgroundColor(0xff091827);track.setContentDescription(label);float portion=max>0?(float)(value/max):0;
   View bar=new View(c);bar.setBackgroundColor(0xff39c6e8);track.addView(bar,new LinearLayout.LayoutParams(0,12,portion));View rest=new View(c);track.addView(rest,new LinearLayout.LayoutParams(0,12,1-portion));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,12);lp.setMargins(6,2,6,8);card.addView(track,lp);
  }return card;
 }
}
