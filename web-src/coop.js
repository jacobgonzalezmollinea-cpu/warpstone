/* Cooperativo por Bluetooth.
   En el teléfono habla con el puente de Android; en el navegador simula la
   conexión para poder probar los bloques y los avatares sin Bluetooth. */

var nativo = (typeof window !== 'undefined' && window.Android &&
  typeof window.Android.coopEstado === 'function') ? window.Android : null;

var info = {
  soportado: !!nativo,
  simulado: !nativo,
  disponible: false,
  encendido: false,
  conectado: false,
  anfitrion: false,
  otro: '',
  nombre: '',
  permiso: '',
  buscando: false,
  mensaje: '',
  dispositivos: []
};

if (!nativo) {
  info.dispositivos = [{ nombre: 'Jugador 2 (prueba)', mac: 'SIM', emparejado: true }];
  info.mensaje = 'Vista previa: aquí la conexión Bluetooth se simula.';
}

var oyentes = [];
var registro = [];

function emitir(ev) {
  oyentes.slice().forEach(function (fn) {
    try { fn(ev); } catch (e) { /* un oyente con fallo no rompe a los demás */ }
  });
}

function cambiar(parcial) {
  for (var k in parcial) {
    if (Object.prototype.hasOwnProperty.call(parcial, k)) info[k] = parcial[k];
  }
  emitir({ tipo: 'estado' });
}

function anotar(quien, texto) {
  registro.unshift({ quien: quien, texto: String(texto == null ? '' : texto), hora: Date.now() });
  if (registro.length > 30) registro.pop();
  emitir({ tipo: 'registro' });
}

/* ---------- API para la app ---------- */

export function coopEstado() {
  return {
    soportado: info.soportado,
    simulado: info.simulado,
    disponible: info.disponible,
    encendido: info.encendido,
    conectado: info.conectado,
    anfitrion: info.anfitrion,
    otro: info.otro,
    nombre: info.nombre,
    permiso: info.permiso,
    buscando: info.buscando,
    mensaje: info.mensaje,
    dispositivos: info.dispositivos.slice(),
    registro: registro.slice()
  };
}

export function coopAlCambiar(fn) {
  oyentes.push(fn);
  return function () {
    var i = oyentes.indexOf(fn);
    if (i !== -1) oyentes.splice(i, 1);
  };
}

export function coopPermisos() {
  if (!nativo) return 'SIMULADO';
  var r = 'ERROR';
  try { r = String(nativo.coopPermisos() || ''); } catch (e) { r = 'ERROR'; }
  info.permiso = r;
  return r;
}

export function coopEmparejados() {
  if (!nativo) return;
  try { nativo.coopEmparejados(); } catch (e) { /* sin lista */ }
}

export function coopBuscar() {
  if (!nativo) {
    cambiar({ buscando: false, mensaje: 'En el teléfono se buscan los Bluetooth de cerca.' });
    return;
  }
  cambiar({ buscando: true });
  try { nativo.coopBuscar(); } catch (e) { cambiar({ buscando: false }); }
}

export function coopAnfitrion() {
  if (!nativo) {
    cambiar({
      conectado: true,
      anfitrion: true,
      otro: 'Jugador 2 (prueba)',
      mensaje: 'Conexión simulada para probar en el navegador.'
    });
    return;
  }
  try { nativo.coopAnfitrion(); } catch (e) { /* sin Bluetooth */ }
}

export function coopVisible() {
  if (!nativo) return;
  try { nativo.coopVisible(); } catch (e) { /* sin visibilidad */ }
}

export function coopUnirse(mac) {
  if (!nativo) {
    if (!mac) return 'ERROR';
    cambiar({
      conectado: true,
      anfitrion: false,
      otro: 'Anfitrión (prueba)',
      mensaje: 'Conexión simulada para probar en el navegador.'
    });
    return 'OK';
  }
  try { return String(nativo.coopUnirse(mac) || 'ERROR'); } catch (e) { return 'ERROR'; }
}

export function coopDesconectar() {
  if (!nativo) {
    cambiar({ conectado: false, anfitrion: false, otro: '', mensaje: 'Conexión de prueba cerrada.' });
    return;
  }
  try { nativo.coopDesconectar(); } catch (e) { /* nada */ }
}

export function coopEnviar(texto) {
  var limpio = String(texto == null ? '' : texto);
  if (!info.conectado) return false;
  var esPosicion = false;
  if (limpio.charAt(0) === '{') {
    try { esPosicion = JSON.parse(limpio).t === 'pos'; } catch (e) { esPosicion = false; }
  }
  if (!esPosicion) anotar('Yo', limpio);
  if (nativo) {
    try { nativo.coopEnviar(limpio); } catch (e) { /* sin conexión */ }
    return true;
  }
  setTimeout(function () {
    var de = info.otro || 'Jugador 2';
    if (!esPosicion) anotar(de, limpio);
    emitir({ tipo: 'mensaje', texto: limpio, de: de });
  }, 320);
  return true;
}

/* Recibe los avisos que manda el teléfono. */
export function coopNativo(json) {
  var ev = json;
  if (typeof json === 'string') {
    try { ev = JSON.parse(json); } catch (e) { return; }
  }
  if (!ev || !ev.tipo) return;

  if (ev.tipo === 'estado') {
    cambiar({
      disponible: !!ev.disponible,
      encendido: !!ev.encendido,
      conectado: !!ev.conectado,
      anfitrion: !!ev.anfitrion,
      otro: ev.otro || '',
      nombre: ev.nombre || info.nombre,
      permiso: ev.permiso || info.permiso,
      buscando: !!ev.buscando,
      mensaje: ev.mensaje || ''
    });
    return;
  }

  if (ev.tipo === 'dispositivos') {
    cambiar({
      dispositivos: Array.isArray(ev.lista) ? ev.lista : [],
      buscando: !!ev.buscando
    });
    return;
  }

  if (ev.tipo === 'encontrado') {
    var d = ev.dispositivo;
    if (!d || !d.mac) return;
    var ya = false;
    info.dispositivos.forEach(function (x) { if (x.mac === d.mac) ya = true; });
    if (!ya) info.dispositivos = info.dispositivos.concat([d]);
    emitir({ tipo: 'dispositivos' });
    return;
  }

  if (ev.tipo === 'mensaje') {
    var texto = ev.texto == null ? '' : String(ev.texto);
    var esPosicion = false;
    if (texto.charAt(0) === '{') {
      try { esPosicion = JSON.parse(texto).t === 'pos'; } catch (e) { esPosicion = false; }
    }
    if (!esPosicion) anotar(ev.de || info.otro || 'Compañero', texto);
    emitir({ tipo: 'mensaje', texto: texto, de: ev.de || info.otro || 'Compañero' });
  }
}

/* ---------- lo que usan los bloques y el motor ---------- */

if (typeof window !== 'undefined') {
  window.WarpCoop = {
    get conectado() { return !!info.conectado; },
    get otro() { return info.otro || ''; },
    enviar: coopEnviar,
    alRecibir: function (fn) {
      var envuelto = function (ev) {
        if (!ev) return;
        if (ev.tipo === 'mensaje') fn(ev);
        else if (ev.tipo === 'estado') fn({ tipo: 'estado', conectado: !!info.conectado });
      };
      oyentes.push(envuelto);
      return function () {
        var i = oyentes.indexOf(envuelto);
        if (i !== -1) oyentes.splice(i, 1);
      };
    },
    nativo: coopNativo
  };

  if (nativo) {
    try { coopNativo(nativo.coopEstado()); } catch (e) { /* estado inicial vacío */ }
  }
}
