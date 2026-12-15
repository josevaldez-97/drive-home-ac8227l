package com.ac8227l.drivehome;

import android.content.Context;
import android.os.Looper;
import com.ac8227l.drivehome.driving.FuelMath;
import com.ac8227l.drivehome.driving.VehicleRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=27)
public class VehicleHistoryMergeTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test public void combinesThroughExistingImportWithoutDuplicatingRowsOrChangingOdometer() throws Exception {
        VehicleRepository repository = new VehicleRepository(context);
        try {
            repository.awaitIdle();
            repository.correctKm(12345,null);
            repository.saveFuel(FuelMath.purchase(1700000000000L,12345,30,210000,true),null);
            String current = export(repository);
            JSONObject original = new JSONObject(current);
            JSONObject same = new JSONObject(original.getJSONArray("fuel").getJSONObject(0).toString()).put("id",99);
            JSONObject novel = new JSONObject(same.toString()).put("id",1).put("time",1700000010000L)
                    .put("km",12400);
            JSONObject remote = new JSONObject(current).put("fuel",new JSONArray().put(same).put(novel));
            remote.getJSONObject("trip").put("vehicleBaseKm",42000);
            VehicleHistoryMerge proposal = new VehicleHistoryMerge(current,remote.toString());
            assertEquals(2,proposal.duplicates);
            assertEquals(1,proposal.additions);
            assertTrue(proposal.conflicts.isEmpty());
            assertFalse(proposal.unchanged(remote.toString()));
            String merged = proposal.resolve(new boolean[0]);
            String[] error = {"not completed"};
            repository.importData(merged,value->error[0]=value);
            repository.awaitIdle();
            shadowOf(Looper.getMainLooper()).idle();
            assertNull(error[0]);
            assertEquals(2,repository.snapshot().fuel.size());
            assertEquals(12345,repository.snapshot().trip.vehicleKm(),.01);
            VehicleHistoryMerge repeated = new VehicleHistoryMerge(export(repository),remote.toString());
            assertEquals(3,repeated.duplicates);
            assertEquals(0,repeated.additions);
            assertTrue(repeated.conflicts.isEmpty());
            assertTrue(repeated.unchanged(repeated.resolve(new boolean[0])));
        } finally {
            repository.close();
            repository.awaitClosed();
        }
    }

    @Test public void resolvesFuelAndDailyStatisticsExplicitly() throws Exception {
        JSONObject current = snapshot();
        current.getJSONArray("fuel").put(new JSONObject().put("id",1).put("time",100).put("litres",30));
        current.getJSONArray("days").put(new JSONObject().put("day","2026-01-10").put("metres",3000));
        current.getJSONObject("motionDays").put("2026-01-10",new JSONObject().put("peak",60));
        JSONObject incoming = new JSONObject(current.toString());
        incoming.getJSONArray("fuel").getJSONObject(0).put("id",99).put("litres",31);
        incoming.getJSONArray("days").getJSONObject(0).put("metres",3100);
        incoming.getJSONObject("motionDays").getJSONObject("2026-01-10").put("peak",70);
        VehicleHistoryMerge merge = new VehicleHistoryMerge(current.toString(),incoming.toString());
        assertEquals(2,merge.conflicts.size());
        assertTrue(merge.unchanged(merge.resolve(new boolean[]{false,false})));
        JSONObject resolved = new JSONObject(merge.resolve(new boolean[]{true,true}));
        assertEquals(31,resolved.getJSONArray("fuel").getJSONObject(0).getInt("litres"));
        assertEquals(3100,resolved.getJSONArray("days").getJSONObject(0).getInt("metres"));
        assertEquals(70,resolved.getJSONObject("motionDays").getJSONObject("2026-01-10").getInt("peak"));
    }

    @Test public void retentionKeepsLatestAndNeverPrunesExportedDocuments() throws Exception {
        BackupRotation rotation = new BackupRotation(context);
        File latest = new File(context.getFilesDir(),"vehicle-backup-recovery.zip");
        File manual = new File(context.getFilesDir(),"manual.zip");
        Files.write(manual.toPath(),new byte[]{9});
        assertTrue(rotation.configure(3));
        for (int i=0; i<4; i++) {
            Files.write(latest.toPath(),new byte[]{(byte)i});
            rotation.archivePrevious(latest);
            rotation.prune();
        }
        assertEquals(2,rotation.older().length);
        assertTrue(Arrays.stream(rotation.older()).allMatch(f->f.length()==1));
        assertTrue(rotation.configure(1));
        rotation.prune();
        assertEquals(0,rotation.older().length);
        assertArrayEquals(new byte[]{3},Files.readAllBytes(latest.toPath()));
        assertArrayEquals(new byte[]{9},Files.readAllBytes(manual.toPath()));
    }

    private static JSONObject snapshot() throws Exception {
        JSONObject result = new JSONObject().put("motionDays",new JSONObject());
        for (String table : new String[]{"trips","fuel","maintenance","corrections","days"})
            result.put(table,new JSONArray());
        return result;
    }

    private static String export(VehicleRepository repository) {
        String[] result = new String[1];
        repository.exportData(data->result[0]=data);
        repository.awaitIdle();
        shadowOf(Looper.getMainLooper()).idle();
        assertNotNull(result[0]);
        return result[0];
    }
}
