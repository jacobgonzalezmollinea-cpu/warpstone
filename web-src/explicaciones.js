/*
 * Explicaciones en lenguaje simple de cada bloque.
 * Se muestran al tocar un bloque en el editor.
 */

export const EXPLICACIONES = {
  /* Eventos */
  al_iniciar: 'Todo lo que pongas debajo se ejecuta cuando tocas la bandera verde.',
  al_tocar_personaje: 'Se ejecuta cuando tocas el personaje en el escenario.',
  al_presionar_tecla: 'Se ejecuta cuando pulsas una tecla del teclado.',
  al_recibir_mensaje: 'Se ejecuta cuando otro bloque envía ese mismo mensaje.',
  al_empezar_como_clon: 'Se ejecuta cuando el personaje se convierte en copia de sí mismo.',
  transmitir: 'Avisa a los demás scripts con ese mensaje para que empiecen.',
  al_recibir_coop: 'Se ejecuta cuando el teléfono conectado por Bluetooth envía un mensaje.',
  coop_enviar: 'Envía un mensaje al otro jugador conectado por Bluetooth.',
  coop_mensaje: 'El último mensaje que llegó del otro jugador.',
  coop_de: 'El nombre del teléfono que envió el último mensaje.',
  coop_conectado: 'Es verdadero cuando hay otro jugador conectado por Bluetooth.',

  /* Efectos */
  particulas_crear: 'Crea un efecto de partículas (fuego, nieve, agua o estrellas) en el escenario.',
  particulas_limpiar: 'Borra todas las partículas del escenario.',
  filtro_camara: 'Aplica un filtro visual al escenario (sepia, gris, invertir, desenfoque, vintage).',

  /* Sensores */
  bateria_nivel: 'Devuelve el porcentaje de batería del teléfono (0 a 100).',
  linterna_encender: 'Enciende la linterna del teléfono, si tiene.',
  linterna_apagar: 'Apaga la linterna del teléfono.',

  /* Físicas */
  fisica_gravedad: 'Activa la gravedad para que el personaje caiga.',
  fisica_velocidad_x: 'Fija la velocidad horizontal del personaje.',
  fisica_velocidad_y: 'Fija la velocidad vertical del personaje.',
  fisica_rebote_bordes: 'Hace que el personaje rebote al tocar los bordes.',
  tocando_borde: 'Es verdadero si el personaje toca un borde del escenario.',
  tocando_sprite: 'Es verdadero si el personaje toca otro personaje.',
  transmitir_y_esperar: 'Avisa con el mensaje y espera a que terminen los scripts que lo reciben.',

  /* Movimiento */
  mover_pasos: 'Mueve el personaje hacia donde apunta la cantidad de pasos que indiques.',
  girar_grados: 'Gira el personaje los grados que le digas (positivo a la derecha).',
  ir_a_xy: 'Coloca el personaje en la posición x, y del escenario.',
  ir_a_objeto: 'Coloca el personaje encima del ratón o de otro objeto.',
  cambiar_x: 'Suma a la posición horizontal: positivo va a la derecha.',
  cambiar_y: 'Suma a la posición vertical: positivo va hacia arriba.',
  apuntar_direccion: 'Cambia hacia dónde mira el personaje. 90 es derecha y 0 es arriba.',
  apuntar_hacia: 'Hace que el personaje mire hacia el ratón.',
  deslizar: 'Mueve el personaje poco a poco hasta una posición en el tiempo indicado.',
  rebotar_si_toca_borde: 'Si el personaje choca con el borde, lo devuelve hacia dentro.',
  fijar_estilo_rotacion: 'Elige si el personaje gira al moverse o se queda siempre derecho.',
  posicion_x: 'Devuelve la posición horizontal actual del personaje.',
  posicion_y: 'Devuelve la posición vertical actual del personaje.',
  direccion_actual: 'Devuelve hacia dónde mira el personaje.',

  /* Apariencia */
  decir: 'Muestra un globo de texto encima del personaje.',
  pensar: 'Muestra un globo de pensamiento encima del personaje.',
  cambiar_color: 'Cambia el color del personaje sumando el valor que indiques.',
  cambiar_tamano: 'Hace el personaje más grande o más pequeño.',
  fijar_tamano: 'Pone el personaje al tamaño exacto en porcentaje.',
  mostrar: 'Hace visible el personaje.',
  ocultar: 'Esconde el personaje del escenario.',
  cambiar_efecto: 'Suma un efecto visual (color, giro, brillo…) al personaje.',
  fijar_efecto: 'Pone un efecto visual en el valor exacto que indiques.',
  borrar_efectos: 'Quita todos los efectos visuales del personaje.',
  siguiente_disfraz: 'Pasa al siguiente disfraz del personaje.',
  cambiar_disfraz: 'Avanza varios disfraces de golpe.',
  fijar_disfraz: 'Pone un disfraz concreto por su número.',
  siguiente_fondo: 'Cambia al siguiente fondo del escenario.',
  cambiar_fondo: 'Avanza varios fondos de golpe.',
  fijar_fondo: 'Pone un fondo concreto por su número.',
  numero_disfraz: 'Devuelve el número del disfraz que lleva el personaje.',
  nombre_disfraz: 'Devuelve el nombre del disfraz que lleva el personaje.',
  numero_fondo: 'Devuelve el número del fondo actual.',
  nombre_fondo: 'Devuelve el nombre del fondo actual.',
  tamano_sprite: 'Devuelve el tamaño actual del personaje en porcentaje.',

  /* Control */
  esperar: 'Pausa el script los segundos que indiques.',
  repetir: 'Repite las veces indicadas todo lo que pongas dentro.',
  por_siempre: 'Repite sin parar todo lo que pongas dentro.',
  si: 'Si la condición se cumple, hace lo que tiene dentro.',
  si_sino: 'Si la condición se cumple hace una cosa; si no, la otra.',
  repetir_hasta: 'Repite hasta que la condición se cumpla.',
  esperar_hasta: 'No sigue hasta que la condición se cumpla.',
  detener: 'Para los scripts del proyecto.',
  crear_clon: 'Crea una copia del personaje que se comporta por su cuenta.',
  borrar_este_clon: 'Elimina la copia en la que se ejecuta este bloque.',

  /* Operadores */
  math_number: 'Un número escrito a mano.',
  math_arithmetic: 'Hace una cuenta: suma, resta, multiplicación o división.',
  math_mod: 'Calcula el resto de una división.',
  math_random: 'Elige un número al azar entre los dos que indiques.',
  math_round: 'Redondea un número al entero más cercano.',
  math_abs: 'Quita el signo: convierte negativos en positivos.',
  math_floor: 'Redondea hacia abajo.',
  math_ceil: 'Redondea hacia arriba.',
  math_sqrt: 'Calcula la raíz cuadrada.',
  math_sin: 'Calcula el seno de un ángulo en grados.',
  math_cos: 'Calcula el coseno de un ángulo en grados.',
  math_tan: 'Calcula la tangente de un ángulo en grados.',
  math_asin: 'Calcula el arcoseno y devuelve grados.',
  math_acos: 'Calcula el arcocoseno y devuelve grados.',
  math_atan: 'Calcula la arcotangente y devuelve grados.',
  math_ln: 'Calcula el logaritmo natural.',
  math_log: 'Calcula el logaritmo en base 10.',
  math_pow_e: 'Calcula el número e elevado al valor indicado.',
  math_pow_10: 'Calcula 10 elevado al valor indicado.',
  logic_compare: 'Compara dos valores y responde verdadero o falso.',
  logic_and: 'Es verdadero solo si las dos condiciones se cumplen.',
  logic_or: 'Es verdadero si se cumple alguna de las dos condiciones.',
  logic_not: 'Invierte: lo verdadero pasa a falso y al revés.',
  logic_boolean: 'Un valor de verdadero o falso.',
  text_join: 'Junta dos textos en uno solo.',
  text_letter_of: 'Devuelve una letra concreta de un texto.',
  text_length: 'Cuenta cuántas letras tiene un texto.',
  text_contains: 'Dice si un texto contiene otro.',
  variable_leer: 'Lee el valor guardado en una variable.',
  fijar_var: 'Guarda un valor en una variable.',
  cambiar_var: 'Suma a la variable el valor que indiques.',

  /* Listas */
  lista_agregar: 'Añade un elemento al final de la lista.',
  lista_elemento: 'Devuelve el elemento que está en esa posición de la lista.',
  lista_longitud: 'Dice cuántos elementos tiene la lista.',
  lista_vaciar: 'Borra todos los elementos de la lista.',

  /* Sonido y música */
  tocar_sonido: 'Reproduce un sonido sin detener el resto del script.',
  tocar_sonido_hasta_terminar: 'Reproduce el sonido y espera a que acabe.',
  detener_todos_sonidos: 'Corta todos los sonidos que estén sonando.',
  cambiar_volumen: 'Sube o baja el volumen del proyecto.',
  fijar_volumen: 'Pone el volumen en el valor exacto.',
  volumen_actual: 'Devuelve el volumen actual.',
  cambiar_tempo: 'Sube o baja el tempo de la música.',
  fijar_tempo: 'Pone el tempo en el valor exacto.',
  tempo_actual: 'Devuelve el tempo actual.',
  musica_tocar_nota: 'Toca una nota musical durante el tiempo indicado.',
  musica_fijar_instrumento: 'Elige el instrumento con el que suenan las notas.',

  /* Sensores */
  tocando: 'Dice si el personaje toca el borde del escenario o el ratón.',
  tocando_color: 'Dice si el personaje toca un color concreto.',
  color_toca_color: 'Dice si dos colores se tocan en el escenario.',
  distancia_a: 'Mide la distancia hasta el ratón.',
  preguntar_y_esperar: 'Hace una pregunta, espera la respuesta y la guarda.',
  respuesta: 'Devuelve lo último que escribió el jugador.',
  temporizador: 'Devuelve los segundos que han pasado desde el último reinicio.',
  reiniciar_temporizador: 'Pone el temporizador a cero.',
  tecla_presionada: 'Dice si una tecla está pulsada ahora mismo.',
  raton_x: 'Devuelve la posición horizontal del ratón.',
  raton_y: 'Devuelve la posición vertical del ratón.',
  fecha_actual: 'Devuelve un dato de la fecha u hora actual.',
  dias_desde_2000: 'Cuenta los días que han pasado desde el año 2000.',
  nombre_de_usuario: 'Devuelve el nombre de quien está jugando.',
  volumen_alto: 'Dice si el micrófono detecta ruido fuerte.',

  /* Lápiz */
  lapiz_bajar: 'El lápiz empieza a dibujar cuando el personaje se mueve.',
  lapiz_subir: 'El lápiz deja de dibujar.',
  lapiz_borrar_todo: 'Borra todo lo dibujado con el lápiz.',
  lapiz_estampar: 'Deja una copia del personaje dibujada en el escenario.',
  lapiz_cambiar_color: 'Cambia el color del lápiz sumando un valor.',
  lapiz_fijar_color: 'Pone el color del lápiz en el valor exacto.',
  lapiz_cambiar_tamano: 'Hace el trazo del lápiz más grueso o más fino.',
  lapiz_fijar_tamano: 'Pone el grosor del trazo en el valor exacto.',
  lapiz_cambiar_tono: 'Cambia el tono del color del lápiz.',
  lapiz_fijar_tono: 'Pone el tono del lápiz en el valor exacto.',
  lapiz_cambiar_brillo: 'Aclara u oscurece el trazo del lápiz.',
  lapiz_fijar_brillo: 'Pone el brillo del lápiz en el valor exacto.',
  lapiz_cambiar_transparencia: 'Hace el trazo más transparente.',
  lapiz_fijar_transparencia: 'Pone la transparencia del lápiz en el valor exacto.',

  /* Mis bloques */
  mis_bloques_llamar: 'Llama a un bloque que hayas creado tú. Todavía es un recordatorio.'
};

/* Devuelve una explicación para el bloque, o una genérica si no está en la lista. */
export function explicarBloque(tipo, textoBloque) {
  if (EXPLICACIONES[tipo]) return EXPLICACIONES[tipo];
  if (textoBloque) return 'Este bloque hace: «' + textoBloque + '».';
  return 'Este bloque todavía no tiene explicación.';
}
