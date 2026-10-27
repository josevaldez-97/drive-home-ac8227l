package com.ac8227l.drivehome;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class EnvironmentTest {
 @Test public void nativeCanvasWorks() {
  Bitmap b=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
  new Canvas(b).drawColor(Color.BLUE);
  assertEquals(Color.BLUE,b.getPixel(30,30));
 }
}
