package com.ac8227l.drivehome;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Pure presentation of the existing GPS value. No location source is created here. */
final class LabSpeedView extends FrameLayout {
 private final Paint readoutPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final TextView value,unit,status;
 private final int accent;
 private int style = -1, autoMax;
 private float fontFactor = 1f, reading = Float.NaN;
 private AutomotiveDialView automotive;
 LabSpeedView(Context c,int style,int accent){super(c);this.accent=accent;
  status=new Readout(c);status.setTextColor(0xffd8e7f2);status.setGravity(Gravity.CENTER);status.setSingleLine();status.setIncludeFontPadding(false);status.setTag("lab-speed-status");addView(status);
  value=new Readout(c);value.setTextColor(0xfff4f8fc);value.setGravity(Gravity.CENTER);value.setSingleLine();value.setIncludeFontPadding(false);value.setTag("lab-speed");addView(value);
  unit=new Readout(c);unit.setText("km/h");unit.setTextColor(0xffd8e7f2);unit.setGravity(Gravity.CENTER);unit.setSingleLine();unit.setIncludeFontPadding(false);unit.setTag("lab-speed-unit");addView(unit);
  style(style);
  value("—");
 }
 void accent(Integer value) {
  int color = value == null ? accent : value;
  if (automotive != null) automotive.accent(color);
  if (getChildAt(0) instanceof CircularDial) {
   CircularDial dial = (CircularDial)getChildAt(0);
   if (dial.accent != color) { dial.accent=color; dial.invalidate(); }
  }
 }
 void dialOptions(Integer scale, Integer needle) {
  if (automotive != null) automotive.options(scale, needle);
 }
 int style() { return style; }

 void style(int next) {
  if (style == next) return;
  style = next;
  autoMax = 0;
  if (getChildCount() > 3) removeViewAt(0);
  automotive = null;
  View dial = null;
  if (style == 2) dial = new CircularDial(getContext(), accent);
  else if (style == 1 || style >= 3 && style <= 7 || style == 10 || style == 11) {
   automotive = new AutomotiveDialView(getContext(), style, accent);
   automotive.speed(reading);
   dial = automotive;
  }
  if (dial != null) {
   dial.setVisibility(Float.isFinite(reading) ? VISIBLE : INVISIBLE);
   addView(dial, 0, new LayoutParams(-1, -1));
  }
  String face=style==8?"monospace":style==9?"sans-serif-light":
          style==4?"sans-serif-condensed":"sans-serif-medium";
  value.setTypeface(Typeface.create(face,style==8?Typeface.BOLD:Typeface.NORMAL));
  value.setAutoSizeTextTypeUniformWithConfiguration(12, style == 3 ? 72 : 84, 2,
          TypedValue.COMPLEX_UNIT_PX);
  fontScale(Math.round(fontFactor * 100));
  invalidate();
 }

 @Override protected void onMeasure(int widthSpec, int heightSpec) {
  int width = MeasureSpec.getSize(widthSpec);
  int height = MeasureSpec.getSize(heightSpec);
  setMeasuredDimension(width, height);
  if (getChildCount() > 3) getChildAt(0).measure(exact(width), exact(height));
  boolean missing = !Float.isFinite(reading);
  int caption = Math.min(height / 4, Math.max(14, Math.min(missing ? 52 : 32, height / 5)));
  int footer = Math.min(height / 4, Math.max(14, Math.min(24, height / 6)));
  float captionSize = Math.min(caption * .76f, (missing ? 26 : 19) * fontFactor);
  status.setTextSize(TypedValue.COMPLEX_UNIT_PX, captionSize);
  unit.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.min(footer * .72f, captionSize));
  int valueWidth = Math.max(0, width - 2 * Math.min(width / 12, 16));
  if (style == 1 || style == 2 || style == 4 || style == 7) {
   valueWidth = Math.min(valueWidth, Math.max(1, Math.round(height * .50f)));
   int max = Math.max(9, Math.min(108, Math.round(valueWidth * .57f * fontFactor)));
   if (autoMax != max) {
    autoMax = max;
    value.setAutoSizeTextTypeUniformWithConfiguration(8, max, 1, TypedValue.COMPLEX_UNIT_PX);
   }
  }
  if(style==9 && !missing) caption=0;
  status.measure(exact(width), exact(caption));
  unit.measure(exact(width), exact(footer));
  value.measure(exact(valueWidth), exact(height - caption - footer));
 }

 @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
  int width = right - left;
  int height = bottom - top;
  if (getChildCount() > 3) getChildAt(0).layout(0, 0, width, height);
  int valueLeft = (width - value.getMeasuredWidth()) / 2;
  int valueTop = status.getMeasuredHeight();
  status.layout(0, 0, width, valueTop);
  value.layout(valueLeft, valueTop, valueLeft + value.getMeasuredWidth(),
          valueTop + value.getMeasuredHeight());
  unit.layout(0, height - unit.getMeasuredHeight(), width, height);
 }

 @Override protected void dispatchDraw(Canvas canvas) {
  super.dispatchDraw(canvas);
  if (!Float.isFinite(reading)) drawWaitingDial(canvas);
  drawReadout(canvas, status);
  drawReadout(canvas, value);
  drawReadout(canvas, unit);
 }

 private void drawWaitingDial(Canvas canvas) {
  float x = getWidth() / 2f;
  float y = (value.getTop() + value.getBottom()) / 2f;
  float radius = Math.min(getWidth() * .38f, value.getHeight() * .46f);
  if (radius < 30) return;
  readoutPaint.setStyle(Paint.Style.STROKE);
  readoutPaint.setStrokeWidth(Math.max(2, radius * .045f));
  readoutPaint.setColor(status.getCurrentTextColor());
  readoutPaint.setAlpha(82);
  canvas.drawArc(x - radius, y - radius, x + radius, y + radius, 135, 270, false, readoutPaint);
  readoutPaint.setStyle(Paint.Style.FILL);
 }

 private void drawReadout(Canvas canvas, TextView label) {
  if (label.getVisibility() != VISIBLE || label.length() == 0
          || label.getWidth() <= 0 || label.getHeight() <= 0) return;
  readoutPaint.set(label.getPaint());
  readoutPaint.setColor(label.getCurrentTextColor());
  String text = label.getText().toString();
  float width = readoutPaint.measureText(text);
  Paint.FontMetrics metrics = readoutPaint.getFontMetrics();
  int inset = Math.min(4, label.getWidth() / 8);
  float scale = Math.min(1f, Math.min((label.getWidth() - 2 * inset) / width,
          label.getHeight() / (metrics.descent - metrics.ascent)));
  readoutPaint.setTextSize(readoutPaint.getTextSize() * scale);
  int gravity = Gravity.getAbsoluteGravity(label.getGravity(), label.getLayoutDirection())
          & Gravity.HORIZONTAL_GRAVITY_MASK;
  float x;
  if (gravity == Gravity.LEFT) {
   readoutPaint.setTextAlign(Paint.Align.LEFT);
   x = label.getLeft() + inset;
  } else if (gravity == Gravity.RIGHT) {
   readoutPaint.setTextAlign(Paint.Align.RIGHT);
   x = label.getRight() - inset;
  } else {
   readoutPaint.setTextAlign(Paint.Align.CENTER);
   x = label.getLeft() + label.getWidth() / 2f;
  }
  metrics = readoutPaint.getFontMetrics();
  canvas.drawText(text, x,
          label.getTop() + (label.getHeight() - metrics.ascent - metrics.descent) / 2f,
          readoutPaint);
 }

 /** The gauge paints all labels in the same pass as its decoration. */
 private static final class Readout extends TextView {
  Readout(Context context) { super(context); }
  @Override public void setGravity(int gravity) {
   super.setGravity(gravity);
   if (getParent() instanceof View) ((View) getParent()).invalidate();
  }
  @Override protected void onDraw(Canvas canvas) {}
 }

 private static int exact(int size) {
  return MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
 }
 private static final class CircularDial extends View {private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private int accent;CircularDial(Context c,int color){super(c);accent=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}@Override protected void onDraw(Canvas canvas){float r=Math.max(0,Math.min(getWidth()*.45f,getHeight()*.31f));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,r*.025f));p.setColor(accent);canvas.drawCircle(getWidth()/2f,getHeight()/2f,r,p);}}
 void fontScale(int percent){fontFactor=Math.max(.75f,Math.min(1.25f,percent/100f));if(style!=1&&style!=2&&style!=4&&style!=7){int max=Math.max(13,Math.round((style==3?72:style==8?128:84)*fontFactor));value.setAutoSizeTextTypeUniformWithConfiguration(12,max,2,TypedValue.COMPLEX_UNIT_PX);}requestLayout();}
 void value(String text) {
  String raw = text == null ? "" : text.trim();
  boolean hadReading = Float.isFinite(reading);
  reading = Float.NaN;
  try {
   float parsed = Float.parseFloat(raw.replaceAll("\\s*km/h\\s*$", "").replace(',', '.'));
   if (Float.isFinite(parsed) && parsed >= 0) reading = parsed;
  } catch (NumberFormatException ignored) {
   // The existing GPS presentation supplies a dash when a reading is unavailable.
  }
  boolean available = Float.isFinite(reading);
  if (hadReading != available) requestLayout();
  String number = available ? Integer.toString(Math.round(reading)) : "—";
  View backdrop = getChildCount() > 3 ? getChildAt(0) : null;
  if (backdrop != null) backdrop.setVisibility(available ? VISIBLE : INVISIBLE);
  unit.setVisibility(available ? VISIBLE : INVISIBLE);
  if (automotive != null) automotive.speed(reading);
  if (!number.contentEquals(value.getText())) invalidate();
  NativeUi.text(value, number);
  NativeUi.text(status, available ? "GPS" : "GPS sin datos");
  NativeUi.description(value, available ? "Velocidad GPS: " + number + " km/h" : "Velocidad GPS sin datos");
 }
}
