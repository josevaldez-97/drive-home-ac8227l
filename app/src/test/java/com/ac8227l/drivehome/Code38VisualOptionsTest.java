package com.ac8227l.drivehome;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
public class Code38VisualOptionsTest {
    @Test public void onlyPublicFormatHttpsLinksAreHandedToBrowser() {
        assertEquals("cdn.example.org",WallpaperLinkImport.parse(" https://cdn.example.org/a.png ").getHost());
        assertNull(WallpaperLinkImport.parse("http://cdn.example.org/a.png"));
        assertNull(WallpaperLinkImport.parse("file:///sdcard/a.png"));
        assertNull(WallpaperLinkImport.parse("https://user@cdn.example.org/a.png"));
        assertNull(WallpaperLinkImport.parse("https:///a.png"));
    }

    @Test public void scaleAndNeedleBelongToEachInstanceAndKeepExistingWireFormat() throws Exception {
        DashboardStore store=new DashboardStore(RuntimeEnvironment.getApplication(),5);
        WidgetRegistry speed=WidgetRegistry.get("speed");
        DashboardLayout layout=DashboardLayout.universal("Libre")
                .with(new WidgetPlacement("left",speed,0,0,6,4))
                .with(new WidgetPlacement("right",speed,6,0,6,4));
        UniversalStyle style=layout.style.change(false,"left",UniversalStyle.Key.SPEED_SCALE,120)
                .change(false,"right",UniversalStyle.Key.SPEED_SCALE,240)
                .change(false,"left",UniversalStyle.Key.SPEED_NEEDLE,0xffdfa020);
        DashboardLayout restored=store.decode(store.encode(layout.styled(style)));
        assertEquals(Integer.valueOf(120),restored.style.get(false,restored.widget("left"),UniversalStyle.Key.SPEED_SCALE));
        assertEquals(Integer.valueOf(240),restored.style.get(false,restored.widget("right"),UniversalStyle.Key.SPEED_SCALE));
        assertEquals(Integer.valueOf(0xffdfa020),restored.style.get(false,restored.widget("left"),UniversalStyle.Key.SPEED_NEEDLE));
        assertNull(restored.style.get(false,restored.widget("right"),UniversalStyle.Key.SPEED_NEEDLE));
    }
}
