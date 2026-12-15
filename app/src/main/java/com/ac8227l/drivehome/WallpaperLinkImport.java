package com.ac8227l.drivehome;

import android.app.Activity;
import android.app.AlertDialog;
import android.net.Uri;
import android.widget.EditText;
import java.util.function.Consumer;

/** Downloads are delegated to the user's browser. Only the document picker imports bytes. */
final class WallpaperLinkImport {
    private WallpaperLinkImport() {}

    static Uri parse(String value) {
        try {
            java.net.URI link = new java.net.URI(value.trim());
            if (!"https".equalsIgnoreCase(link.getScheme()) || link.getHost() == null
                    || link.getUserInfo() != null || link.getRawAuthority() == null) return null;
            return Uri.parse(link.toASCIIString());
        } catch (java.net.URISyntaxException invalid) {
            return null;
        }
    }

    static void show(Activity owner,Runnable importDocument,Consumer<AlertDialog> track) {
        EditText url = new EditText(owner);
        url.setHint("https://…");
        url.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        url.setSingleLine(true);
        AlertDialog dialog = NativeUi.dialog(owner).setTitle("Importar desde enlace")
                .setMessage("Descarga la imagen en el navegador. Luego vuelve a Fondos y elige el archivo en Descargas.")
                .setView(url).setPositiveButton("Abrir enlace",null)
                .setNeutralButton("Elegir descarga",(d,i)->importDocument.run())
                .setNegativeButton("Cancelar",null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Uri link = parse(url.getText().toString());
            if (link == null) { url.setError("Introduce un enlace HTTPS público"); return; }
            if (WallpaperDocumentPicker.openLink(owner,link)) dialog.dismiss();
        });
        track.accept(dialog);
    }
}
