package com.ac8227l.drivehome;
import android.graphics.drawable.*;
import android.widget.TextView;
/** Design Kit0.5 surfaces and shared center-control binder; availability still comes exclusively from the provider. */
final class MediaControlStyle {
 static StateListDrawable background(){StateListDrawable states=new StateListDrawable();states.addState(new int[]{android.R.attr.state_pressed},surface(0xff205574,0xff39c6e8));states.addState(new int[]{},surface(0xff14283b,0xff36566e));return states;}
 private static GradientDrawable surface(int fill,int stroke){GradientDrawable shape=new GradientDrawable();shape.setColor(fill);shape.setCornerRadius(16);shape.setStroke(1,stroke);return shape;}
 static void bindCenterControl(TextView button,MediaPanel media,MediaState state,int glyphSizePx,boolean leftDrawable,float disabledAlpha){
  long action=MediaActions.centerAction(state.playback);
  int glyphType=action==android.media.session.PlaybackState.ACTION_PAUSE?MediaGlyph.PAUSE:action==android.media.session.PlaybackState.ACTION_PLAY?MediaGlyph.PLAY:MediaGlyph.PLAY_PAUSE;
  MediaGlyph glyph=new MediaGlyph(glyphType);glyph.setBounds(0,0,glyphSizePx,glyphSizePx);
  if(leftDrawable){button.setCompoundDrawables(glyph,null,null,null);button.setPadding(Math.max(0,(button.getLayoutParams().width-glyphSizePx)/2),0,0,0);}
  else button.setCompoundDrawables(null,glyph,null,null);
  String reason=media.centerBlockedReason(state);
  String description=MediaActions.centerDescription(state.playback);
  button.setContentDescription(reason==null?description:description+": "+reason);
  button.setEnabled(reason==null);
  button.setAlpha(button.isEnabled()?1f:disabledAlpha);
 }
}
