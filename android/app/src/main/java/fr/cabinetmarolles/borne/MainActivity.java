package fr.cabinetmarolles.borne;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Borne d'accueil du cabinet dentaire de Marolles.
 * - Plein écran, écran toujours allumé, épinglage automatique.
 * - Peut servir d'écran d'accueil (launcher) : la tablette démarre directement sur la borne.
 * - Sortie réservée à l'équipe : 5 appuis rapides sur le logo, puis le code du cabinet.
 */
public class MainActivity extends Activity {

    private static final String SITE = "https://docteurserror-create.github.io/borne-marolles/";
    private static final String BORNE_URL = SITE + "index.html";
    // Empreinte SHA-256 de ("borne-marolles" + code de sortie). Le code lui-même n'est pas stocké.
    private static final String CODE_SHA256 = "f45fadbeee6d346de0effd06b0ead775be34c1560742e207c914e9cb4e24b460";

    private WebView web;
    private boolean sortieAutorisee = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        web.addJavascriptInterface(new Pont(), "BorneApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Reste sur le site de la borne : aucun lien externe ne s'ouvre.
                return !request.getUrl().toString().startsWith(SITE);
            }
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.postDelayed(() -> view.loadUrl(BORNE_URL), 10000);
                }
            }
        });
        setContentView(web);
        web.loadUrl(BORNE_URL);
        immersive();
    }

    @Override
    protected void onResume() {
        super.onResume();
        sortieAutorisee = false;
        immersive();
        try { startLockTask(); } catch (Exception ignored) { }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    @SuppressWarnings("deprecation")
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        // Bouton retour désactivé sur la borne.
    }

    private static boolean codeValide(String code) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(("borne-marolles" + code).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString().equals(CODE_SHA256);
        } catch (Exception e) {
            return false;
        }
    }

    /** Appelé par la page de la borne (menu caché de l'équipe). */
    private class Pont {
        @JavascriptInterface
        public boolean quitter(String code) {
            if (code == null || !codeValide(code.trim())) return false;
            runOnUiThread(() -> {
                sortieAutorisee = true;
                try { stopLockTask(); } catch (Exception ignored) { }
                try {
                    Intent i = new Intent(Settings.ACTION_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception ignored) { }
            });
            return true;
        }
    }
}
