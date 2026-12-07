package slat.warpstone.com;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Cooperativo por Bluetooth (RFCOMM): una sala de dos jugadores.
 * El teléfono que crea la sala espera una conexión; el otro se une.
 * Los mensajes son líneas de texto UTF-8 que viajan solo entre los dos teléfonos.
 */
public class CoopBluetooth {

    public static final int CODIGO_PERMISOS = 2002;
    public static final int CODIGO_VISIBLE = 2003;

    private static final UUID UUID_SERVICIO =
            UUID.fromString("6b1f9d3c-2a44-4b8e-9f0a-8c7d5e2b1a90");
    private static final long DURACION_BUSQUEDA = 15000;

    private final Activity actividad;
    private final WebView web;
    private final Handler principal = new Handler(Looper.getMainLooper());

    private BluetoothAdapter adaptador;
    private BluetoothServerSocket servidor;
    private BluetoothSocket enchufe;
    private OutputStream salida;
    private Thread hiloAceptar;
    private Thread hiloLeer;
    private boolean anfitrion;
    private boolean conectado;
    private boolean buscando;
    private String otro = "";
    private String aviso = "";

    private BroadcastReceiver receptor;
    private final Set<String> vistos = new LinkedHashSet<>();
    private Runnable finBusqueda;
    /* Cada conexión válida sube la generación; los hilos viejos no tocan el estado. */
    private int generacion;

    public CoopBluetooth(Activity actividad, WebView web) {
        this.actividad = actividad;
        this.web = web;
    }

    /* ---------- estado ---------- */

    public String estadoJson() {
        return estadoObjeto().toString();
    }

    private JSONObject estadoObjeto() {
        JSONObject o = new JSONObject();
        try {
            BluetoothAdapter a = adaptador();
            o.put("tipo", "estado");
            o.put("disponible", a != null);
            o.put("encendido", a != null && a.isEnabled());
            o.put("conectado", conectado);
            o.put("anfitrion", anfitrion);
            o.put("otro", otro);
            o.put("nombre", nombrePropio());
            o.put("permiso", tieneConexion() ? "OK" : "PEDIR");
            o.put("buscando", buscando);
            o.put("mensaje", aviso);
        } catch (Exception e) {
            /* si JSON falla, el estado se queda vacío */
        }
        return o;
    }

    private void emitirEstado() {
        emitir(estadoObjeto());
    }

    private void emitir(final JSONObject datos) {
        final String js = "window.WarpCoop&&WarpCoop.nativo("
                + JSONObject.quote(datos.toString()) + ")";
        principal.post(new Runnable() {
            @Override
            public void run() {
                if (web != null) web.evaluateJavascript(js, null);
            }
        });
    }

    private BluetoothAdapter adaptador() {
        if (adaptador == null) {
            BluetoothManager gestor =
                    (BluetoothManager) actividad.getSystemService(Context.BLUETOOTH_SERVICE);
            if (gestor != null) adaptador = gestor.getAdapter();
            if (adaptador == null) adaptador = BluetoothAdapter.getDefaultAdapter();
        }
        return adaptador;
    }

    private boolean tieneConexion() {
        if (adaptador() == null) return false;
        if (Build.VERSION.SDK_INT >= 31) {
            return actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private boolean tieneBusqueda() {
        if (!tieneConexion()) return false;
        if (Build.VERSION.SDK_INT >= 31) {
            return actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                    == PackageManager.PERMISSION_GRANTED;
        }
        if (Build.VERSION.SDK_INT < 23) return true;
        return actividad.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private String nombrePropio() {
        if (!tieneConexion()) return "Mi teléfono";
        try {
            String n = adaptador() != null ? adaptador().getName() : null;
            if (n != null && n.trim().length() > 0) return n;
        } catch (Exception e) {
            /* sin permiso o sin nombre */
        }
        return "Mi teléfono";
    }

    /* ---------- permisos ---------- */

    public String pedirPermisos() {
        List<String> faltan = new ArrayList<String>();
        if (Build.VERSION.SDK_INT >= 31) {
            if (actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                faltan.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
            if (actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {
                faltan.add(Manifest.permission.BLUETOOTH_SCAN);
            }
            if (actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE)
                    != PackageManager.PERMISSION_GRANTED) {
                faltan.add(Manifest.permission.BLUETOOTH_ADVERTISE);
            }
        } else if (Build.VERSION.SDK_INT >= 23
                && actividad.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            faltan.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (faltan.isEmpty()) {
            emitirEstado();
            return "OK";
        }
        try {
            actividad.requestPermissions(faltan.toArray(new String[faltan.size()]),
                    CODIGO_PERMISOS);
        } catch (Exception e) {
            aviso = "No se pudieron pedir los permisos de Bluetooth";
            emitirEstado();
            return "ERROR";
        }
        return "PEDIR";
    }

    public void alResultadoPermisos() {
        aviso = tieneConexion() ? "" : "Sin permiso de Bluetooth no se puede jugar acompañado";
        emitirEstado();
    }

    /* ---------- lista de teléfonos ---------- */

    public void emparejados() {
        if (!tieneConexion()) {
            pedirPermisos();
            return;
        }
        JSONObject o = new JSONObject();
        try {
            JSONArray lista = new JSONArray();
            BluetoothAdapter a = adaptador();
            if (a != null) {
                for (BluetoothDevice d : a.getBondedDevices()) {
                    lista.put(dispositivo(d));
                }
            }
            o.put("tipo", "dispositivos");
            o.put("lista", lista);
            o.put("buscando", buscando);
        } catch (Exception e) {
            /* sin lista */
        }
        emitir(o);
    }

    public void buscar() {
        if (adaptador() == null) {
            aviso = "Este teléfono no tiene Bluetooth";
            emitirEstado();
            return;
        }
        if (!adaptador().isEnabled()) {
            aviso = "Enciende el Bluetooth para buscar compañeros";
            emitirEstado();
            return;
        }
        if (!tieneBusqueda()) {
            aviso = "Concede los permisos de Bluetooth para buscar";
            emitirEstado();
            pedirPermisos();
            return;
        }
        cancelarBusqueda();
        vistos.clear();
        buscando = true;
        registrarReceptor();
        emparejados();
        boolean ok;
        try {
            ok = adaptador().startDiscovery();
        } catch (Exception e) {
            ok = false;
        }
        if (!ok) {
            buscando = false;
            aviso = "No se pudo iniciar la búsqueda";
            emitirEstado();
            quitarReceptor();
            return;
        }
        finBusqueda = new Runnable() {
            @Override
            public void run() {
                try {
                    if (adaptador() != null) adaptador().cancelDiscovery();
                } catch (Exception e) {
                    /* ya terminó */
                }
                buscando = false;
                emitirEstado();
                quitarReceptor();
            }
        };
        principal.postDelayed(finBusqueda, DURACION_BUSQUEDA);
    }

    private JSONObject dispositivo(BluetoothDevice d) {
        JSONObject o = new JSONObject();
        try {
            String nombre = null;
            try {
                nombre = d.getName();
            } catch (Exception e) {
                nombre = null;
            }
            if (nombre == null || nombre.trim().length() == 0) nombre = "Teléfono sin nombre";
            o.put("nombre", nombre);
            o.put("mac", d.getAddress());
            o.put("emparejado", d.getBondState() == BluetoothDevice.BOND_BONDED);
        } catch (Exception e) {
            /* dispositivo sin datos */
        }
        return o;
    }

    private void registrarReceptor() {
        if (receptor != null) return;
        receptor = new BroadcastReceiver() {
            @Override
            public void onReceive(Context contexto, Intent intento) {
                String accion = intento == null ? null : intento.getAction();
                if (BluetoothDevice.ACTION_FOUND.equals(accion)) {
                    BluetoothDevice d = intento.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    if (d == null) return;
                    try {
                        String mac = d.getAddress();
                        if (mac == null || !vistos.add(mac)) return;
                        JSONObject o = new JSONObject();
                        o.put("tipo", "encontrado");
                        o.put("dispositivo", dispositivo(d));
                        emitir(o);
                    } catch (Exception e) {
                        /* dispositivo ilegible */
                    }
                } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(accion)) {
                    buscando = false;
                    emitirEstado();
                    quitarReceptor();
                }
            }
        };
        IntentFilter filtro = new IntentFilter();
        filtro.addAction(BluetoothDevice.ACTION_FOUND);
        filtro.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                actividad.registerReceiver(receptor, filtro, Context.RECEIVER_NOT_EXPORTED);
            } else {
                actividad.registerReceiver(receptor, filtro);
            }
        } catch (Exception e) {
            receptor = null;
        }
    }

    private void quitarReceptor() {
        if (receptor == null) return;
        try {
            actividad.unregisterReceiver(receptor);
        } catch (Exception e) {
            /* ya estaba quitado */
        }
        receptor = null;
    }

    private void cancelarBusqueda() {
        if (finBusqueda != null) {
            principal.removeCallbacks(finBusqueda);
            finBusqueda = null;
        }
        try {
            if (adaptador() != null && adaptador().isDiscovering()) adaptador().cancelDiscovery();
        } catch (Exception e) {
            /* nada */
        }
        buscando = false;
    }

    /* ---------- sala ---------- */

    public void crearSala() {
        if (!comprobar()) return;
        desconectar();
        final int gen = generacion;
        anfitrion = true;
        aviso = "Sala creada. Esperando a tu compañero…";
        emitirEstado();
        hiloAceptar = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    servidor = adaptador().listenUsingRfcommWithServiceRecord(
                            "WarpStone", UUID_SERVICIO);
                    BluetoothSocket s = servidor.accept();
                    try {
                        servidor.close();
                    } catch (Exception e) {
                        /* nada */
                    }
                    servidor = null;
                    if (gen != generacion) {
                        try { s.close(); } catch (Exception e) { /* nada */ }
                        return;
                    }
                    usarEnchufe(s, "Compañero", true);
                } catch (Exception e) {
                    if (gen != generacion) return;
                    anfitrion = false;
                    aviso = "No se pudo crear la sala de Bluetooth";
                    emitirEstado();
                }
            }
        });
        hiloAceptar.start();
    }

    public String unirse(String mac) {
        if (!comprobar()) return "ERROR";
        if (mac == null || mac.trim().length() == 0) return "ERROR";
        BluetoothDevice destino;
        try {
            destino = adaptador().getRemoteDevice(mac.trim());
        } catch (Exception e) {
            aviso = "Ese teléfono ya no está disponible";
            emitirEstado();
            return "ERROR";
        }
        if (destino == null) {
            aviso = "Ese teléfono ya no está disponible";
            emitirEstado();
            return "ERROR";
        }
        if (destino.getBondState() != BluetoothDevice.BOND_BONDED) {
            try {
                destino.createBond();
            } catch (Exception e) {
                aviso = "No se pudo emparejar. Hazlo desde los ajustes de Bluetooth";
                emitirEstado();
                return "ERROR";
            }
            aviso = "Emparejando… espera y vuelve a tocar el teléfono";
            emitirEstado();
            return "EMPAREJANDO";
        }
        desconectar();
        final int gen = generacion;
        anfitrion = false;
        aviso = "Conectando con " + nombreDe(destino) + "…";
        emitirEstado();
        final BluetoothDevice elegido = destino;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    BluetoothSocket s = elegido.createRfcommSocketToServiceRecord(UUID_SERVICIO);
                    try {
                        if (adaptador() != null) adaptador().cancelDiscovery();
                    } catch (Exception e) {
                        /* nada */
                    }
                    s.connect();
                    if (gen != generacion) {
                        try { s.close(); } catch (Exception e) { /* nada */ }
                        return;
                    }
                    usarEnchufe(s, nombreDe(elegido), false);
                } catch (Exception e) {
                    if (gen != generacion) return;
                    conectado = false;
                    aviso = "No se pudo conectar. Comprueba que el otro teléfono creó la sala.";
                    emitirEstado();
                }
            }
        }).start();
        return "OK";
    }

    private String nombreDe(BluetoothDevice d) {
        try {
            String n = d.getName();
            if (n != null && n.trim().length() > 0) return n;
        } catch (Exception e) {
            /* sin permiso o sin nombre */
        }
        return "Compañero";
    }

    private void usarEnchufe(BluetoothSocket s, String nombre, boolean esAnfitrion) {
        enchufe = s;
        anfitrion = esAnfitrion;
        otro = nombre;
        conectado = true;
        aviso = "";
        try {
            salida = s.getOutputStream();
        } catch (Exception e) {
            salida = null;
        }
        emitirEstado();
        hiloLeer = new Thread(new Runnable() {
            @Override
            public void run() {
                leer();
            }
        });
        hiloLeer.start();
    }

    private void leer() {
        try {
            if (enchufe == null) return;
            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(enchufe.getInputStream(), Charset.forName("UTF-8")));
            String linea;
            while ((linea = lector.readLine()) != null) {
                JSONObject o = new JSONObject();
                o.put("tipo", "mensaje");
                o.put("texto", linea);
                o.put("de", otro);
                emitir(o);
            }
        } catch (Exception e) {
            /* el otro jugador se desconectó */
        }
        if (conectado) {
            aviso = "Se perdió la conexión con el compañero";
            desconectar();
        }
    }

    public String enviar(String texto) {
        if (!conectado || salida == null) return "ERROR";
        try {
            salida.write((texto == null ? "" : texto).getBytes(Charset.forName("UTF-8")));
            salida.write('\n');
            salida.flush();
            return "OK";
        } catch (Exception e) {
            aviso = "No se pudo enviar el mensaje";
            desconectar();
            return "ERROR";
        }
    }

    public void desconectar() {
        boolean habia = conectado || anfitrion;
        generacion++;
        conectado = false;
        anfitrion = false;
        otro = "";
        try {
            if (salida != null) salida.close();
        } catch (Exception e) {
            /* nada */
        }
        salida = null;
        try {
            if (enchufe != null) enchufe.close();
        } catch (Exception e) {
            /* nada */
        }
        enchufe = null;
        try {
            if (servidor != null) servidor.close();
        } catch (Exception e) {
            /* nada */
        }
        servidor = null;
        if (habia) emitirEstado();
    }

    /* ---------- visibilidad ---------- */

    public void visible() {
        if (adaptador() == null) {
            aviso = "Este teléfono no tiene Bluetooth";
            emitirEstado();
            return;
        }
        if (!adaptador().isEnabled()) {
            aviso = "Enciende el Bluetooth para hacerte visible";
            emitirEstado();
            return;
        }
        if (Build.VERSION.SDK_INT >= 31
                && actividad.checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE)
                != PackageManager.PERMISSION_GRANTED) {
            pedirPermisos();
            return;
        }
        Intent intento = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
        intento.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300);
        try {
            actividad.startActivityForResult(intento, CODIGO_VISIBLE);
        } catch (Exception e) {
            aviso = "No se pudo hacer visible el teléfono";
            emitirEstado();
        }
    }

    public void alResultadoVisibilidad(int resultado) {
        if (resultado > 0) {
            aviso = "Tu teléfono es visible " + resultado + " segundos";
        } else {
            aviso = "No se activó la visibilidad";
        }
        emitirEstado();
    }

    /* ---------- ciclo de vida ---------- */

    private boolean comprobar() {
        if (adaptador() == null) {
            aviso = "Este teléfono no tiene Bluetooth";
            emitirEstado();
            return false;
        }
        if (!adaptador().isEnabled()) {
            aviso = "Enciende el Bluetooth para jugar acompañado";
            emitirEstado();
            return false;
        }
        if (!tieneConexion()) {
            aviso = "Concede el permiso de Bluetooth";
            emitirEstado();
            pedirPermisos();
            return false;
        }
        return true;
    }

    public void cerrar() {
        desconectar();
        generacion++;
        cancelarBusqueda();
        quitarReceptor();
    }
}