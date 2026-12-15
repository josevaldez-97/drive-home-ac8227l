package com.ac8227l.drivehome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import com.ac8227l.drivehome.driving.FuelMath;
import com.ac8227l.drivehome.driving.VehicleRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UniversalBackupTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final String photo = "wall_0123456789abcdef0123456789abcdef.png";
    private final String background = "wall_abcdef0123456789abcdef0123456789.png";

    @Test public void fullZipReusesImageBytesAndRestoresLegacyConfigurations() throws Exception {
        byte[] png = png(Color.RED);
        File folder = new File(context.getFilesDir(),"wallpapers");
        assertTrue(folder.mkdirs() || folder.isDirectory());
        File image = new File(folder,photo), wall = new File(folder,background);
        Files.write(image.toPath(),png);
        Files.write(wall.toPath(),png);
        VisualLabState state = new VisualLabState(2);
        state.vehicleImage = photo;
        state.wallpaper = background;
        assertTrue(context.getSharedPreferences("visual_lab_v1",0).edit()
                .putString("preset_2",state.json().toString()).commit());
        assertTrue(context.getSharedPreferences("wallpaper_gallery",0).edit()
                .putString("visual-night-2",background).putBoolean(photo,true).commit());

        VehicleRepository repository = new VehicleRepository(context);
        try {
            repository.awaitIdle();
            repository.correctKm(12345,null);
            repository.saveFuel(FuelMath.purchase(1700000000000L,12345,30,210000,true),null);
            String[] vehicle = new String[1];
            repository.exportData(text->vehicle[0]=text);
            repository.awaitIdle();
            shadowOf(android.os.Looper.getMainLooper()).idle();
            assertNotNull(vehicle[0]);
            UniversalBackupArchive full = UniversalBackupArchive.capture(context,UniversalBackupArchive.ALL,vehicle[0]);
            byte[] zip = zip(full);
            assertEquals(1,members(zip).keySet().stream().filter(name->name.startsWith("imagenes/")).count());
            UniversalBackupArchive imported = read(zip);
            assertTrue(imported.summary().contains("1 cargas"));
            assertEquals(vehicle[0],imported.json(UniversalBackupArchive.VEHICLE_JSON));
            assertTrue(image.delete());
            assertTrue(wall.delete());
            List<File> added = new ArrayList<>();
            imported.installImages(context,added);
            assertEquals(2,added.size());
            assertArrayEquals(png,Files.readAllBytes(image.toPath()));
            assertArrayEquals(png,Files.readAllBytes(wall.toPath()));
            imported.installImages(context,added);
            assertEquals(2,added.size());
            assertTrue(VisualLabBackup.restore(context,imported.json(UniversalBackupArchive.VISUAL_JSON)));
            PersonalizationBackup.restore(context,imported.json(UniversalBackupArchive.SETTINGS_JSON));
            imported.restoreGallery(context);
            assertEquals(photo,VisualLabState.load(context,2).vehicleImage);
            assertEquals(background,VisualLabState.load(context,2).wallpaper);

            repository.correctKm(54321,null);
            repository.importData(imported.json(UniversalBackupArchive.VEHICLE_JSON),error->assertNull(error));
            repository.awaitIdle();
            shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(12345,repository.snapshot().trip.vehicleKm(),.01);
            assertEquals(30,repository.snapshot().fuel.get(0).litres,.01);
            assertEquals(210000,repository.snapshot().fuel.get(0).total,.01);

            byte[] other = png(Color.BLUE);
            Files.write(image.toPath(),other);
            assertThrows(IOException.class,()->imported.checkImages(context));
            assertArrayEquals(other,Files.readAllBytes(image.toPath()));
        } finally {
            repository.close();
            repository.awaitClosed();
        }
    }

    @Test public void selectiveArchiveRejectsTamperingAndTruncation() throws Exception {
        UniversalBackupArchive archive = UniversalBackupArchive.capture(context,UniversalBackupArchive.SETTINGS,null);
        byte[] zip = zip(archive);
        assertNull(read(zip).json(UniversalBackupArchive.VEHICLE_JSON));
        assertNull(read(zip).json(UniversalBackupArchive.VISUAL_JSON));
        Map<String,byte[]> corrupt = members(zip);
        corrupt.put(UniversalBackupArchive.SETTINGS_JSON,"{}".getBytes(StandardCharsets.UTF_8));
        assertThrows(IOException.class,()->read(write(corrupt)));
        Map<String,byte[]> unsafe = members(zip);
        unsafe.put("../outside",new byte[]{1});
        assertThrows(IOException.class,()->read(write(unsafe)));
        assertThrows(IOException.class,()->read(Arrays.copyOf(zip,zip.length-22)));
    }

    @Test public void readsEarlierVisualZipWithoutCustomEntry() throws Exception {
        Map<String,byte[]> entries = members(zip(UniversalBackupArchive.capture(context,UniversalBackupArchive.VISUAL,null)));
        assertNotNull(entries.remove(UniversalBackupArchive.CUSTOM_JSON));
        entries.remove("SHA256SUMS");
        StringBuilder checksums = new StringBuilder();
        java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
        for (Map.Entry<String,byte[]> entry : entries.entrySet()) {
            for (byte value : digest.digest(entry.getValue()))
                checksums.append(String.format(Locale.ROOT,"%02x",value & 255));
            checksums.append("  ").append(entry.getKey()).append('\n');
        }
        entries.put("SHA256SUMS",checksums.toString().getBytes(StandardCharsets.UTF_8));
        UniversalBackupArchive legacy = read(write(entries));
        assertNotNull(legacy.json(UniversalBackupArchive.VISUAL_JSON));
        assertNull(legacy.json(UniversalBackupArchive.CUSTOM_JSON));
    }

    @Test public void missingReferencedPhotoDoesNotProduceIncompleteArchive() throws Exception {
        VisualLabState state = new VisualLabState(2);
        state.vehicleImage = photo;
        assertTrue(context.getSharedPreferences("visual_lab_v1",0).edit()
                .putString("preset_2",state.json().toString()).commit());
        assertThrows(IOException.class,()->UniversalBackupArchive.capture(context,UniversalBackupArchive.VISUAL,null));
    }

    @Test public void recoveryPreviewCanCancelAndExplicitConfirmationRemovesPendingMarker() throws Exception {
        org.robolectric.android.controller.ActivityController<android.app.Activity> controller =
                org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup();
        android.app.Activity activity = controller.get();
        VehicleRepository repository = new VehicleRepository(activity);
        java.util.concurrent.ExecutorService worker = java.util.concurrent.Executors.newSingleThreadExecutor();
        UniversalBackupFlow flow = new UniversalBackupFlow(activity,repository,worker,
                message->{},()->{});
        try {
            File saved = new File(activity.getFilesDir(),"vehicle-backup-recovery.zip");
            File pending = new File(activity.getFilesDir(),"vehicle-backup-pending");
            android.content.SharedPreferences prefs = activity.getSharedPreferences("drivehome",0);
            assertTrue(prefs.edit().putInt("g_brightness_v36",55).commit());
            UniversalBackupArchive.capture(activity,UniversalBackupArchive.SETTINGS,null)
                    .write(new FileOutputStream(saved));
            assertTrue(pending.createNewFile());
            assertTrue(prefs.edit().putInt("g_brightness_v36",80).commit());

            flow.recover();
            drain(worker);
            org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(-2).performClick();
            drain(worker);
            assertEquals(80,prefs.getInt("g_brightness_v36",0));
            assertTrue(pending.exists());

            flow.recover();
            drain(worker);
            org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();
            drain(worker);
            assertEquals(55,prefs.getInt("g_brightness_v36",0));
            assertFalse(pending.exists());
            assertTrue(saved.isFile());
        } finally {
            flow.close();
            worker.shutdownNow();
            repository.close();
            repository.awaitClosed();
            controller.pause().stop().destroy();
        }
    }

    private static void drain(java.util.concurrent.ExecutorService worker) throws Exception {
        shadowOf(android.os.Looper.getMainLooper()).idle();
        worker.submit(()->{}).get(10,java.util.concurrent.TimeUnit.SECONDS);
        shadowOf(android.os.Looper.getMainLooper()).idle();
    }

    private UniversalBackupArchive read(byte[] zip) throws Exception {
        return UniversalBackupArchive.read(context,new ByteArrayInputStream(zip));
    }

    private static byte[] zip(UniversalBackupArchive archive) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        archive.write(out);
        return out.toByteArray();
    }

    private static Map<String,byte[]> members(byte[] bytes) throws IOException {
        Map<String,byte[]> result = new TreeMap<>();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                UniversalBackupArchive.copy(in,out,1024*1024);
                result.put(entry.getName(),out.toByteArray());
            }
        }
        return result;
    }

    private static byte[] write(Map<String,byte[]> entries) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (Map.Entry<String,byte[]> entry : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue());
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private static byte[] png(int color) {
        Bitmap bitmap = Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(color);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,bytes));
        bitmap.recycle();
        return bytes.toByteArray();
    }
}
