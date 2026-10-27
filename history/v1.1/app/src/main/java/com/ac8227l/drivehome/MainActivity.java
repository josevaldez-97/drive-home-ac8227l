package com.ac8227l.drivehome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.ActivityInfo;
import android.webkit.WebResourceResponse;
import java.io.ByteArrayInputStream;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/** APK de usuario independiente. No usa comandos root/ADB ni toca procesos OEM. */
public class MainActivity extends Activity {
    private WebView web;
    private OemIntegration oem;
    private GpsSpeed gps;
    private SharedPreferences store;
    private static final String KEY = "launcher_config_v1";

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Let Android measure the real content area. Do not draw under OEM system bars.
        oem = new OemIntegration(this);
        gps = new GpsSpeed(this, json -> {
            if (web != null) web.evaluateJavascript("window.DriveHome && window.DriveHome.gpsUpdate(" + json + ")", null);
        });
        store = getSharedPreferences("drivehome", MODE_PRIVATE);
        web = new WebView(this);
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false); // android_asset permanece accesible, no el sistema de archivos.
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setBlockNetworkLoads(true);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            // Lista cerrada de recursos empaquetados. El bridge nunca se expone a páginas remotas.
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, android.webkit.WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.equals("file:///android_asset/index.html") ||
                    url.equals("file:///android_asset/app.js") ||
                    url.equals("file:///android_asset/styles.css")) return null;
                return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
            }
            // Ningún enlace WebView navega a Internet ni a contenido no empaquetado.
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView view,
                             android.webkit.WebResourceRequest request) { return true; }
        });
        web.addJavascriptInterface(new Bridge(), "DriveHomeNative");
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override protected void onResume() { super.onResume(); if (gps != null) gps.resume(); }
    @Override protected void onPause() { if (gps != null) gps.pause(); super.onPause(); }
    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == 41) gps.permissionResult(results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED);
    }

    @Override protected void onDestroy() {
        if (gps != null) gps.pause();
        if (web != null) {
            web.removeJavascriptInterface("DriveHomeNative");
            web.stopLoading();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        // Volver desde la aplicación no cambia la asignación HOME.
        if (web != null) web.evaluateJavascript("window.DriveHome && window.DriveHome.goBack()", null);
        else super.onBackPressed();
    }

    private void result(final String message, final boolean ok) {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
            if (web != null) {
                web.evaluateJavascript("window.DriveHome && window.DriveHome.nativeResult(" +
                    JSONObject.quote(message) + "," + ok + ")", null);
            }
        });
    }

    private String defaultConfig() {
        JSONObject cfg = new JSONObject();
        JSONObject targets = new JSONObject();
        try {
            cfg.put("theme", "carplay");
            for (String key : new String[]{"radio","music","bluetooth","navigation","youtube","settings","jancar"})
                targets.put(key, OemIntegration.defaultTarget(key));
            cfg.put("targets", targets);
        } catch (JSONException ignored) { }
        return cfg.toString();
    }

    private String mapped(String key) {
        try {
            JSONObject cfg = new JSONObject(store.getString(KEY, defaultConfig()));
            JSONObject targets = cfg.optJSONObject("targets");
            return targets == null ? "" : targets.optString(key, "").trim();
        } catch (JSONException e) { return ""; }
    }

    private void openTarget(String key) {
        try { oem.open(key, mapped(key)); }
        catch (Exception e) { result("No se pudo abrir " + key + ": app ausente o acceso no permitido", false); }
    }

    private String appIcon(android.graphics.drawable.Drawable drawable) {
        android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(72,72,android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
        drawable.setBounds(0,0,72,72); drawable.draw(canvas);
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,bytes); bitmap.recycle();
        return "data:image/png;base64," + android.util.Base64.encodeToString(bytes.toByteArray(),android.util.Base64.NO_WRAP);
    }

    public final class Bridge {
        @JavascriptInterface public String getConfig() { return store.getString(KEY, defaultConfig()); }
        @JavascriptInterface public void saveConfig(String raw) {
            try {
                JSONObject incoming = new JSONObject(raw);
                JSONObject out = new JSONObject();
                String theme = incoming.optString("theme", "carplay");
                out.put("theme", "dashboard".equals(theme) ? "dashboard" : "carplay");
                JSONObject targets = incoming.optJSONObject("targets");
                JSONObject safeTargets = new JSONObject();
                String[] keys = {"radio", "music", "bluetooth", "navigation", "youtube", "settings", "jancar"};
                for (String key : keys) {
                    String value = targets == null ? "" : targets.optString(key, "").trim();
                    if (value.length() > 220) value = "";
                    safeTargets.put(key, value);
                }
                out.put("targets", safeTargets);
                store.edit().putString(KEY, out.toString()).apply();
                result("Configuración guardada", true);
            } catch (Exception ex) { result("La configuración no es válida", false); }
        }
        @JavascriptInterface public void launch(String key) {
            final String[] allowed = {"radio", "music", "bluetooth", "navigation", "youtube", "settings", "jancar"};
            boolean valid = false;
            for (String s : allowed) if (s.equals(key)) valid = true;
            if (!valid) return;
            runOnUiThread(() -> openTarget(key));
        }
        @JavascriptInterface public void launchPackage(String packageName) {
            runOnUiThread(() -> {
                try {
                    oem.openPackage(packageName);
                } catch (Exception e) { result("No fue posible abrir esta aplicación", false); }
            });
        }
        @JavascriptInterface public String listApps() {
            JSONArray result = new JSONArray();
            try {
                PackageManager pm = getPackageManager();
                List<ApplicationInfo> installed = pm.getInstalledApplications(0);
                List<ApplicationInfo> launchable = new ArrayList<>();
                for (ApplicationInfo a : installed) {
                    if (getPackageName().equals(a.packageName)) continue;
                    if (pm.getLaunchIntentForPackage(a.packageName) != null) launchable.add(a);
                }
                Collections.sort(launchable, Comparator.comparing(a -> pm.getApplicationLabel(a).toString().toLowerCase(Locale.getDefault())));
                for (ApplicationInfo a : launchable) {
                    JSONObject row = new JSONObject();
                    row.put("label", pm.getApplicationLabel(a).toString());
                    row.put("package", a.packageName);
                    row.put("icon", appIcon(pm.getApplicationIcon(a)));
                    result.put(row);
                }
            } catch (Exception ignored) { }
            return result.toString();
        }
        @JavascriptInterface public void gpsEnabled(boolean enabled) {
            runOnUiThread(() -> gps.request(enabled));
        }
        @JavascriptInterface public void exitApp() {
            runOnUiThread(() -> { finish(); });
        }
    }
}
