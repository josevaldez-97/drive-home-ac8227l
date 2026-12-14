package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Clock presentation using the HOME's existing time refresh. */
final class LabClockView extends LinearLayout {
    private static final Locale SPANISH = new Locale("es");

    private final TextView time;
    private final TextView date;
    private final Dial dial;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat;
    private final boolean sport;
    private final boolean originalDial;
    private boolean showDial;
    private final int dialSize;
    private String fullDate="", shortDate="";
    private final SimpleDateFormat compactDate=new SimpleDateFormat("EEE d MMM", SPANISH);

    LabClockView(Context context, int preset, int accent, float scale, int width, int height,
                 boolean compact, boolean scaleText) {
        super(context);
        sport = preset == 2;
        boolean minimal = preset == 0;
        boolean analog = preset == 3 && width >= 180 && height >= 92 && !compact;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int inset = Math.round(14 * scale);
        setPadding(inset, 0, inset, 0);

        originalDial=showDial=analog;
        dialSize=Math.round(Math.min(height-16,width*.37f)*scale);
        dial=new Dial(context,accent);
        LayoutParams dialParams=new LayoutParams(dialSize,dialSize);
        dialParams.rightMargin=inset;
        addView(dial,dialParams);
        dial.setVisibility(analog?VISIBLE:GONE);

        LinearLayout readings = new LinearLayout(context);
        readings.setOrientation(VERTICAL);
        readings.setGravity(Gravity.CENTER_VERTICAL);
        addView(readings, new LayoutParams(0, -1, 1));

        int maxSize = compact ? 40 : minimal ? 84 : 68;
        int timeSize = Math.min(maxSize, Math.min(height / 2, width / (analog ? 6 : 4)));
        time = label(context, "lab-clock", Math.round(timeSize * scale), accent);
        time.setTypeface(Typeface.create(minimal ? "sans-serif-light" :
                sport ? "sans-serif-condensed" : "sans-serif-medium", sport ? Typeface.BOLD : Typeface.NORMAL));
        if (sport) {
            time.setLetterSpacing(.015f);
            time.setFontFeatureSettings("tnum");
        }
        if (scaleText) {
            time.setAutoSizeTextTypeUniformWithConfiguration(12, Math.max(14, timeSize),
                    1, TypedValue.COMPLEX_UNIT_PX);
        }
        date = label(context, "lab-clock-date", Math.round(17 * scale), 0xffd8e7f2);
        dateFormat = new SimpleDateFormat(minimal ? "dd.MM.yyyy" : sport || analog ?
                "EEE / d MMM" : "EEEE, d MMMM", SPANISH);

        if (scaleText) {
            date.setHorizontallyScrolling(false);
            date.setAutoSizeTextTypeUniformWithConfiguration(11,Math.max(13,Math.round(18*scale)),1,TypedValue.COMPLEX_UNIT_PX);
            readings.addView(time, new LayoutParams(-1, 0, 1));
            int captionHeight = Math.round(Math.max(16, Math.min(30, height / 3)) * scale);
            readings.addView(date, new LayoutParams(-1, captionHeight));
        } else {
            readings.addView(time, new LayoutParams(-1, -2));
            readings.addView(date, new LayoutParams(-1, -2));
        }
    }

    private static TextView label(Context context, String tag, int size, int color) {
        TextView label = new TextView(context);
        label.setTag(tag);
        label.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        label.setTextColor(color);
        label.setIncludeFontPadding(false);
        label.setSingleLine(true);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER_VERTICAL);
        return label;
    }

    void accent(Integer color) { dial.accent(color); }

    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        int width=MeasureSpec.getSize(widthSpec)-getPaddingLeft()-getPaddingRight();
        int height=MeasureSpec.getSize(heightSpec);
        int size=Math.min(dialSize,Math.min(width/3,height-8));
        boolean visible=showDial && size>=36;
        dial.setVisibility(visible?VISIBLE:GONE);
        LayoutParams lp=(LayoutParams)dial.getLayoutParams();
        if(visible) lp.width=lp.height=size;
        int space=width-(visible?size+lp.rightMargin:0);
        if(!fullDate.isEmpty() && date.getAutoSizeMinTextSize()>0) {
            float minimum=date.getAutoSizeMinTextSize();
            float need=date.getPaint().measureText(fullDate)*minimum/Math.max(1,date.getTextSize());
            NativeUi.text(date,need>space?shortDate:fullDate);
        }
        super.onMeasure(widthSpec,heightSpec);
    }

    void style(int value) {
        boolean next=value==3 || (value<0 && originalDial);
        if(next!=showDial){showDial=next;requestLayout();}
        date.setVisibility(value == 1 || value == 5 ? GONE : VISIBLE);
        float spacing = value == 2 ? .11f : value==4 ? .045f : value==5 ? -.025f : sport ? .015f : 0f;
        if (time.getLetterSpacing() != spacing) time.setLetterSpacing(spacing);
    }

    void update(Date now) {
        String hoursAndMinutes = timeFormat.format(now);
        NativeUi.text(time, hoursAndMinutes);
        String formatted=dateFormat.format(now);
        if(!formatted.equals(fullDate) || date.length()==0) {
            fullDate=formatted;
            shortDate=compactDate.format(now);
            NativeUi.text(date,fullDate);
        }
        dial.update(now);
    }

    private static final class Dial extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Calendar calendar = Calendar.getInstance();
        private final int originalAccent;
        private int accent;
        private int minute = -1;

        Dial(Context context, int accent) {
            super(context);
            this.originalAccent=this.accent=accent;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void accent(Integer value) {
            int next=value==null?originalAccent:value;
            if(next!=accent){accent=next;invalidate();}
        }

        void update(Date now) {
            calendar.setTime(now);
            int reading = calendar.get(Calendar.HOUR) * 60 + calendar.get(Calendar.MINUTE);
            if (reading != minute) {
                minute = reading;
                invalidate();
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float radius = Math.min(x, y) * .91f;
            if (radius <= 0 || minute < 0) return;
            paint.setColor(accent);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1, radius * .028f));
            canvas.drawCircle(x, y, radius, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(radius * .16f);
            if (radius >= 20) {
                for (int hour = 1; hour <= 12; hour++) {
                    double angle = Math.PI * hour / 6;
                    canvas.drawText(Integer.toString(hour), x + (float) Math.sin(angle) * radius * .77f,
                            y - (float) Math.cos(angle) * radius * .77f + paint.getTextSize() * .34f, paint);
                }
            }
            hand(canvas, x, y, radius * .44f, minute / 720f, 0xfff4f8fc);
            hand(canvas, x, y, radius * .66f, (minute % 60) / 60f, accent);
            canvas.drawCircle(x, y, Math.max(1, radius * .046f), paint);
        }

        private void hand(Canvas canvas, float x, float y, float length, float turn, int color) {
            double angle = turn * Math.PI * 2;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(x, y, x + length * (float) Math.sin(angle),
                    y - length * (float) Math.cos(angle), paint);
        }
    }
}
