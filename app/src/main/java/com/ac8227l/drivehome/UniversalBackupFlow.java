package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AtomicFile;

import com.ac8227l.drivehome.driving.VehicleRepository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;

final class UniversalBackupFlow {
    private static final int EXPORT = 3705, IMPORT = 3706;
    private static final String MIME = "application/zip";
    private static final int COPY_LIMIT = 25 * 1024 * 1024;
    private final Activity activity;
    private final VehicleRepository vehicle;
    private final ExecutorService executor;
    private final Consumer<String> report;
    private final Runnable refreshAppearance;
    private final AtomicFile recovery;
    private final File pending;
    private final Handler main = new Handler(Looper.getMainLooper());
    private int exportSections = UniversalBackupArchive.ALL;
    private AlertDialog dialog;
    private boolean busy, closed;

    UniversalBackupFlow(Activity activity,VehicleRepository vehicle,ExecutorService executor,
                        Consumer<String> report,Runnable refreshAppearance) {
        this.activity = activity;
        this.vehicle = vehicle;
        this.executor = executor;
        this.report = report;
        this.refreshAppearance = refreshAppearance;
        recovery = new AtomicFile(new File(activity.getFilesDir(),"vehicle-backup-recovery.zip"));
        pending = new File(activity.getFilesDir(),"vehicle-backup-pending");
    }

    void pause() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    void close() {
        closed = true;
        pause();
    }

    private boolean available() {
        if (busy) report.accept("Hay una operación de respaldo en curso");
        return !busy && !closed;
    }

    void selectExport() {
        if (!available()) return;
        boolean[] chosen = {true,true,true};
        show(new AlertDialog.Builder(activity).setTitle("Contenido del respaldo")
                .setMultiChoiceItems(new String[]{"Vehículo, viajes, combustible y mantenimiento",
                        "Carátulas, composiciones y fotos","Ajustes, aplicaciones y fondos"},chosen,
                        (d, index, checked)->chosen[index] = checked)
                .setNegativeButton("Cancelar",null)
                .setPositiveButton("Elegir destino",(d, n)->{
                    exportSections = (chosen[0] ? 1 : 0) | (chosen[1] ? 2 : 0) | (chosen[2] ? 4 : 0);
                    if (exportSections == 0) report.accept("Selecciona al menos una sección");
                    else document(true);
                }));
    }

    void document(boolean export) {
        if (!available()) return;
        if (!export && pending.exists()) {
            report.accept("Recupera primero la copia de seguridad pendiente");
            return;
        }
        Intent intent = new Intent(export ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType(MIME);
        if (export) intent.putExtra(Intent.EXTRA_TITLE,"DriveHome-respaldo.zip");
        try {
            activity.startActivityForResult(intent,export ? EXPORT : IMPORT);
        } catch (RuntimeException error) {
            report.accept("Selector de documentos no disponible");
        }
    }

    boolean activityResult(int request,int result,Intent data) {
        if (request != EXPORT && request != IMPORT) return false;
        if (!available() || result != Activity.RESULT_OK || data == null || data.getData() == null) return true;
        Uri uri = data.getData();
        if (request == EXPORT) {
            capture(exportSections,archive->run(()->publish(uri,archive)));
        } else {
            busy = true;
            run(()->{
                try (InputStream in = activity.getContentResolver().openInputStream(uri)) {
                    if (in == null) throw new IOException("Documento no disponible");
                    UniversalBackupArchive archive = UniversalBackupArchive.read(activity,in);
                    archive.checkImages(activity);
                    String summary = archive.summary();
                    main.post(()->preview(archive,summary,false));
                }
            });
        }
        return true;
    }

    boolean recoveryPending() { return pending.exists(); }

    boolean hasRecovery() { return recoveryPending() || recovery.getBaseFile().isFile(); }

    void recover() {
        if (!available()) return;
        busy = true;
        run(()->{
            try (InputStream in = recovery.openRead()) {
                UniversalBackupArchive archive = UniversalBackupArchive.read(activity,in);
                String summary = archive.summary();
                main.post(()->preview(archive,summary,true));
            }
        });
    }

    private void preview(UniversalBackupArchive archive,String summary,boolean recovering) {
        busy = false;
        if (closed || activity.isFinishing() || activity.isDestroyed()) return;
        String counts = "";
        if ((archive.sections & UniversalBackupArchive.VEHICLE) != 0) {
            VehicleRepository.Snapshot local = vehicle.snapshot();
            counts = local.ready ? "\n\nEn este equipo: " + local.trips + " viajes, " + local.fuel.size()
                    + " cargas y " + local.maintenance.size() + " servicios." : "\n\nDatos locales no disponibles.";
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(recovering ? "Recuperar copia anterior" : "Vista previa del respaldo")
                .setMessage(summary + counts + "\n\n" + (recovering
                        ? "Se recuperarán las secciones de la copia local."
                        : "Reemplazar aplica estas secciones tras guardar una copia local de recuperación. "
                        + "Combinar conserva tus datos y solo admite secciones equivalentes e imágenes sin conflicto."))
                .setNegativeButton("Cancelar",null)
                .setPositiveButton(recovering ? "Recuperar" : "Reemplazar",(d, n)->{
                    if (recovering && available()) {
                        busy = true;
                        run(()->apply(archive,null,true));
                    } else if (!recovering) {
                        capture(archive.sections,prior->run(()->prepareReplace(archive,prior)));
                    }
                });
        if (!recovering) builder.setNeutralButton("Combinar",(d,n)->
                capture(archive.sections,local->run(()->combine(archive,local))));
        show(builder);
    }

    private void combine(UniversalBackupArchive incoming,UniversalBackupArchive local) throws Exception {
        // IDs of SQLite rows are local. A differing vehicle snapshot requires explicit replacement.
        for (String path : new String[]{UniversalBackupArchive.VEHICLE_JSON,UniversalBackupArchive.VISUAL_JSON,
                UniversalBackupArchive.SETTINGS_JSON,UniversalBackupArchive.GALLERY_JSON}) {
            if (!java.util.Objects.equals(incoming.json(path),local.json(path))) {
                finish("Hay diferencias que requieren revisión. Tus datos se conservaron");
                return;
            }
        }
        List<File> added = new ArrayList<>();
        try {
            incoming.installImages(activity,added);
        } catch (Exception error) {
            for (File file : added) file.delete();
            throw error;
        }
        finish(added.isEmpty() ? "El contenido ya está presente; no se crearon duplicados"
                : "Imágenes incorporadas; se conservaron tus registros");
    }

    private void capture(int sections,Consumer<UniversalBackupArchive> captured) {
        if (!available()) return;
        busy = true;
        if ((sections & UniversalBackupArchive.VEHICLE) == 0) {
            run(()->captured.accept(UniversalBackupArchive.capture(activity,sections,null)));
            return;
        }
        if (!vehicle.snapshot().ready) {
            busy = false;
            report.accept("Datos del vehículo no disponibles");
            return;
        }
        boolean[] waiting = {true};
        Runnable timeout = ()->{
            if (waiting[0]) {
                waiting[0] = false;
                busy = false;
                if (!closed) report.accept("No se pudo preparar la copia del vehículo");
            }
        };
        main.postDelayed(timeout,15000);
        vehicle.exportData(text->{
            if (!waiting[0] || closed) return;
            waiting[0] = false;
            main.removeCallbacks(timeout);
            run(()->captured.accept(UniversalBackupArchive.capture(activity,sections,text)));
        });
    }

    private void publish(Uri uri,UniversalBackupArchive archive) throws Exception {
        File staged = File.createTempFile("backup-write-",".zip",activity.getCacheDir());
        try {
            archive.write(new FileOutputStream(staged));
            try (InputStream in = new FileInputStream(staged)) { UniversalBackupArchive.read(activity,in); }
            try (InputStream in = new FileInputStream(staged);
                 OutputStream out = activity.getContentResolver().openOutputStream(uri,"wt")) {
                if (out == null) throw new IOException("Destino no disponible");
                UniversalBackupArchive.copy(in,out,COPY_LIMIT);
            }
            finish("Respaldo ZIP exportado");
        } finally {
            staged.delete();
        }
    }

    private void prepareReplace(UniversalBackupArchive archive,UniversalBackupArchive prior) throws Exception {
        if ((archive.sections & UniversalBackupArchive.VEHICLE) != 0 && vehicle.snapshot().trip.recording) {
            finish("Finaliza el viaje antes de restaurar");
            return;
        }
        if (pending.exists()) throw new IOException("Hay una recuperación pendiente");
        archive.checkImages(activity);
        FileOutputStream out = recovery.startWrite();
        try {
            archiveToAtomic(prior,out);
            recovery.finishWrite(out);
        } catch (Exception error) {
            recovery.failWrite(out);
            throw error;
        }
        if (!pending.createNewFile()) throw new IOException("Hay una recuperación pendiente");
        apply(archive,prior,false);
    }

    private void archiveToAtomic(UniversalBackupArchive archive,FileOutputStream out) throws Exception {
        archive.write(new FilterOutputStream(out) {
            @Override public void close() throws IOException { flush(); }
            @Override public void write(byte[] b,int offset,int length) throws IOException { out.write(b,offset,length); }
        });
        out.getFD().sync();
    }

    private void apply(UniversalBackupArchive archive,UniversalBackupArchive prior,boolean recovering) {
        if ((archive.sections & UniversalBackupArchive.VEHICLE) != 0
                && (!vehicle.snapshot().ready || vehicle.snapshot().trip.recording)) {
            finish("El vehículo debe estar disponible y sin un viaje activo");
            return;
        }
        List<File> added = new ArrayList<>();
        try {
            archive.installImages(activity,added);
            restoreVisual(archive);
            String data = archive.json(UniversalBackupArchive.VEHICLE_JSON);
            if (data == null) completeRestore(archive,recovering);
            else vehicle.importData(data,error->run(()->{
                if (error == null) completeRestore(archive,recovering);
                else failedRestore(prior,added);
            }));
        } catch (Exception error) {
            failedRestore(prior,added);
        }
    }

    private void restoreVisual(UniversalBackupArchive archive) throws Exception {
        String layouts = archive.json(UniversalBackupArchive.VISUAL_JSON);
        String settings = archive.json(UniversalBackupArchive.SETTINGS_JSON);
        if (layouts != null && !VisualLabBackup.restore(activity,layouts)) throw new IOException("Composiciones inválidas");
        if (settings != null) PersonalizationBackup.restore(activity,settings);
        archive.restoreGallery(activity);
    }

    private void failedRestore(UniversalBackupArchive prior,List<File> added) {
        if (prior != null) {
            try {
                restoreVisual(prior);
                for (File file : added) file.delete();
                clearPending();
                finish("Restauración rechazada. Se recuperó la configuración anterior");
                return;
            } catch (Exception ignored) {
                // Keep the recovery archive and marker for an explicit retry.
            }
        }
        finish("Restauración incompleta. Usa la copia local de recuperación");
    }

    private void completeRestore(UniversalBackupArchive archive,boolean recovering) {
        try {
            clearPending();
        } catch (IOException error) {
            finish("Datos aplicados. El aviso de recuperación sigue pendiente");
            return;
        }
        main.post(()->{
            if (!closed && (archive.sections & (UniversalBackupArchive.VISUAL | UniversalBackupArchive.SETTINGS)) != 0)
                refreshAppearance.run();
        });
        finish(recovering ? "Copia anterior recuperada" : "Respaldo restaurado");
    }

    private void clearPending() throws IOException {
        if (pending.exists() && !pending.delete()) throw new IOException("Marcador no eliminado");
    }

    private void show(AlertDialog.Builder builder) {
        pause();
        dialog = builder.show();
    }

    private void finish(String message) {
        main.post(()->{
            busy = false;
            if (!closed) report.accept(message);
        });
    }

    private interface Work { void run() throws Exception; }

    private void run(Work work) {
        try {
            executor.execute(()->{
                try { work.run(); }
                catch (Exception error) { finish("No se pudo completar la operación. Verifica el archivo y el espacio disponible"); }
            });
        } catch (RejectedExecutionException ignored) {
            finish("Operación interrumpida");
        }
    }
}
