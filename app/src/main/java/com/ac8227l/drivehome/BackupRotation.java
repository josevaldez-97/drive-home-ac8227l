package com.ac8227l.drivehome;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Comparator;

/** Keeps automatic pre-restore copies separately from documents the user exported. */
final class BackupRotation {
    private final SharedPreferences settings;
    private final File directory;

    BackupRotation(Context context) {
        settings = context.getSharedPreferences("backup_rotation_v1",0);
        directory = new File(context.getFilesDir(),"backup-history");
    }

    int count() { return Math.max(1,Math.min(5,settings.getInt("copies",3))); }

    boolean configure(int count) {
        return count>=1 && count<=5 && settings.edit().putInt("copies",count).commit();
    }

    File[] older() {
        File[] files = directory.listFiles((dir,name)->name.matches("prior-[0-9]{13}-[a-f0-9-]{36}\\.zip"));
        if (files == null) return new File[0];
        Arrays.sort(files,Comparator.comparing(File::getName).reversed());
        return files;
    }

    void archivePrevious(File latest) throws IOException {
        if (count() == 1 || !latest.isFile()) return;
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("No hay espacio para rotar");
        String id = String.format(java.util.Locale.ROOT,"prior-%013d-%s.zip",
                System.currentTimeMillis(),java.util.UUID.randomUUID());
        File temp = File.createTempFile("rotation-",".tmp",directory);
        try {
            Files.copy(latest.toPath(),temp.toPath(),StandardCopyOption.REPLACE_EXISTING);
            try (java.io.RandomAccessFile file = new java.io.RandomAccessFile(temp,"rw")) {
                file.getFD().sync();
            }
            Files.move(temp.toPath(),new File(directory,id).toPath(),StandardCopyOption.ATOMIC_MOVE);
        } finally {
            temp.delete();
        }
    }

    void prune() {
        File[] files = older();
        for (int i=count()-1; i<files.length; i++) files[i].delete();
    }
}
