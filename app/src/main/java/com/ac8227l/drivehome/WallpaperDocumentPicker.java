package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.widget.Toast;
import java.util.function.Consumer;

/** Routes the system document picker back to the visual editor on API 27. */
public final class WallpaperDocumentPicker extends Fragment {
    private static final String TAG = "code38-wallpaper-document";
    private static final int OPEN_IMAGE = 1, OPEN_BROWSER = 2;
    private Consumer<String> selected;

    static boolean isPicking(Activity owner) {
        return owner.getFragmentManager().findFragmentByTag(TAG) != null;
    }

    static void open(Activity owner, Consumer<String> selected) {
        launch(owner, new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), OPEN_IMAGE, selected);
    }

    static boolean openLink(Activity owner, android.net.Uri url) {
        return launch(owner,new Intent(Intent.ACTION_VIEW,url)
                .addCategory(Intent.CATEGORY_BROWSABLE),OPEN_BROWSER,null);
    }

    private static boolean launch(Activity owner,Intent intent,int request,Consumer<String> selected) {
        if (owner.getFragmentManager().isStateSaved() || isPicking(owner)) return false;
        WallpaperDocumentPicker picker = new WallpaperDocumentPicker();
        picker.selected = selected;
        owner.getFragmentManager().beginTransaction().add(picker,TAG).commitNow();
        try {
            picker.startActivityForResult(intent,request);
            return true;
        } catch (ActivityNotFoundException unavailable) {
            Toast.makeText(owner,request==OPEN_BROWSER?"Navegador no disponible":
                    "No hay selector de archivos disponible",Toast.LENGTH_LONG).show();
            picker.finish();
            return false;
        }
    }

    @Override public void onActivityResult(int request,int result,Intent data) {
        if (request == OPEN_BROWSER) { finish(); return; }
        if (request != OPEN_IMAGE) return;
        Activity owner = getActivity();
        if (owner == null || result != Activity.RESULT_OK || data == null || data.getData() == null) {
            finish();
            return;
        }
        WallpaperStore store = new WallpaperStore(owner);
        store.importUri(data.getData(), id -> {
            store.close();
            Activity host = getActivity();
            if (host != null && !host.isFinishing()) {
                if (id == null) Toast.makeText(host,"No se pudo importar la imagen",Toast.LENGTH_LONG).show();
                else if (selected != null) selected.accept(id);
            }
            finish();
        });
    }

    private void finish() {
        selected = null;
        if (isAdded()) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
    }
}
