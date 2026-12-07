package com.ac8227l.drivehome;

import android.app.*;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

/** Small native building blocks and idempotent property updates. No engine ownership. */
final class NativeUi {
 private NativeUi(){}
 static int dp(Context c,int value){return Math.round(value*c.getResources().getDisplayMetrics().density);}
 static int touch(Context c){return c.getResources().getDimensionPixelSize(R.dimen.dh_touch_min);}
 static int gap(Context c){return c.getResources().getDimensionPixelSize(R.dimen.dh_gap);}
 static AlertDialog.Builder dialog(Activity host){return new AlertDialog.Builder(host,R.style.DriveHomeDialog);}
 static Button action(Context c,String title,String tag){Button button=new Button(c);button.setText(title);button.setTag(tag);button.setAllCaps(false);button.setMinHeight(touch(c));return button;}
 static LinearLayout card(Context c){LinearLayout card=new LinearLayout(c);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(c,12),dp(c,10),dp(c,12),dp(c,10));card.setBackground(c.getDrawable(R.drawable.native_card));return card;}
 static TextView label(Context c,int size,boolean secondary){TextView label=new TextView(c);label.setTextSize(size);label.setTextColor(c.getColor(secondary?R.color.dh_text_secondary:R.color.dh_text_primary));return label;}
 static void text(TextView view,CharSequence value){CharSequence next=value==null?"":value;if(!TextUtils.equals(view.getText(),next))view.setText(next);}
 static void description(View view,CharSequence value){if(!TextUtils.equals(view.getContentDescription(),value))view.setContentDescription(value);}
 static void enabled(View view,boolean enabled){if(view.isEnabled()!=enabled)view.setEnabled(enabled);}
 static void visible(View view,int visibility){if(view.getVisibility()!=visibility)view.setVisibility(visibility);}
 static void alpha(View view,float value){if(view.getAlpha()!=value)view.setAlpha(value);}
 static void progress(ProgressBar view,int value){if(view.getProgress()!=value)view.setProgress(value);}
 static void image(ImageView view,Bitmap image){Bitmap next=image!=null&&!image.isRecycled()?image:null;Bitmap current=view.getDrawable() instanceof BitmapDrawable?((BitmapDrawable)view.getDrawable()).getBitmap():null;if(next==null){if(view.getDrawable()!=null)view.setImageDrawable(null);}else if(current!=next)view.setImageBitmap(next);}
}
