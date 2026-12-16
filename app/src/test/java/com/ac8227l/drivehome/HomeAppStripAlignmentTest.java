package com.ac8227l.drivehome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27, qualifiers="w1024dp-h600dp-land-mdpi")
public class HomeAppStripAlignmentTest {
    @Test public void compactAlignmentMovesWholeTileAndKeepsScrollableAppsAccessible() {
        Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
        AppRepository repository=new AppRepository(activity);
        try {
            List<AppRepository.Entry> entries=new ArrayList<>();
            List<String> ids=new ArrayList<>();
            for(int i=0;i<24;i++){
                ComponentName name=new ComponentName("example.compact"+i,"example.compact"+i+".Main");
                ActivityInfo info=shadowOf(activity.getPackageManager()).addActivityIfNotPresent(name);
                info.exported=true;
                info.enabled=true;
                info.applicationInfo.enabled=true;
                entries.add(new AppRepository.Entry(i%2==0?"Mapa":"Música USB",name.getPackageName(),name.getClassName()));
                ids.add(name.flattenToString());
            }
            for(int screenHeight:new int[]{534,600}) for(int count:new int[]{1,2,5,24}) {
                List<String> configured=new ArrayList<>(ids.subList(0,count));
                configured.add(1,"example.absent/.Main");
                List<String> launches=new ArrayList<>();
                int[] edits={0};
                HomeAppStrip strip=new HomeAppStrip(activity,repository,entries,launches::add,
                        ()->edits[0]++,screenHeight/600f,configured,Collections.singletonList(ids.get(0)));
                strip.responsiveGroup();
                measure(strip,screenHeight,count);
                View first=strip.findViewWithTag("home-app:"+ids.get(0));
                ImageView icon=first.findViewById(R.id.dash_icon);
                TextView label=first.findViewById(R.id.dash_label);
                View missing=strip.findViewWithTag("home-app:example.absent/.Main");
                View last=strip.findViewWithTag("home-app:"+ids.get(count-1));
                int left=first.getLeft(), iconLeft=left+icon.getLeft();
                assertEquals(View.GONE,missing.getVisibility());
                assertTrue(label.getText().toString().startsWith("★ "));
                assertTrue(first.getWidth()>=48 && first.getHeight()>=48);
                if(count<24){
                    assertTrue(first.getWidth()<200);
                    strip.groupAppearance(Gravity.CENTER_HORIZONTAL,100);
                    measure(strip,screenHeight,count);
                    int center=first.getLeft();
                    assertTrue("center moves tile "+count+" @ "+screenHeight,center>left);
                    assertEquals(center-left,center+icon.getLeft()-iconLeft);
                    strip.groupAppearance(Gravity.RIGHT,100);
                    measure(strip,screenHeight,count);
                    assertTrue(first.getLeft()>center);
                    assertEquals(strip.getWidth(),last.getRight());
                }else{
                    assertTrue(last.getRight()>strip.getWidth());
                    strip.scrollTo(last.getRight(),0);
                    assertTrue(strip.getScrollX()>0);
                }
                int before=icon.getWidth();
                strip.groupAppearance(Gravity.LEFT,125);
                measure(strip,screenHeight,count);
                assertTrue(icon.getWidth()>before);
                assertEquals(icon.getWidth(),icon.getHeight());
                assertTrue(last.performClick());
                assertEquals(Collections.singletonList(ids.get(count-1)),launches);
                assertTrue(first.performLongClick());
                assertEquals(1,edits[0]);
            }
        } finally {
            repository.close();
        }
    }

    private static void measure(HomeAppStrip view,int screenHeight,int count) {
        // A narrow 3-cell widget on the 1024 px grid reproduces the single-tile failure.
        int width=count==1?132:1024;
        view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(screenHeight/6,View.MeasureSpec.EXACTLY));
        view.layout(0,0,width,screenHeight/6);
    }
}
