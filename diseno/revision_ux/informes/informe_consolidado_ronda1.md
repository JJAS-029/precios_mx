# Revisión UI/UX/accesibilidad/usabilidad — ronda 1 (consolidado)

Metodología: Elephant-Goldfish Model (`egm-review-loop`). Elephant: Claude (contexto completo). Goldfish: 4 revisores
Gemini (`agy` 1.6.0, sesión nueva cada uno, modo solo lectura `--mode plan`, esfuerzo alto) con el documento
`app_para_revision.md`, el estándar `estandar_ux_movil.md`, 19 capturas y el código de `ui/`.
Fecha: 2026-12-20. App revisada: 0.5.1 (versionCode 10).

Estado de los revisores: los 4 **completaron** en el segundo intento (el primero falló porque intentaron usar la
terminal; se reintentó con la lista explícita de archivos). Informes originales: `ronda1_<revisor>.md`.

47 hallazgos en bruto → **31 hallazgos consolidados** (sin duplicados) + 2 rebatidos.
Severidad: 3 Blocker · 23 Major · 5 Nit.

Columna "Decisión": **CORREGIR** (propuesta del Elephant) · **REBATIR** (con razón) · **DECIDIR** (cambio de diseño que
requiere tu decisión).

## Blockers (accesibilidad)

| ID | Hallazgo | Fuentes | Decisión |
|---|---|---|---|
| B1 | Botones hechos con emoji/símbolos (⛽ 🛒 ⚙ ← ☆ − + 🗑 ✕) sin nombre accesible ni estado: TalkBack lee "surtidor de gasolina", "estrella blanca", "cruz de multiplicación". | acc-1, ui-2 | CORREGIR: iconos vectoriales Material de 24 dp con `contentDescription` en español; favorito como interruptor con estado. |
| B2 | La gráfica solo se consulta tocando/arrastrando: inaccesible con TalkBack o dificultades motrices. | acc-2 | CORREGIR: resumen accesible + botones "semana anterior / siguiente". |
| B3 | Ningún cambio se anuncia (resultado del semáforo, "Guardado", avisos): con TalkBack el resultado aparece en silencio. | acc-3 | CORREGIR: regiones vivas (`liveRegion`) en semáforo, confirmaciones y avisos. |

## Major

| ID | Hallazgo | Fuentes | Decisión |
|---|---|---|---|
| M1 | Contraste insuficiente dentro de tarjetas destacadas (`primaryContainer`): textos secundarios y ▲▼ verde/rojo < 4.5:1; en temas Plus Jitomate/Maíz azul llega a 1:1 (invisible). Botones "Compartir/Guardar lista" casi sin borde. | acc-4, ui-7 | CORREGIR: usar `onPrimaryContainer`, ▲▼ en píldora con fondo propio, botones con contraste garantizado. |
| M2 | Tonos claros de mapas/temporada (gris neutro, azul claro, salmón) y el dorado de favorita < 3:1 contra el fondo. | acc-5, ui-10 | CORREGIR: borde oscuro fino en barras, puntos y leyenda; neutro y dorado más oscuros. |
| M3 | Toques menores a 48 dp: − / + del mandado (40 dp), "usar kg", ✕ de las listas, enlaces de fuentes. | acc-6, ui-8 | CORREGIR. |
| M4 | Semántica básica: campo del semáforo sin etiqueta, interruptores sueltos, colores sin rol de opción, sin encabezados, emojis decorativos leídos ("tomate, Jitomate…"), "triángulo negro hacia abajo menos 28 %". | acc-7 | CORREGIR. |
| M5 | Texto grande y truncamientos: la barra encogida parte "¿A cómo?" y la fecha en 5 líneas; tarjetas de 150 dp cortan "Plátano Chiapas…", "Jitomate s…"; leyendas y selectores con anchos fijos. | acc-8, ui-1, ui-3, usa-10c | CORREGIR: 1 línea en la barra encogida, nombres en 2 líneas, anchos flexibles. |
| M6 | En "Mis precios" el veredicto es solo un punto de color. | acc-9 | CORREGIR: texto "Buen precio / Un poco caro / Caro". |
| M7 | Mapa de gasolina: sin botones de zoom, sin precios al entrar (zoom < nivel de etiquetas), la tarjeta no se cierra y tapa la atribución de MapLibre; en la lista, tocar cualquier parte de la fila saca a Google Maps. | acc-10, acc-11, ui-5, ux-8b, usa-9 | CORREGIR. |
| M8 | Navegación: 4 destinos apretados arriba a la derecha, lejos del pulgar; "Mis precios" (secundario) más visible que Mandado y Gasolina; abajo solo el anuncio. | ux-1, usa-5, ui-1 | **DECIDIR**: barra de navegación inferior (Precios · Mandado · Gasolina) y "Mis precios" a un menú. |
| M9 | Navegación sin pila: volver desde un sustituto regresa a la lista (no al producto anterior); al volver se pierde la búsqueda y el desplazamiento; una notificación puede "secuestrar" la pantalla. | ux-2, usa-9 | CORREGIR. |
| M10 | El precio grande es el de mayoreo; la referencia de menudeo ("hasta $78/kg") solo aparece al escribir en el semáforo. En el tianguis alguien ve $52 y cree que $70 es caro. | ux-4, usa-1 | CORREGIR: mostrar siempre "En mercado o tianguis: hasta ~$78/kg" con "¿Cómo se calcula?". |
| M11 | Bajo "💡 Está caro, mejor cambia" aparecen alternativas **más caras** (jitomate bola $115 para jitomate saladette $52). Verificado en el código. | ux-6, usa-6 | CORREGIR: solo alternativas más baratas bajo ese título. |
| M12 | Detalle de 9 tarjetas: lo de la compra (semáforo, mandado) compite con el análisis (gráfica, temporada, mapa, mercados). | ux-6, usa-6, ui-12 | **DECIDIR**: bloque de compra arriba y el análisis en una sección plegable "Más datos". |
| M13 | Lista: fecha repetida dos veces, secciones que empujan "Todos los productos", sin filtros por categoría; "Está caro, mejor cambia" sin precios y repitiendo el mismo sustituto. | ux-5, ui-11, usa-12 | CORREGIR: una sola fecha, chips Frutas/Verduras/Chiles/Huevo/Pollo, precios en la sección de cambios. |
| M14 | Armar el mandado es lento: hay que entrar al detalle de cada producto; los buscadores no tienen ✕; en el mandado no hay "+ Agregar producto". | ux-3, usa-5 | CORREGIR. |
| M15 | Primer uso: la letra de la insignia es del estado pero el título es la ciudad ("B · Tijuana"); no explica por qué elegir una central; búsqueda sin resultados sin salida; sin "Reintentar" cuando no hay conexión. | ux-7, usa-8b | CORREGIR. |
| M16 | Gasolina: si falla o se niega la ubicación no hay aviso; el botón desaparece y no se puede volver a ubicar; no se puede ordenar por cercanía; sin "Ampliar a 10 km" cuando no hay resultados. | ux-8, usa-7, usa-10b | CORREGIR. |
| M17 | Callejones sin salida: "Mis precios" vacío sin botón; tras guardar no hay "Ver Mis precios"; registros no se abren; avisos encendidos sin permiso y sin botón "Activar notificaciones"; el permiso no se vuelve a revisar al regresar. | ux-9, usa-7, usa-12 | CORREGIR. |
| M18 | Al tocar un color bloqueado (🔒 Plus) el aviso aparece arriba, fuera de la vista: parece que no pasa nada. | ux-10, acc-3 | CORREGIR: Snackbar con "Ver Plus". |
| M19 | El campo del semáforo acepta "85..5" (el resultado desaparece sin explicar), no avisa montos absurdos, no tiene ✕ ni "Listo", y siempre es por kilo aunque se compre por pieza. | usa-2 | CORREGIR (incluye "por pieza" en productos con peso por pieza). |
| M20 | Lenguaje: "mediana", SNIIM/CNE sin explicar, "Hortalizas", "mar." (¿martes o marzo?), "▼ -28%" sin decir contra qué, "1.6× mayoreo", "Compartir" envía CSV sin avisar. | usa-3 | CORREGIR. |
| M21 | Sin deshacer: 🗑 en el mandado borra al primer toque; "Quitar" en avisos; "Guardar lista" reemplaza sin preguntar. | usa-4 | CORREGIR: Snackbar "Deshacer" y confirmar al reemplazar. |
| M22 | Productos que se confunden: tomate verde con el mismo 🍅 que el jitomate; acelga, espinaca y apio con 🥬; con letra grande "Jitomate s…" no distingue saladette de bola. | usa-8a | CORREGIR en parte (ver R2). |
| M23 | Modo oscuro: insignias casi negras, semáforo sin colores para oscuro, paletas Plus oscuras con contenedores brillantes; el anuncio es una franja blanca pegada al contenido. | ui-6, ui-4 | CORREGIR (el contenido del anuncio lo controla AdMob: se enmarca con separador y etiqueta "Anuncio"). |

## Nit

| ID | Hallazgo | Fuentes | Decisión |
|---|---|---|---|
| N1 | Componentes inconsistentes: "Ir" como chip, selectores con y sin ✓, estados vacíos distintos, divisores, radios y encabezados diferentes, "Usar mi ubicación" con dos estilos. | ui-8, ui-9 | CORREGIR (componentes comunes). |
| N2 | Gráfica: el punto final se recorta en el borde; CDMX seleccionada se ve como mancha negra; la leyenda de gasolina no salta de línea. | ui-10 | CORREGIR. |
| N3 | Interacciones que no se descubren: la gráfica no dice "toca o desliza" ni qué es la banda gris; las barras de temporada no se tocan; ☆ sin explicación. | ux-11, usa-11 | CORREGIR. |
| N4 | Mapa nacional: estados pequeños difíciles de tocar; las listas "Ver todos" no se pueden tocar. | acc-12 | CORREGIR. |
| N5 | La hora de la gasolina sale en 24 h aunque el teléfono use 12 h. | (de usa-10a) | CORREGIR. |
| N6 | (Elephant) En el mapa de gasolina de la CDMX casi todos los puntos salen del mismo color porque muchas tienen el mismo precio: los empates caen en el mismo quintil. | observación propia | CORREGIR: niveles por precio distinto, no por posición. |

## Rebatidos

| ID | Hallazgo | Razón |
|---|---|---|
| R1 | "Hora futura: el reloj marca 10:18 y dice revisado hoy a las 17:36" (usa-10a). | Falso: el emulador estaba en UTC con reloj de 12 h; eran las **22:18**. Queda solo N5 (formato 12/24 h). |
| R2 | "Mostrar la dirección de cada gasolinera" (usa-8c) y "emoji distinto para tomate verde" (usa-8a). | La fuente de la CNE no trae dirección (solo razón social y coordenadas); se mitiga con la distancia y el mapa. No existe emoji de tomatillo; se mitiga con nombres en 2 líneas (M5) y la categoría. |

## Lo que los revisores piden conservar
Semáforo con veredicto en texto y color · cifras grandes legibles · escala azul–rojo apta para daltonismo con lista
alternativa · ahorro por tanque en pesos · mandado por pieza/kilo con listas · funcionamiento sin conexión · modo oscuro
gratuito · confirmaciones existentes (vaciar mandado, cargar lista, borrar registro).

## Plan propuesto (por fases)
* **Fase A — Accesibilidad** (sin cambiar el diseño): B1, B2, B3, M1–M6, N5.
* **Fase B — Claridad y errores**: M10, M11, M18–M22, N3.
* **Fase C — Navegación y flujos** (cambios estructurales): M8*, M9, M12*, M13–M17, M7.
* **Fase D — Pulido visual**: M23, N1, N2, N4, N6.
(*) requieren tu decisión.

Después de corregir, la metodología pide una **segunda ronda** con revisores nuevos hasta tener dos rondas seguidas sin
Blockers ni Majors abiertos (máximo 5 rondas).
