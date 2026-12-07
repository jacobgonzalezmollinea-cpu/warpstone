/*
 * Misiones (tutoriales), logros y reto diario.
 * El progreso se guarda en localStorage desde app.js.
 */

export var MISIONES = [
  {
    id: 'saludo',
    titulo: '1. Saluda',
    texto: 'Usa «al hacer clic en la bandera verde» y «decir» para que el personaje hable.',
    pista: 'Arrastra los dos bloques y encájalos uno debajo del otro.',
    requiere: ['al_iniciar', 'decir']
  },
  {
    id: 'movimiento',
    titulo: '2. Muévete',
    texto: 'Añade un bloque de movimiento: «mover» o «cambiar x».',
    pista: 'Están en la categoría Movimiento.',
    requiere: ['al_iniciar', 'decir', 'mover_pasos']
  },
  {
    id: 'bucle',
    titulo: '3. Repite',
    texto: 'Haz que el movimiento se repita con «repetir» o «por siempre».',
    pista: 'Los bucles están en Control.',
    requiere: ['al_iniciar', 'mover_pasos', 'repetir']
  },
  {
    id: 'pregunta',
    titulo: '4. Pregunta',
    texto: 'Usa «preguntar y esperar» y responde con una condición «si».',
    pista: 'Sensores → preguntar y esperar; Operadores → comparar.',
    requiere: ['al_iniciar', 'preguntar_y_esperar', 'si']
  },
  {
    id: 'lapiz',
    titulo: '5. Dibuja',
    texto: 'Baja el lápiz y muévete para dejar un trazo.',
    pista: 'Categoría Lápiz → bajar lápiz.',
    requiere: ['lapiz_bajar', 'mover_pasos']
  }
];

export function misionCumplida(mision, tipos) {
  if (!mision || !mision.requiere) return false;
  for (var i = 0; i < mision.requiere.length; i++) {
    if (tipos.indexOf(mision.requiere[i]) === -1) return false;
  }
  return true;
}

export var LOGROS = [
  { id: 'primer_paso', titulo: 'Primer paso', texto: 'Crea tu primer proyecto.', campo: 'proyectos', meta: 1 },
  { id: 'constructor', titulo: 'Constructor', texto: 'Usa 15 tipos de bloque distintos.', campo: 'tipos', meta: 15 },
  { id: 'jugador', titulo: 'A jugar', texto: 'Ejecuta un proyecto 5 veces.', campo: 'ejecuciones', meta: 5 },
  { id: 'exportador', titulo: 'Exportador', texto: 'Exporta un proyecto a .apk, .exe o .html.', campo: 'exports', meta: 1 },
  { id: 'prolijo', titulo: 'Colección', texto: 'Ten 3 proyectos guardados.', campo: 'guardados', meta: 3 },
  { id: 'explorador', titulo: 'Explorador', texto: 'Abre una plantilla de juego.', campo: 'plantillas', meta: 1 },
  { id: 'alumno', titulo: 'Alumno aplicado', texto: 'Completa 3 misiones.', campo: 'misiones', meta: 3 }
];

export var RETOS = [
  { id: 'saluda', texto: 'Haz que el personaje diga tu nombre.', mision: 'saludo' },
  { id: 'mueve', texto: 'Mueve el personaje 100 pasos en total.', mision: 'movimiento' },
  { id: 'repite', texto: 'Dibuja un cuadrado con «repetir».', mision: 'bucle' },
  { id: 'pregunta', texto: 'Haz una pregunta y responde según lo que escriba el jugador.', mision: 'pregunta' },
  { id: 'pinta', texto: 'Dibuja una línea con el lápiz.', mision: 'lapiz' }
];

/* Reto del día: cambia solo, uno distinto cada día. */
export function retoDelDia(fecha) {
  var d = fecha || new Date();
  var dia = Math.floor(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()) / 86400000);
  var reto = RETOS[dia % RETOS.length];
  var clave = d.getFullYear() + '-' + (d.getMonth() + 1) + '-' + d.getDate();
  return { id: reto.id, texto: reto.texto, mision: reto.mision, clave: clave };
}
