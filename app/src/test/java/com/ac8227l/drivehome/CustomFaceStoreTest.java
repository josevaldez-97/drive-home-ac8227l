package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.*;
import java.util.Collections;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CustomFaceStoreTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final CustomFaceStore store = new CustomFaceStore(context);

    @Test public void snapshotsAndDuplicatesIndependentInstancesWithoutMutatingOrigin() throws Exception {
        DashboardLayout source = DashboardLayout.sport().add("app",0,4,2,1);
        source = source.styled(source.style.change(false,"speed",UniversalStyle.Key.OPACITY,0)
                .change(true,"speed",UniversalStyle.Key.NUMBER,0xffee4422)
                .link("app",Collections.singletonList("org.missing/.Activity")));
        String baseline = DashboardStore.encode(2,source);
        CustomFaceStore.Face first = store.createCopy(2,"Viaje diario",source);
        CustomFaceStore.Face second = store.duplicate(first.id,"Ruta larga");
        assertTrue(first.layout.universal());
        assertEquals(2,first.origin);
        assertNotEquals(first.id,second.id);
        WidgetPlacement a = widget(first,"speed"), b = widget(second,"speed");
        assertNotEquals(a.instanceId,b.instanceId);
        assertEquals(0,second.layout.style.resolve(false,b).opacity);
        assertEquals(Integer.valueOf(0xffee4422),second.layout.style.local(true,b,UniversalStyle.Key.NUMBER));
        assertEquals(Collections.singletonList("org.missing/.Activity"),
                second.layout.style.links(widget(second,"app").instanceId));
        assertEquals(baseline,DashboardStore.encode(2,source));
        assertEquals(first.layout.dayImage,second.layout.dayImage);

        VisualLabState changed = new VisualLabState(2);
        changed.wallpaper = "night";
        assertTrue(context.getSharedPreferences("visual_lab_v1",0).edit().putString("preset_2",changed.json().toString()).commit());
        assertEquals(first.baseAppearance().wallpaper,new CustomFaceStore(context).open(first.id).baseAppearance().wallpaper);
    }

    @Test public void previewsDoNotWriteAndLifecycleRejectsStaleEdits() throws Exception {
        assertTrue(context.getSharedPreferences("dashboard_v1",0).edit()
                .putString(DashboardBackup.PENDING,"preexisting").commit());
        CustomFaceStore.Face face = store.createCopy(2,"Trabajo",DashboardLayout.sport());
        assertTrue(context.getSharedPreferences("dashboard_v1",0).contains(DashboardBackup.PENDING));
        String before = store.exportData();
        assertEquals(face.id,store.list().get(0).id);
        CustomFaceStore.Face opened = store.open(face.id);
        opened.layout.styled(new UniversalStyle()); // Discarded edit.
        assertEquals(before,store.exportData());
        CustomFaceStore.Face renamed = store.rename(face.id,face.revision,"  Trabajo nuevo  ");
        assertEquals(face.id,renamed.id);
        assertEquals("Trabajo nuevo",renamed.name);
        assertThrows(JSONException.class,()->store.save(face.id,face.revision,opened.layout));
        CustomFaceStore.Face saved = store.save(renamed.id,renamed.revision,
                renamed.layout.styled(renamed.layout.style.change(false,UniversalStyle.ALL,UniversalStyle.Key.OPACITY,25)));
        assertEquals(Integer.valueOf(25),store.open(saved.id).layout.style.local(false,null,UniversalStyle.Key.OPACITY));
        store.activate(saved.id);
        assertEquals(saved.id,new CustomFaceStore(context).active().id);
        assertThrows(JSONException.class,()->store.delete("2",saved.revision));
        store.delete(saved.id,saved.revision);
        assertNull(store.open(saved.id));
        assertNull(store.active());
        assertEquals(saved.id,store.deleted().get(0).id);
        assertEquals(saved.id,store.recover(saved.id).id);
        assertNull(store.active());
    }

    @Test public void zipContainsNamedFacesAndRealBackgroundWithSafeRestore() throws Exception {
        String image = "wall_0123456789abcdef0123456789abcdef.png";
        File folder = new File(context.getFilesDir(),"wallpapers");
        assertTrue(folder.mkdirs() || folder.isDirectory());
        File background = new File(folder,image);
        Bitmap pixels = Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888);
        pixels.eraseColor(Color.GREEN);
        try (OutputStream out = new FileOutputStream(background)) {
            assertTrue(pixels.compress(Bitmap.CompressFormat.PNG,100,out));
        } finally {
            pixels.recycle();
        }
        VisualLabState appearance = new VisualLabState(2);
        appearance.wallpaper = image;
        CustomFaceStore.Face face = store.createCopy(2,"Con fondo",
                DashboardLayout.sport().images(false,DashboardStore.image(appearance)));
        store.activate(face.id);
        byte[] data;
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            UniversalBackupArchive.capture(context,UniversalBackupArchive.VISUAL,null).write(bytes);
            data = bytes.toByteArray();
        }
        CustomFaceStore.Face renamed = store.rename(face.id,face.revision,"Modificada");
        assertTrue(background.delete());
        UniversalBackupArchive archive = UniversalBackupArchive.read(context,new ByteArrayInputStream(data));
        assertFalse(background.exists());
        assertEquals("Modificada",store.active().name);
        assertThrows(IOException.class,()->store.replaceFromBackup(archive.json(UniversalBackupArchive.CUSTOM_JSON)));
        archive.installImages(context,new java.util.ArrayList<>());
        store.replaceFromBackup(archive.json(UniversalBackupArchive.CUSTOM_JSON));
        assertTrue(background.isFile());
        assertEquals("Con fondo",store.active().name);
        assertEquals(face.id,store.active().id);
        assertThrows(JSONException.class,()->store.save(face.id,renamed.revision,renamed.layout));
        String restored = store.exportData();
        store.replaceFromBackup(archive.json(UniversalBackupArchive.CUSTOM_JSON));
        assertEquals(restored,store.exportData());
    }

    private static WidgetPlacement widget(CustomFaceStore.Face face,String type) {
        for (WidgetPlacement placement : face.layout.widgets) if (placement.typeId.equals(type)) return placement;
        throw new AssertionError(type);
    }
}
