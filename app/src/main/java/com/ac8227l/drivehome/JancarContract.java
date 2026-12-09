package com.ac8227l.drivehome;
import android.graphics.Bitmap;
import android.media.session.PlaybackState;
import android.os.*;
import java.nio.ByteBuffer;

/** Media callback payload adapted from web-gdl JancarBridge.MediaInfoCallback (The Unlicense). */
final class JancarContract {
 static final String MEDIA="com.jancar.services.media.IMedia",CALLBACK="com.jancar.services.media.IMediaInfoCallback";
 // IVIMedia.Type and IVIMedia.MediaState from upstream MediaState.java.
 static final int TYPE_NONE=-1,TYPE_MUSIC=0,TYPE_RADIO=1,TYPE_VIDEO=2,TYPE_A2DP=7,TYPE_THIRD_PARTY=20;
 static final int STATE_STOPPED=1,STATE_PAUSED=2,STATE_PLAYING=3;
 static final int MAX_PIXELS=512*512,MAX_BYTES=MAX_PIXELS*4,MAX_PARCEL=MAX_BYTES+32768;
 static final class Event {
  final int code,type,state,position,duration,index,total;final String title,artist;final Bitmap cover;final boolean favorite;
  Event(int code,int type,int state,int position,int duration,int index,int total,String title,String artist,Bitmap cover,boolean favorite){this.code=code;this.type=type;this.state=state;this.position=position;this.duration=duration;this.index=index;this.total=total;this.title=title;this.artist=artist;this.cover=cover;this.favorite=favorite;}
 }
 static int integer(Parcel p){if(p.dataAvail()<4)throw new IllegalArgumentException("Truncated integer");return p.readInt();}
 private static String string(Parcel p){if(p.dataAvail()<4)throw new IllegalArgumentException("Truncated string");String s=p.readString();if(s!=null&&s.length()>4096)throw new IllegalArgumentException("Long metadata");return s==null?null:s.substring(0,Math.min(200,s.length()));}
 static Event parse(int code,Parcel p){
  if(code<1||code>4||p.dataSize()>MAX_PARCEL)throw new IllegalArgumentException("Callback size/code");p.enforceInterface(CALLBACK);
  int type=integer(p),state=-1,position=-1,duration=-1,index=0,total=0;String title=null,artist=null;Bitmap cover=null;boolean favorite=false;
  if(code==1){title=string(p);artist=string(p);int w=integer(p),h=integer(p);
   // The reference service can send RGB565 artwork wider than 512 within the
   // existing Binder byte budget. Retain at most 512px in the presentation state.

   if(p.dataAvail()<4)throw new IllegalArgumentException("Truncated cover");byte[] pixels=p.createByteArray();
   index=integer(p);total=integer(p);int fav=integer(p);favorite=fav!=0;
   if(p.dataAvail()!=0)throw new IllegalArgumentException("Trailing callback data");
   if(pixels!=null&&pixels.length>0){long count=(long)w*h;if(w<=0||h<=0||w>1024||h>1024||pixels.length>MAX_BYTES||(pixels.length!=count*4&&pixels.length!=count*2))throw new IllegalArgumentException("Cover buffer");cover=Bitmap.createBitmap(w,h,pixels.length==count*4?Bitmap.Config.ARGB_8888:Bitmap.Config.RGB_565);cover.copyPixelsFromBuffer(ByteBuffer.wrap(pixels));if(w>512||h>512){float scale=512f/Math.max(w,h);Bitmap small=Bitmap.createScaledBitmap(cover,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)),true);if(small!=cover)cover.recycle();cover=small;}}
  }else if(code==2){state=integer(p);position=integer(p);duration=integer(p);}
  else if(code==3){state=integer(p);} // Media zone identifiers are retained only as protocol data.
  if(p.dataAvail()!=0)throw new IllegalArgumentException("Trailing callback data");
  return new Event(code,type,state,position,duration,index,total,title,artist,cover,favorite);
 }
 static String source(int type){switch(type){case TYPE_NONE:return null;case TYPE_MUSIC:return "Jancar · Música";case TYPE_RADIO:return "Jancar · Radio FM";case TYPE_VIDEO:return "Jancar · Vídeo";case TYPE_A2DP:return "Jancar · Bluetooth A2DP";case TYPE_THIRD_PARTY:return "Jancar · aplicación no identificada";default:return "Jancar · tipo "+type;}}
 static int playback(int raw){switch(raw){case STATE_STOPPED:return PlaybackState.STATE_STOPPED;case STATE_PAUSED:return PlaybackState.STATE_PAUSED;case STATE_PLAYING:return PlaybackState.STATE_PLAYING;default:return PlaybackState.STATE_NONE;}}
 static void writeRequest(Parcel data,int code,IBinder callback){data.writeInterfaceToken(MEDIA);switch(code){case 5:case 6:if(callback==null)throw new IllegalArgumentException("Missing callback");data.writeStrongBinder(callback);break;case 7:case 15:case 16:case 17:case 18:case 19:case 22:break;default:throw new IllegalArgumentException("Unverified operation");}}
}
