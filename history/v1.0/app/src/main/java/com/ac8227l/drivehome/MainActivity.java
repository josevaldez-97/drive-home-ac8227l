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
    private SharedPreferences store;
    private static final String KEY = "launcher_config_v1";

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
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

    @Override protected void onDestroy() {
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
            targets.put("radio", "com.jancar.radio/.activity.RadioMainActivity");
            targets.put("music", "com.jancar.music/.activity.MainActivity");
            targets.put("bluetooth", "com.jancar.bluetooth/.ui.MainActivity");
            targets.put("navigation", "com.google.android.apps.maps/com.google.android.maps.MapsActivity");
            targets.put("settings", "com.android.settings/.Settings");
            targets.put("jancar", "com.android.launcher3/com.jancar.launcher.act.ActLauncher");
            targets.put("youtube", "");
            cfg.put("targets", targets);
        } catch (JSONException ignored) { }
        return cfg.toString();
    }

    private void checkNormalAppAccess(Intent intent) throws Exception {
        ActivityInfo info = getPackageManager().getActivityInfo(intent.getComponent(), 0);
        if (!info.enabled || !info.applicationInfo.enabled || !info.exported)
            throw new SecurityException("Actividad no disponible para apps externas");
        if (info.permission != null && getPackageManager().checkPermission(info.permission, getPackageName())
                != PackageManager.PERMISSION_GRANTED)
            throw new SecurityException("La actividad exige un permiso que Drive Home no posee");
    }

    private String mapped(String key) {
        try {
            JSONObject cfg = new JSONObject(store.getString(KEY, defaultConfig()));
            JSONObject targets = cfg.optJSONObject("targets");
            return targets == null ? "" : targets.optString(key, "").trim();
        } catch (JSONException e) { return ""; }
    }

    private void openTarget(String key) {
        try {
            if ("apps".equals(key)) return;
            String target = mapped(key);
            Intent intent = null;
            if (!target.isEmpty()) {
                // Dos formatos: paquete, o paquete/clase exportada previamente verificada.
                if (target.contains("/")) {
                    ComponentName component = ComponentName.unflattenFromString(target);
                    if (component == null) throw new IllegalArgumentException("Componente incorrecto");
                    intent = new Intent(Intent.ACTION_MAIN);
                    intent.setComponent(component);
                } else {
                    intent = getPackageManager().getLaunchIntentForPackage(target);
                    if (intent == null) throw new IllegalArgumentException("No tiene entrada de aplicación");
                }
            } else if ("settings".equals(key)) {
                intent = new Intent("android.settings.SETTINGS");
            } else if ("jancar".equals(key)) {
                // Funciona mientras Jancar sea HOME predeterminado. NO seleccionar este launcher como HOME.
                intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
            } else {
                result("Asigná una aplicación a «" + key + "» en Administrar", false);
                return;
            }
            if (intent.getComponent() == null) {
                ResolveInfo resolved = getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
                if (resolved == null) throw new IllegalArgumentException("No hay actividad disponible");
                intent.setComponent(new ComponentName(resolved.activityInfo.packageName, resolved.activityInfo.name));
            }
            checkNormalAppAccess(intent);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            result("No se pudo abrir " + key + ". Revisá su destino en Administrar.", false);
        }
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
                    Intent i = getPackageManager().getLaunchIntentForPackage(packageName);
                    if (i == null) throw new IllegalArgumentException("Sin actividad de inicio");
                    checkNormalAppAccess(i);
                    startActivity(i);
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
                    result.put(row);
                }
            } catch (Exception ignored) { }
            return result.toString();
        }
        @JavascriptInterface public void exitApp() {
            runOnUiThread(() -> { finish(); });
        }
    }
}
