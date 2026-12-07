package slat.warpstone.com.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Cascarón mínimo: muestra el HTML del proyecto guardado en assets/proyecto.html.
 * El APK exportado desde Bloques es esta misma app con ese asset sustituido.
 */
public class VisorActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);

        web = new WebView(this);
        WebSettings ajustes = web.getSettings();
        ajustes.setJavaScriptEnabled(true);
        ajustes.setDomStorageEnabled(true);
        ajustes.setAllowFileAccess(true);
        ajustes.setAllowContentAccess(true);
        ajustes.setAllowFileAccessFromFileURLs(true);
        ajustes.setAllowUniversalAccessFromFileURLs(true);
        ajustes.setMediaPlaybackRequiresUserGesture(false);
        ajustes.setSupportZoom(false);
        ajustes.setBuiltInZoomControls(false);
        ajustes.setLoadWithOverviewMode(false);
        ajustes.setUseWideViewPort(false);
        ajustes.setTextZoom(100);
        web.setBackgroundColor(0xFF101018);

        /* Proyecto 100% offline: se descarta cualquier petición http/https. */
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView vista, WebResourceRequest peticion) {
                return sinRed(peticion == null || peticion.getUrl() == null
                        ? null : peticion.getUrl().toString());
            }

            @SuppressWarnings("deprecation")
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView vista, String url) {
                return sinRed(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView vista, WebResourceRequest peticion) {
                return true;
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView vista, String url) {
                return true;
            }
        });

        setContentView(web);
        web.loadUrl("file:///android_asset/proyecto.html");
    }

    private static WebResourceResponse sinRed(String url) {
        if (url == null) return null;
        String minusculas = url.toLowerCase();
        if (!minusculas.startsWith("http://") && !minusculas.startsWith("https://")) return null;
        InputStream vacio = new ByteArrayInputStream(new byte[0]);
        return new WebResourceResponse("text/plain", "utf-8", vacio);
    }

    @Override
    public boolean onKeyDown(int codigo, KeyEvent evento) {
        if (codigo == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(codigo, evento);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
