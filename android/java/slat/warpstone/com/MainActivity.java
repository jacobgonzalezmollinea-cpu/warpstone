package slat.warpstone.com;

import android.app.Activity;
import android.content.ContentValues;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.BatteryManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;

public class MainActivity extends Activity {

    private static final int PEDIR_ARCHIVO = 1001;

    private WebView web;
    private ValueCallback<Uri[]> pendiente;
    private CoopBluetooth coop;
    private CameraManager camara;
    private String camaraId;
    private boolean linternaEncendida = false;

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

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView vista, ValueCallback<Uri[]> callback,
                                             FileChooserParams parametros) {
                if (pendiente != null) {
                    pendiente.onReceiveValue(null);
                }
                pendiente = callback;

                String tipo = "*/*";
                String[] tipos = parametros.getAcceptTypes();
                if (tipos != null && tipos.length > 0 && tipos[0] != null) {
                    String pedido = tipos[0].trim().toLowerCase();
                    if (pedido.startsWith("image/")) {
                        tipo = "image/*";
                    }
                }

                Intent intento = new Intent(Intent.ACTION_GET_CONTENT);
                intento.addCategory(Intent.CATEGORY_OPENABLE);
                intento.setType(tipo);
                intento.putExtra(Intent.EXTRA_LOCAL_ONLY, false);
                try {
                    startActivityForResult(Intent.createChooser(intento, "Elegir archivo"), PEDIR_ARCHIVO);
                } catch (Exception e) {
                    pendiente = null;
                    Toast.makeText(MainActivity.this, "No hay una app para elegir archivos",
                            Toast.LENGTH_LONG).show();
                    return false;
                }
                return true;
            }
        });

        /* La app es 100% offline: cualquier petición http/https se descarta. */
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

        coop = new CoopBluetooth(this, web);
        camara = (CameraManager) getSystemService(CAMERA_SERVICE);
        try {
            if (camara != null) {
                String[] ids = camara.getCameraIdList();
                for (String id : ids) {
                    Boolean flash = camara.getCameraCharacteristics(id)
                            .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    if (flash != null && flash) { camaraId = id; break; }
                }
            }
        } catch (Exception e) { camaraId = null; }
        web.addJavascriptInterface(new Puente(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** Devuelve una respuesta vacía para http/https; null deja pasar los archivos locales. */
    private static WebResourceResponse sinRed(String url) {
        if (url == null) return null;
        String minusculas = url.toLowerCase();
        if (!minusculas.startsWith("http://") && !minusculas.startsWith("https://")) return null;
        InputStream vacio = new ByteArrayInputStream(new byte[0]);
        return new WebResourceResponse("text/plain", "utf-8", vacio);
    }

    @Override
    public void onRequestPermissionsResult(int peticion, String[] permisos, int[] resultados) {
        super.onRequestPermissionsResult(peticion, permisos, resultados);
        if (peticion == CoopBluetooth.CODIGO_PERMISOS && coop != null) {
            coop.alResultadoPermisos();
        }
    }

    @Override
    protected void onActivityResult(int peticion, int resultado, Intent datos) {
        if (peticion == CoopBluetooth.CODIGO_VISIBLE) {
            if (coop != null) coop.alResultadoVisibilidad(resultado);
            return;
        }
        if (peticion != PEDIR_ARCHIVO) {
            super.onActivityResult(peticion, resultado, datos);
            return;
        }
        if (pendiente == null) return;
        Uri[] uris = null;
        if (resultado == Activity.RESULT_OK && datos != null) {
            if (datos.getData() != null) {
                uris = new Uri[]{ datos.getData() };
            } else if (datos.getClipData() != null) {
                int n = datos.getClipData().getItemCount();
                uris = new Uri[n];
                for (int i = 0; i < n; i++) {
                    uris[i] = datos.getClipData().getItemAt(i).getUri();
                }
            }
        }
        pendiente.onReceiveValue(uris);
        pendiente = null;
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
        if (coop != null) {
            coop.cerrar();
            coop = null;
        }
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    /** Puente JS -> Android para guardar archivos en Descargas. */
    private class Puente {

        @JavascriptInterface
        public String guardar(String nombre, String contenido, String mime) {
            byte[] bytes = contenido == null
                    ? new byte[0]
                    : contenido.getBytes(Charset.forName("UTF-8"));
            return escribir(nombre, bytes, mime);
        }

        @JavascriptInterface
        public String guardarBinario(String nombre, String base64, String mime) {
            try {
                byte[] bytes = base64 == null
                        ? new byte[0]
                        : android.util.Base64.decode(base64, android.util.Base64.DEFAULT);
                return escribir(nombre, bytes, mime);
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        }

        private String escribir(String nombre, byte[] bytes, String mime) {
            try {
                if (nombre == null || nombre.length() == 0) {
                    nombre = "proyecto.txt";
                }
                nombre = nombre.replace('/', '_').replace('\\', '_');
                if (mime == null || mime.length() == 0) mime = "text/plain";

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues valores = new ContentValues();
                    valores.put(MediaStore.Downloads.DISPLAY_NAME, nombre);
                    valores.put(MediaStore.Downloads.MIME_TYPE, mime);
                    valores.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri destino = getContentResolver()
                            .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores);
                    if (destino == null) {
                        return "ERROR: no se pudo crear el archivo en Descargas";
                    }
                    OutputStream salida = getContentResolver().openOutputStream(destino);
                    if (salida == null) {
                        return "ERROR: no se pudo abrir el archivo";
                    }
                    salida.write(bytes);
                    salida.flush();
                    salida.close();
                    return "Descargas/" + nombre;
                }

                File carpeta = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                if (!carpeta.exists() && !carpeta.mkdirs()) {
                    return "ERROR: no se pudo preparar la carpeta Descargas";
                }
                File archivo = new File(carpeta, nombre);
                FileOutputStream salida = new FileOutputStream(archivo);
                salida.write(bytes);
                salida.flush();
                salida.close();
                return archivo.getAbsolutePath();
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        }

        /* ----- cooperativo por Bluetooth ----- */

        @JavascriptInterface
        public String coopEstado() {
            return coop == null ? "{}" : coop.estadoJson();
        }

        @JavascriptInterface
        public String coopPermisos() {
            return coop == null ? "ERROR" : coop.pedirPermisos();
        }

        @JavascriptInterface
        public void coopEmparejados() {
            if (coop != null) coop.emparejados();
        }

        @JavascriptInterface
        public void coopBuscar() {
            if (coop != null) coop.buscar();
        }

        @JavascriptInterface
        public void coopAnfitrion() {
            if (coop != null) coop.crearSala();
        }

        @JavascriptInterface
        public String coopUnirse(String mac) {
            return coop == null ? "ERROR" : coop.unirse(mac);
        }

        @JavascriptInterface
        public String coopEnviar(String texto) {
            return coop == null ? "ERROR" : coop.enviar(texto);
        }

        @JavascriptInterface
        public void coopDesconectar() {
            if (coop != null) coop.desconectar();
        }

        @JavascriptInterface
        public void coopVisible() {
            if (coop != null) coop.visible();
        }

        @JavascriptInterface
        public int bateriaNivel() {
            try {
                BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
                if (bm == null) return 100;
                return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            } catch (Exception e) {
                return 100;
            }
        }

        @JavascriptInterface
        public void linternaEncender() {
            if (camara == null || camaraId == null) return;
            try {
                camara.setTorchMode(camaraId, true);
                linternaEncendida = true;
            } catch (CameraAccessException e) { /* sin permiso */ }
        }

        @JavascriptInterface
        public void linternaApagar() {
            if (camara == null || camaraId == null) return;
            try {
                camara.setTorchMode(camaraId, false);
                linternaEncendida = false;
            } catch (CameraAccessException e) { /* sin permiso */ }
        }

        @JavascriptInterface
        public void avisar(String mensaje) {
            final String texto = mensaje == null ? "" : mensaje;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MainActivity.this, texto, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}