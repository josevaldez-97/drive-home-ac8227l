package com.ac8227l.drivehome;
import android.graphics.drawable.*;
import android.widget.TextView;
/** Design Kit0.5 surfaces and shared center-control binder; availability still comes exclusively from the provider. */
final class MediaControlStyle {
 static StateListDrawable background(){StateListDrawable states=new StateListDrawable();states.addState(new int[]{android.R.attr.state_pressed},surface(0xff205574,0xff39c6e8));states.addState(new int[]{},surface(0xff14283b,0xff36566e));return states;}
 private static GradientDrawable surface(int fill,int stroke){GradientDrawable shape=new GradientDrawable();shape.setColor(fill);shape.setCornerRadius(16);shape.setStroke(1,stroke);return shape;}
 private static final class GlyphBinding {final MediaGlyph glyph;final boolean left;GlyphBinding(int type,boolean left){glyph=new MediaGlyph(type);this.left=left;}}
 static void bindGlyph(TextView button,int type,int size,boolean left){
  Object existing=button.getTag(R.id.media_glyph_binding);GlyphBinding binding=existing instanceof GlyphBinding?(GlyphBinding)existing:null;
  boolean created=binding==null||binding.left!=left;if(created){binding=new GlyphBinding(type,left);button.setTag(R.id.media_glyph_binding,binding);}else binding.glyph.type(type);
  android.graphics.Rect bounds=binding.glyph.getBounds();boolean resized=bounds.width()!=size||bounds.height()!=size;if(resized)binding.glyph.setBounds(0,0,size,size);
  if(created||resized){if(left)button.setCompoundDrawables(binding.glyph,null,null,null);else button.setCompoundDrawables(null,binding.glyph,null,null);}
  if(left){int padding=Math.max(0,(button.getLayoutParams().width-size)/2);if(button.getPaddingLeft()!=padding||button.getPaddingTop()!=0||button.getPaddingRight()!=0||button.getPaddingBottom()!=0)button.setPadding(padding,0,0,0);}
 }
 static void bindCenterControl(TextView button,MediaPanel media,MediaState state,int glyphSizePx,boolean leftDrawable,float disabledAlpha){
  long action=MediaActions.centerAction(state.playback);
  int glyphType=action==android.media.session.PlaybackState.ACTION_PAUSE?MediaGlyph.PAUSE:action==android.media.session.PlaybackState.ACTION_PLAY?MediaGlyph.PLAY:MediaGlyph.PLAY_PAUSE;
  bindGlyph(button,glyphType,glyphSizePx,leftDrawable);
  String reason=media.centerBlockedReason(state);
  String description=MediaActions.centerDescription(state.playback);
  NativeUi.description(button,reason==null?description:description+": "+reason);
  NativeUi.enabled(button,reason==null);
  NativeUi.alpha(button,button.isEnabled()?1f:disabledAlpha);
 }
}
