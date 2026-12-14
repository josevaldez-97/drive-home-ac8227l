package com.ac8227l.drivehome;

import android.graphics.Rect;
import android.view.View;
import org.robolectric.RuntimeEnvironment;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.Collections;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
public class Code38FoundationTest {
    private static WidgetPlacement speed(String id, int x, int y) {
        return new WidgetPlacement(id, WidgetRegistry.get("speed"), x, y, 4, 4);
    }

    @Test public void rightEdgeAndLastRowUseFullUniversalMask() {
        DashboardLayout layout = DashboardLayout.universal("Prueba").with(speed("a", 20, 8));
        assertEquals(24, layout.columns);
        assertEquals(12, layout.rows);
        assertFalse(GridOccupancy.accepts(layout, speed("b", 19, 8)));
        assertFalse(GridOccupancy.accepts(layout, speed("b", 21, 8)));
        assertFalse(GridOccupancy.accepts(layout, speed("b", 20, 9)));
        assertFalse(GridOccupancy.accepts(layout, speed("b", -1, 8)));
        assertTrue(GridOccupancy.accepts(layout, speed("a", 19, 8)));
        assertTrue(GridOccupancy.accepts(layout, speed("b", 16, 8)));
        assertFalse(GridOccupancy.accepts(layout, speed("b", 0, 0).position(0, 0, 3, 4)));
    }

    @Test public void sameTypeCanMoveAndRemoveIndependently() {
        DashboardLayout layout = DashboardLayout.universal("Prueba")
                .with(speed("a", 0, 0)).with(speed("b", 4, 0));
        DashboardLayout moved = layout.with(layout.widget("a").position(0, 1, 4, 4));
        assertEquals("speed", moved.widget("a").typeId);
        assertEquals("a", moved.widget("a").instanceId);
        assertEquals(0, moved.widget("b").row);
        assertNull(moved.without("a").widget("a"));
        assertNotNull(moved.without("a").widget("b"));
    }

    @Test public void duplicateRemapsStyleAndApplicationBindings() {
        WidgetRegistry app = WidgetRegistry.get("app");
        DashboardLayout original = DashboardLayout.universal("Prueba")
                .with(new WidgetPlacement("left", app, 0, 0, 4, 2))
                .with(new WidgetPlacement("right", app, 4, 0, 4, 2));
        original = original.styled(original.style
                .change(false, "left", UniversalStyle.Key.OPACITY, 0)
                .change(false, "right", UniversalStyle.Key.OPACITY, 100)
                .link("left", Collections.singletonList("music"))
                .link("right", Collections.singletonList("maps")));
        DashboardLayout copy = original.duplicateInstances();
        WidgetPlacement left = copy.widgets.get(0), right = copy.widgets.get(1);
        assertNull(copy.widget("left"));
        assertNotEquals(left.instanceId, right.instanceId);
        assertEquals(Integer.valueOf(0), copy.style.local(false, left, UniversalStyle.Key.OPACITY));
        assertEquals(Integer.valueOf(100), copy.style.local(false, right, UniversalStyle.Key.OPACITY));
        assertEquals(Collections.singletonList("music"), copy.style.links(left.instanceId));
        assertEquals(Collections.singletonList("maps"), copy.style.links(right.instanceId));
        assertNull(copy.style.links("left"));
    }

    @Test public void editorAddsTwoInstancesOfSameTypeAndCancelsDraft() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        DashboardRenderer.Host host = new DashboardRenderer.Host() {
            @Override public View createWidget(WidgetPlacement item) { return new View(context); }
            @Override public View createDock() { return new View(context); }
        };
        LayoutEditor editor = new LayoutEditor(context, host, DashboardLayout.universal("Prueba"));
        editor.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(534, View.MeasureSpec.EXACTLY));
        editor.layout(0, 0, 1024, 534);
        editor.beginEditing();
        assertTrue(editor.add(WidgetRegistry.get("speed")));
        assertTrue(editor.add(WidgetRegistry.get("speed")));
        assertNotEquals(editor.draft().widgets.get(0).instanceId, editor.draft().widgets.get(1).instanceId);
        editor.removeSelected();
        assertEquals(1, editor.draft().widgets.size());
        editor.cancel();
        assertTrue(editor.home().widgets.isEmpty());
    }

    @Test public void measuredBoundsPreserveProportionsAndSpecialPanelMinimums() {
        for (int height : new int[]{534, 600}) {
            DashboardGrid grid = new DashboardGrid(new Rect(0, 0, 1024, height), 8, 1);
            WidgetPlacement legacy = speed("a", 8, 2);
            Rect oldBounds = grid.bounds(legacy);
            grid.dimensions(DashboardLayout.universal("Prueba"));
            assertEquals(oldBounds, grid.bounds(legacy.position(16, 4, 8, 8)));
            assertTrue(grid.fitsTouchTargets(speed("a", 20, 8)));
            WidgetPlacement media = new WidgetPlacement("panel", WidgetRegistry.get("media"), 0, 0, 16, 12);
            assertTrue(DashboardTemplates.fitsPanel(106, media, true));
            assertFalse(DashboardTemplates.fitsPanel(106, media.position(0, 0, 15, 12), true));
        }
    }
}
