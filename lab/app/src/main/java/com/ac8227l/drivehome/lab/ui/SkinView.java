package com.ac8227l.drivehome.lab.ui;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.ac8227l.drivehome.lab.actions.LabController;
import com.ac8227l.drivehome.lab.media.MediaState;
import java.util.*;

/** Native Android hierarchy, aspect-preserving 1024x600 viewport. No bitmap of the whole UI is retained. */
@android.annotation.SuppressLint("ViewConstructor") // Constructed only with an explicitly injected controller and validated spec.
public final class SkinView extends FrameLayout {
    private final SkinSpec spec;private final LabController controller;
    private final Map<SkinSpec.Item,View> nodes=new LinkedHashMap<>();
    public SkinView(Context context,SkinSpec spec,LabController controller){
        super(context);this.spec=spec;this.controller=controller;setBackgroundColor(spec.background);setTag("skin-"+spec.id);
        for(SkinSpec.Item item:spec.items){
            View v;
            if(item.type==SkinSpec.Type.ART){ImageView image=new ImageView(context);image.setScaleType(ImageView.ScaleType.CENTER_CROP);v=image;}
            else if(item.type==SkinSpec.Type.PROGRESS){ProgressBar bar=new ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff69dbc7));v=bar;}
            else{
                TextView text=item.type==SkinSpec.Type.BUTTON?new Button(context):new TextView(context);
                text.setText(item.text);text.setTextColor(item.style==SkinSpec.Style.MUTED?0xff9aaabe:Color.WHITE);text.setTextSize(item.style==SkinSpec.Style.HEADLINE?27:item.style==SkinSpec.Style.STATUS?12:16);
                if(item.binding==SkinSpec.Binding.TIME)text.setTextSize(52);
                text.setTypeface(Typeface.create("sans-serif",item.style==SkinSpec.Style.HEADLINE?Typeface.BOLD:Typeface.NORMAL));
                text.setGravity(item.type==SkinSpec.Type.BUTTON?Gravity.CENTER:Gravity.CENTER_VERTICAL);text.setPadding(14,2,14,2);text.setMaxLines(2);text.setEllipsize(android.text.TextUtils.TruncateAt.END);
                if(text instanceof Button){Button b=(Button)text;b.setAllCaps(false);b.setMinWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinimumWidth(0);}
                if(!item.icon.isEmpty()){GlyphDrawable glyph=new GlyphDrawable(item.icon);glyph.setBounds(0,0,28,28);text.setCompoundDrawables(glyph,null,null,null);text.setCompoundDrawablePadding(8);}
                int fill=item.style==SkinSpec.Style.ACCENT?0xff25655f:item.style==SkinSpec.Style.PANEL?0xff1a2a3c:item.style==SkinSpec.Style.TILE?0xff23364a:item.style==SkinSpec.Style.TRANSPORT?0xff304558:item.style==SkinSpec.Style.TOOLBAR?0xff1a2a3c:Color.TRANSPARENT;
                if(fill!=Color.TRANSPARENT){GradientDrawable background=new GradientDrawable();background.setColor(fill);background.setCornerRadius(14);if(item.type==SkinSpec.Type.BUTTON)background.setStroke(1,0xff3e566e);text.setBackground(background);}
                v=text;
            }
            v.setTag(item.id);v.setContentDescription(item.text.isEmpty()?item.id:item.text);
            if(item.action!=null)v.setOnClickListener(ignored->controller.dispatch(item.action));
            nodes.put(item,v);addView(v,new FrameLayout.LayoutParams(item.w,item.h));
        }
    }
    public SkinSpec spec(){return spec;}
    @Override protected void onMeasure(int widthSpec,int heightSpec){int w=MeasureSpec.getSize(widthSpec),h=MeasureSpec.getSize(heightSpec);setMeasuredDimension(w,h);float scale=Math.min(w/1024f,h/600f);for(Map.Entry<SkinSpec.Item,View> entry:nodes.entrySet()){SkinSpec.Item n=entry.getKey();entry.getValue().measure(MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(n.w*scale)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(n.h*scale)),MeasureSpec.EXACTLY));}}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){float scale=Math.min(getWidth()/1024f,getHeight()/600f);int ox=Math.round((getWidth()-1024*scale)/2),oy=Math.round((getHeight()-600*scale)/2);for(Map.Entry<SkinSpec.Item,View> entry:nodes.entrySet()){SkinSpec.Item n=entry.getKey();View v=entry.getValue();int x=ox+Math.round(n.x*scale),y=oy+Math.round(n.y*scale);v.layout(x,y,x+v.getMeasuredWidth(),y+v.getMeasuredHeight());}}
    public void update(String scenario){
        MediaState s=controller.state();
        for(Map.Entry<SkinSpec.Item,View> entry:nodes.entrySet()){
            SkinSpec.Item n=entry.getKey();View v=entry.getValue();boolean visible;
            switch(n.visible){case METADATA:visible=!s.artist.isEmpty();break;case PROGRESS:visible=s.hasProgress();break;case ART:visible=s.artwork!=null;break;case SIMULATION:visible=s.simulated;break;case RADIO:visible=s.source==MediaState.Source.FM;break;default:visible=true;}
            v.setVisibility(visible?View.VISIBLE:View.INVISIBLE);
            if(n.action!=null){v.setEnabled(controller.enabled(n.action));v.setAlpha(v.isEnabled()?1f:.35f);}
            if(v instanceof ImageView)((ImageView)v).setImageBitmap(s.artwork);
            if(v instanceof ProgressBar)((ProgressBar)v).setProgress(s.hasProgress()?(int)(s.positionMs*1000/s.durationMs):0);
            if(!(v instanceof TextView)||n.binding==SkinSpec.Binding.NONE)continue;
            String value;
            switch(n.binding){
                case TITLE:value=s.title.isEmpty()?"Sin metadatos":s.title;break;
                case ARTIST:value=s.artist;break;
                case SOURCE:value=s.source==MediaState.Source.LOCAL?"Música local":s.source==MediaState.Source.FM?"Radio FM":s.source==MediaState.Source.A2DP?"Bluetooth A2DP":s.source==MediaState.Source.OTHER?"Sesión Android · fuente sin identificar":"Sin fuente seleccionada";break;
                case STATE:value=s.link==MediaState.Link.DENIED?"Permiso rechazado":s.link==MediaState.Link.ERROR?"Error de comunicación":s.link==MediaState.Link.DISCONNECTED?"Servicio desconectado":s.playback==MediaState.Playback.PLAYING?"Reproduciendo":s.playback==MediaState.Playback.PAUSED?"En pausa":"Estado desconocido";break;
                case TIME:value=new java.text.SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date());break;
                case PROVENANCE:value=s.simulated?"SIMULACIÓN · datos de prueba · sin autoradio":"ANDROID · sin validación física";break;
                case SCENARIO:value=scenario;break;
                case PLAY_LABEL:value=s.playback==MediaState.Playback.PLAYING?"Pausar":"Reproducir";break;
                case PROGRESS_TIME:value=s.hasProgress()?time(s.positionMs)+" / "+time(s.durationMs):"";break;
                default:value=n.text;
            }
            ((TextView)v).setText(value);v.setContentDescription(value);
        }
        View play=findViewWithTag("play");if(play instanceof TextView){String label=s.playback==MediaState.Playback.PLAYING?"Pausar":"Reproducir";((TextView)play).setText(label);play.setContentDescription(label);}
    }
    public static String time(long ms){return String.format(Locale.US,"%d:%02d",ms/60000,(ms/1000)%60);}
}
