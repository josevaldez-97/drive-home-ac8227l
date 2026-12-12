package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Adapted from Kesh Car Home.AreaFrame (MIT). Editor-only safe-area preview. */
final class LabAreaFrame extends View {
 private final Paint dim=new Paint(),line=new Paint(Paint.ANTI_ALIAS_FLAG),label=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF area=new RectF();private final VisualLabState draft;
 LabAreaFrame(Context context,VisualLabState draft){super(context);this.draft=draft;dim.setColor(0xff102332);line.setColor(draft.accent);line.setStyle(Paint.Style.STROKE);line.setStrokeWidth(2);label.setColor(Color.WHITE);label.setTextSize(12);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){float scale=Math.min(getWidth()/1024f,getHeight()/600f);canvas.save();canvas.scale(scale,scale);area.set(24,40,1000,480);if(!draft.sharedGrid&&PolishedHomeLayout.widget(draft.preset,0)!=null){area.bottom=draft.preset==4?576:514;if(draft.preset==4)area.left=174;}canvas.drawRect(0,0,1024,area.top,dim);canvas.drawRect(0,area.bottom,1024,600,dim);canvas.drawRect(0,area.top,area.left,area.bottom,dim);canvas.drawRect(area.right,area.top,1024,area.bottom,dim);line.setColor(0xff43616e);canvas.drawRoundRect(area,6,6,line);line.setColor(draft.accent);label.setTextSize(15/scale);for(int i=0;i<draft.widgets.size();i++){int[] slot=draft.slot(i);float ratio=draft.sizes.get(i)/100f;area.set(slot[0],slot[1],slot[0]+slot[2]*ratio,slot[1]+slot[3]*ratio);canvas.drawRoundRect(area,16,16,line);String text=(i+1)+" · "+VisualLabState.LABELS[java.util.Arrays.asList(VisualLabState.WIDGETS).indexOf(draft.widgets.get(i))];canvas.save();canvas.clipRect(area);float available=Math.max(0,area.width()-24);int count=label.breakText(text,true,available,null);if(count<text.length())text=count>1?text.substring(0,count-1)+"…":"…";canvas.drawText(text,area.left+12,area.centerY(),label);canvas.restore();}canvas.restore();}
}
