package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
/** Binds a single shared catalog into recycled native cells; never launches by itself. */
final class AppDrawerAdapter extends BaseAdapter {
 interface Actions {boolean valid(View cell);void open(AppRepository.Entry entry);void favorite(AppRepository.Entry entry);}
 private final Context context;private final AppRepository repository;private final FavoriteStore favorites;private final Actions actions;
 private final int theme;private final float sx,sy,unit;private List<AppRepository.Entry> rows=Collections.emptyList();private int created,bound;
 AppDrawerAdapter(Context c,AppRepository repo,FavoriteStore f,int t,float x,float y,Actions a){context=c;repository=repo;favorites=f;theme=t;sx=x;sy=y;unit=Math.min(x,y);actions=a;}
 void submit(List<AppRepository.Entry> next){rows=Collections.unmodifiableList(new ArrayList<>(next));notifyDataSetChanged();}
 @Override public int getCount(){return rows.size();}@Override public AppRepository.Entry getItem(int p){return rows.get(p);}@Override public long getItemId(int p){return getItem(p).id().hashCode();}
 @Override public View getView(int position,View convert,ViewGroup parent){Cell cell=convert instanceof Cell?(Cell)convert:new Cell();if(convert==null)created++;cell.bind(getItem(position));bound++;return cell;}
 int createdCells(){return created;}int bindCount(){return bound;}
 private final class Cell extends FrameLayout {
  final ImageView icon;final TextView title;AppRepository.Entry entry;String touchId;boolean cancelled;int lastW=-1;
  Cell(){super(context);setFocusable(true);setClickable(true);setLongClickable(true);
   if(theme==0||theme==1||theme==4){GradientDrawable d=new GradientDrawable();d.setColor(0xad102438);d.setCornerRadius(17*unit);d.setStroke(Math.max(1,(int)unit),0xff34556c);setBackground(d);}
   icon=new ImageView(context);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);addView(icon);
   title=new TextView(context);title.setTextColor(Color.WHITE);title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,(theme==2?15:17)*unit);title.setGravity(Gravity.CENTER);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);FrameLayout.LayoutParams text=new FrameLayout.LayoutParams(-1,Math.round(58*sy),Gravity.BOTTOM);text.bottomMargin=Math.round(12*sy);addView(title,text);
   setOnClickListener(v->{if(entry!=null&&!cancelled&&actions.valid(this))actions.open(entry);});
   setOnLongClickListener(v->{if(entry==null||cancelled||!actions.valid(this))return false;actions.favorite(entry);return true;});
  }
  void bind(AppRepository.Entry value){cancelPendingInputEvents();setPressed(false);entry=value;touchId=null;cancelled=false;setTag("app:"+entry.pkg);setContentDescription(entry.label);setActivated(favorites.contains(entry.id()));title.setText(entry.label);repository.icon(entry,icon);}
  @Override public boolean performClick(){if(entry==null||cancelled||!actions.valid(this))return false;return super.performClick();}
  @Override protected void onMeasure(int ws,int hs){int w=MeasureSpec.getSize(ws);if(w!=lastW){lastW=w;FrameLayout.LayoutParams image=new FrameLayout.LayoutParams(Math.round(Math.min(80,w/Math.max(.01f,sx)-6)*sx),Math.round(86*sy),Gravity.TOP|Gravity.CENTER_HORIZONTAL);image.topMargin=Math.round(22*sy);icon.setLayoutParams(image);}super.onMeasure(ws,hs);}
  // Framework onTouchEvent dispatches the guarded performClick above; another call would launch twice.
  @android.annotation.SuppressLint("ClickableViewAccessibility")
  @Override public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){touchId=entry==null?null:entry.id();cancelled=false;}if(action==MotionEvent.ACTION_CANCEL)cancelled=true;if(action==MotionEvent.ACTION_UP&&(entry==null||!entry.id().equals(touchId))){cancelled=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.onTouchEvent(cancel);cancel.recycle();return true;}return super.onTouchEvent(e);}
 }
}
