package com.ac8227l.drivehome;

import android.content.Context;
import android.database.DataSetObserver;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.util.*;

/** Native adapter pager: two rows, bounded recycling, horizontal snap and no web content. */
final class PagedAppDrawer extends ViewGroup {
 interface PageListener { void changed(int page,int count); }
 private BaseAdapter adapter;private PageListener listener;
 private final LinkedHashMap<Integer,FrameLayout> pages=new LinkedHashMap<>();
 private final ArrayDeque<View> pool=new ArrayDeque<>();
 private final OverScroller scroller;
 private final int slop,minVelocity,maxVelocity;
 private int columns=7,current,width,height,pointer=-1;
 private float downX,downY,lastX;private boolean dragging,settling,disposed,multi;
 private String emptyText="No hay aplicaciones para mostrar";
 void setEmptyText(String value){emptyText=value;}
 private final Runnable settleEnd=this::finishSettling;
 private void finishSettling(){if(!disposed&&settling){scroller.abortAnimation();settling=false;scrollTo(current*width,0);populate(false);clickAfter=SystemClock.uptimeMillis()+100;sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED);}}
 private long clickAfter;private VelocityTracker velocity;
 private float scaleX=1,scaleY=1;
 private final DataSetObserver observer=new DataSetObserver(){@Override public void onChanged(){dataChanged();}@Override public void onInvalidated(){dataChanged();}};
 PagedAppDrawer(Context c){super(c);setClipChildren(true);setClipToPadding(true);setFocusable(true);scroller=new OverScroller(c);ViewConfiguration v=ViewConfiguration.get(c);slop=v.getScaledTouchSlop();minVelocity=v.getScaledMinimumFlingVelocity();maxVelocity=v.getScaledMaximumFlingVelocity();setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
 void configure(int cols,float sx,float sy){columns=cols;scaleX=sx;scaleY=sy;}
 void setAdapter(BaseAdapter value){if(adapter!=null)adapter.unregisterDataSetObserver(observer);clearPages();pool.clear();adapter=value;if(value!=null)value.registerDataSetObserver(observer);current=0;requestLayout();}
 void setPageListener(PageListener l){listener=l;}
 int pageCount(){return Math.max(1,((adapter==null?0:adapter.getCount())+columns*2-1)/(columns*2));}
 int currentPage(){return current;}
 boolean idle(){return !disposed&&!dragging&&!settling&&SystemClock.uptimeMillis()>=clickAfter;}
 int cachedPageCount(){return pages.size();}int pooledCells(){return pool.size();}
 private void notifyPage(){if(listener!=null)listener.changed(current,pageCount());}
 private void dataChanged(){if(disposed)return;abortGesture();clearPages();current=Math.min(current,pageCount()-1);scrollTo(current*width,0);populate(false);requestLayout();notifyPage();}
 private void recycle(FrameLayout page){if(page.getParent()==this)removeView(page);while(page.getChildCount()>0){View child=page.getChildAt(0);page.removeViewAt(0);if(child.getTag()!=null&&pool.size()<columns*2*3)pool.addLast(child);}}
 private void clearPages(){for(FrameLayout p:new ArrayList<>(pages.values()))recycle(p);pages.clear();removeAllViews();}
 private FrameLayout obtain(int index){
  FrameLayout page=pages.get(index);if(page!=null)return page;
  if(pages.size()>=3){Integer victim=null;for(Integer key:pages.keySet())if(key!=current&&key!=getScrollX()/Math.max(1,width)){victim=key;break;}if(victim==null)victim=pages.keySet().iterator().next();recycle(pages.remove(victim));}
  page=new FrameLayout(getContext());float cw=width/(float)columns;int per=columns*2,count=adapter==null?0:adapter.getCount();
  for(int i=index*per;i<Math.min(count,(index+1)*per);i++){
   View cell=adapter.getView(i,pool.pollFirst(),page);int slot=i-index*per;
   FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.max(1,Math.round(cw-6*scaleX)),Math.max(1,Math.round(187*scaleY)));
   lp.leftMargin=Math.round((slot%columns)*cw+3*scaleX);lp.topMargin=Math.round((slot/columns)*198*scaleY+3*scaleY);page.addView(cell,lp);
  }
  if(count==0){TextView empty=new TextView(getContext());empty.setText(emptyText);empty.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,18*Math.min(scaleX,scaleY));empty.setTextColor(0xffffffff);empty.setGravity(Gravity.CENTER);page.addView(empty,new FrameLayout.LayoutParams(-1,-1));}
  pages.put(index,page);return page;
 }
 private void populate(boolean moving){
  if(disposed||width<=0||height<=0)return;
  int base=Math.min(pageCount()-1,Math.max(0,getScrollX()/width)),first=moving?Math.max(0,base-1):current,last=moving?Math.min(pageCount()-1,base+1):current;
  for(int i=getChildCount()-1;i>=0;i--){View child=getChildAt(i);Integer key=null;for(Map.Entry<Integer,FrameLayout> e:pages.entrySet())if(e.getValue()==child){key=e.getKey();break;}if(key==null||key<first||key>last)removeView(child);}
  for(int i=first;i<=last;i++){FrameLayout page=obtain(i);if(page.getParent()==null)addView(page);page.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));page.layout(i*width,0,(i+1)*width,height);}
 }
 @Override protected void onMeasure(int ws,int hs){int w=MeasureSpec.getSize(ws),h=MeasureSpec.getSize(hs);setMeasuredDimension(w,h);if(width!=w||height!=h){abortGesture();clearPages();width=w;height=h;scrollTo(current*w,0);}populate(dragging||settling);}
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){populate(dragging||settling);}
 void setCurrentPage(int page,boolean animate){
  if(disposed)return;int target=Math.max(0,Math.min(pageCount()-1,page));current=target;int end=target*width;
  removeCallbacks(settleEnd);scroller.abortAnimation();dragging=false;
  if(animate&&width>0&&getScrollX()!=end){settling=true;populate(true);scroller.startScroll(getScrollX(),0,end-getScrollX(),0,220);postInvalidateOnAnimation();postDelayed(settleEnd,230);}
  else{settling=false;scrollTo(end,0);populate(false);requestLayout();}
  notifyPage();
 }
 @Override public void computeScroll(){if(disposed)return;if(scroller.computeScrollOffset()){scrollTo(scroller.getCurrX(),0);populate(true);postInvalidateOnAnimation();}else if(settling){settling=false;scrollTo(current*width,0);populate(false);clickAfter=SystemClock.uptimeMillis()+100;sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED);}}
 private void start(MotionEvent e){multi=false;pointer=e.getPointerId(0);downX=lastX=e.getX();downY=e.getY();if(velocity!=null)velocity.recycle();velocity=VelocityTracker.obtain();velocity.addMovement(e);if(settling){scroller.abortAnimation();settling=false;current=Math.max(0,Math.min(pageCount()-1,Math.round(getScrollX()/(float)Math.max(1,width))));dragging=true;}else dragging=false;}
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  if(disposed)return false;int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){start(e);return dragging;}
  if(action==MotionEvent.ACTION_POINTER_DOWN){multi=true;dragging=true;return true;}
  if(action==MotionEvent.ACTION_MOVE&&pointer>=0){int i=e.findPointerIndex(pointer);if(i<0)return false;float dx=e.getX(i)-downX,dy=e.getY(i)-downY;if(Math.abs(dx)>slop&&Math.abs(dx)>Math.abs(dy)){dragging=true;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);populate(true);return true;}}
  if(action==MotionEvent.ACTION_CANCEL){abortGesture();setCurrentPage(current,true);}
  if(action==MotionEvent.ACTION_UP&&!dragging){if(velocity!=null){velocity.recycle();velocity=null;}pointer=-1;}
  return dragging;
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  if(disposed)return false;int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){start(e);return true;}
  if(velocity!=null)velocity.addMovement(e);
  if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_POINTER_UP){multi=true;dragging=true;return true;}
  int i=pointer<0?-1:e.findPointerIndex(pointer);
  if(action==MotionEvent.ACTION_MOVE&&i>=0&&!multi){float x=e.getX(i);if(Math.abs(x-downX)>slop)dragging=true;if(dragging){int next=Math.round(getScrollX()+lastX-x);scrollTo(Math.max(0,Math.min((pageCount()-1)*width,next)),0);populate(true);invalidate();}lastX=x;return true;}
  if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
   if(action==MotionEvent.ACTION_UP&&!multi&&!dragging)performClick();
   int target=current;float delta=i>=0?e.getX(i)-downX:0,vx=0;if(velocity!=null){velocity.computeCurrentVelocity(1000,maxVelocity);vx=velocity.getXVelocity(pointer);}
   if(action==MotionEvent.ACTION_UP&&!multi&&dragging&&(Math.abs(delta)>width*.18f||Math.abs(delta)>slop&&Math.abs(vx)>minVelocity))target+=delta<0?1:-1;
   if(velocity!=null){velocity.recycle();velocity=null;}pointer=-1;clickAfter=SystemClock.uptimeMillis()+320;setCurrentPage(target,true);return true;
  }return true;
 }
 private void abortGesture(){removeCallbacks(settleEnd);scroller.abortAnimation();dragging=false;settling=false;pointer=-1;if(velocity!=null){velocity.recycle();velocity=null;}}
 @Override public boolean performClick(){if(disposed)return false;return super.performClick();}
 void dispose(){if(disposed)return;abortGesture();if(adapter!=null)adapter.unregisterDataSetObserver(observer);adapter=null;clearPages();pool.clear();listener=null;disposed=true;}
 @Override protected void onDetachedFromWindow(){abortGesture();super.onDetachedFromWindow();}
 @Override public boolean dispatchKeyEvent(KeyEvent e){if(e.getAction()==KeyEvent.ACTION_DOWN&&(e.getKeyCode()==KeyEvent.KEYCODE_DPAD_LEFT||e.getKeyCode()==KeyEvent.KEYCODE_DPAD_RIGHT)){setCurrentPage(current+(e.getKeyCode()==KeyEvent.KEYCODE_DPAD_RIGHT?1:-1),true);return true;}return super.dispatchKeyEvent(e);}
 @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(info);info.setClassName(PagedAppDrawer.class.getName());info.setScrollable(pageCount()>1);if(current>0)info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);if(current<pageCount()-1)info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);}
 @Override public boolean performAccessibilityAction(int action,Bundle args){if(action==AccessibilityNodeInfo.ACTION_SCROLL_FORWARD&&current<pageCount()-1){setCurrentPage(current+1,true);return true;}if(action==AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD&&current>0){setCurrentPage(current-1,true);return true;}return super.performAccessibilityAction(action,args);}
}
