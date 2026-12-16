package com.ac8227l.drivehome;
import android.content.*;import android.graphics.Color;import android.view.*;import android.widget.*;import java.util.*;import java.util.function.Consumer;

/** Lazy bounded icons from the shared repository; no invented installed apps. */
final class HomeAppStrip extends HorizontalScrollView {
 private boolean responsiveGroup;
 private int groupIconPercent=100;
 private int pitch;private int availableApps;private final java.util.List<View> tiles=new java.util.ArrayList<>();private final float scale;
 HomeAppStrip(Context c,ConfigStore config,int theme,AppRepository repository,List<AppRepository.Entry> catalog,Consumer<String> launch,Runnable edit,float scale){this(c,repository,catalog,launch,edit,scale,HomeApps.read(config,theme),HomeApps.favorites(config,theme));}
 HomeAppStrip(Context c,AppRepository repository,List<AppRepository.Entry> catalog,Consumer<String> launch,Runnable edit,float scale,List<String> ids,List<String> favorites){super(c);this.scale=scale;setFillViewport(true);setTag("home-app-strip");setHorizontalScrollBarEnabled(true);LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);addView(row);for(String id:ids){AppRepository.Entry resolved=AppRepository.homeEntry(c,id,catalog);boolean available=resolved!=null;if(available)availableApps++;AppRepository.Entry entry=available?resolved:HomeApps.entry(id,Collections.emptyList());LinearLayout tile=(LinearLayout)LayoutInflater.from(c).inflate(R.layout.dash_app_item,row,false);tile.setBackgroundResource(android.R.drawable.list_selector_background);tile.setContentDescription(entry.label);tile.setTag("home-app:"+id);ImageView icon=tile.findViewById(R.id.dash_icon);repository.icon(entry,icon);icon.getLayoutParams().width=Math.round(48*scale);icon.getLayoutParams().height=Math.round(48*scale);TextView label=tile.findViewById(R.id.dash_label);label.setText((favorites.contains(id)?"\u2605 ":"")+entry.label);label.setTextColor(Color.WHITE);label.setTextSize(14*scale);label.setMaxLines(1);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setGravity(Gravity.CENTER);label.setLayoutParams(new LinearLayout.LayoutParams(-1,Math.round(27*scale)));tile.setOnClickListener(v->launch.accept(id));tile.setOnLongClickListener(v->{edit.run();return true;});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(Math.round(150*scale),-1);lp.setMargins(0,0,Math.round(10*scale),0);row.addView(tile,lp);tiles.add(tile);if(!available)tile.setVisibility(View.GONE);}}
 void responsiveGroup(){
  responsiveGroup=true;
  setHorizontalScrollBarEnabled(false);
  float density=getResources().getDisplayMetrics().density;
  for(View tile:tiles){
   android.graphics.drawable.GradientDrawable pill=new android.graphics.drawable.GradientDrawable();
   pill.setColor(0xe80c1928);
   pill.setCornerRadius(12*density);
   pill.setStroke(Math.max(1,Math.round(density)),0xff426279);
   tile.setBackground(new android.graphics.drawable.RippleDrawable(
           android.content.res.ColorStateList.valueOf(0x4481eed6),pill,null));
  }
 }
 void groupAppearance(int alignment,int percent){
  if(!responsiveGroup)return;
  LinearLayout row=(LinearLayout)getChildAt(0);
  row.setGravity(Gravity.CENTER_VERTICAL|alignment);
  if(groupIconPercent!=percent){groupIconPercent=percent;requestLayout();}
 }
 boolean hasAvailableApps(){return availableApps>0;}
 @Override protected void onMeasure(int widthSpec,int heightSpec){
  if(responsiveGroup){
   measureCompactTiles(widthSpec,heightSpec);
   super.onMeasure(widthSpec,heightSpec);
   return;
  }
  int available=View.MeasureSpec.getSize(widthSpec);
  int count=Math.max(1,(int)(available/Math.max(1,160*scale)));
  pitch=Math.max(1,available/count);
  for(View tile:tiles){
   LinearLayout.LayoutParams bounds=(LinearLayout.LayoutParams)tile.getLayoutParams();
   bounds.rightMargin=Math.round(10*scale);
   bounds.width=Math.max(48,pitch-bounds.rightMargin);
   tile.setLayoutParams(bounds);
   if(View.MeasureSpec.getMode(heightSpec)==View.MeasureSpec.EXACTLY){
    ImageView icon=tile.findViewById(R.id.dash_icon);
    TextView label=tile.findViewById(R.id.dash_label);
    int size=Math.max(1,Math.min(Math.round(48*scale),View.MeasureSpec.getSize(heightSpec)-label.getLayoutParams().height));
    icon.getLayoutParams().width=size;
    icon.getLayoutParams().height=size;
   }
  }
  super.onMeasure(widthSpec,heightSpec);
 }

 private void measureCompactTiles(int widthSpec,int heightSpec){
  // Compact tiles have individual widths. Keep the scroll view's normal fling behavior.
  pitch=0;
  int touch=Math.round(48*getResources().getDisplayMetrics().density);
  int widthLimit=Math.max(touch,Math.min(View.MeasureSpec.getSize(widthSpec),Math.round(160*scale)));
  int gap=Math.round(4*scale);
  boolean first=true;
  for(View tile:tiles){
   if(tile.getVisibility()==GONE)continue;
   TextView label=tile.findViewById(R.id.dash_label);
   ImageView icon=tile.findViewById(R.id.dash_icon);
   int iconSize=Math.min(widthLimit,Math.round(48*scale*groupIconPercent/100f));
   if(View.MeasureSpec.getMode(heightSpec)==View.MeasureSpec.EXACTLY)
    iconSize=Math.min(iconSize,View.MeasureSpec.getSize(heightSpec)-label.getLayoutParams().height);
   iconSize=Math.max(1,iconSize);
   icon.getLayoutParams().width=iconSize;
   icon.getLayoutParams().height=iconSize;
   int labelWidth=(int)Math.ceil(android.text.Layout.getDesiredWidth(label.getText(),label.getPaint()))
           +label.getCompoundPaddingLeft()+label.getCompoundPaddingRight();
   LinearLayout.LayoutParams bounds=(LinearLayout.LayoutParams)tile.getLayoutParams();
   bounds.width=Math.min(widthLimit,Math.max(touch,Math.max(labelWidth,iconSize)));
   bounds.leftMargin=first?0:gap;
   bounds.rightMargin=0;
   first=false;
  }
 }
 /** Transfers the existing tiles and their actions into the Media Center sidebar. */
 View verticalDock() {
  LinearLayout row = (LinearLayout) getChildAt(0);
  removeView(row);
  row.setOrientation(LinearLayout.VERTICAL);
  ScrollView sidebar = new ScrollView(getContext());
  sidebar.setTag("home-app-sidebar");
  sidebar.addView(row, new ScrollView.LayoutParams(-1, -2));
  int minimum = Math.round(48 * getResources().getDisplayMetrics().density);
  int tileHeight = Math.max(minimum, Math.round(78 * scale));
  for (View tile : tiles) {
   LinearLayout.LayoutParams bounds = new LinearLayout.LayoutParams(-1, tileHeight);
   bounds.bottomMargin = Math.round(4 * scale);
   tile.setLayoutParams(bounds);
  }
  return sidebar;
 }
 // The scrolling container has no click action; child taps remain owned by the framework.
 @android.annotation.SuppressLint("ClickableViewAccessibility")
 @Override public boolean onTouchEvent(android.view.MotionEvent event){boolean handled=super.onTouchEvent(event);if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP&&pitch>0){int target=Math.round(getScrollX()/(float)pitch)*pitch;smoothScrollTo(target,0);}return handled;}

}
