# Informe consolidado — Ronda 3 (v0.6.2)

Cuatro revisores Goldfish nuevos (UI visual, UX y flujos, accesibilidad, usabilidad) con las capturas de
`capturas/ronda3/`. **Ronda no limpia**: 2 Blocker de accesibilidad y varios Major que reportaron 2 o 3 revisores
por separado. Todo lo de CORREGIR quedó en v0.6.3.

## CORREGIR (hecho en v0.6.3)

| # | Hallazgo (revisores) | Corrección |
|---|---|---|
| 1 | **Blocker**: las tarjetas de "Barato esta semana" no se podían abrir con TalkBack (`clearAndSetSemantics` borraba el clic) (Acc.) | Se declaran `role = Button` y `onClick("Ver precio")` |
| 2 | **Blocker**: en Gasolina, la fila tocable se leía como control sin nombre y el texto aparte (Acc.) | El texto se fusiona en la fila; "Ir" se lee una vez |
| 3 | Buscar con un filtro activo daba 0 resultados y un mensaje falso; la lista no volvía arriba (UX, Usab., Acc.) | Al empezar a escribir se busca en "Todos"; si hay filtro: "No encontramos X en frutas" + "Buscar X en todos"; la lista vuelve arriba al buscar o filtrar |
| 4 | Con el teclado abierto solo cabía un resultado (UI, UX, Usab., Acc.) | Al buscar o filtrar se ocultan la tarjeta de la central, la fecha y la explicación; `imePadding` en la lista |
| 5 | "Deshacer" tapado por el teclado y que aparecía después en otra pantalla (UX, Usab., Acc.) | `imePadding` en el Snackbar; se descarta al cambiar de pantalla |
| 6 | Deshacer al quitar desde la lista restauraba la cantidad inicial (Usab.) | Restaura el artículo con su cantidad y lugar |
| 7 | "Está caro, mejor cambia" en Precios mostraba mayoreo sin decirlo (UX, Usab.) | Usa "hasta $X/kg", como el resto de la pantalla |
| 8 | Letra grande: "▲" separado de "+13%", nombre aplastado en alternativas, tarjetas de carrusel cortadas (UI, Acc.) | Espacio irrompible y `FlowRow`; el cambio va bajo el nombre; carruseles más anchos según la letra |
| 9 | Gráfica: botones segmentados sin palomita y que se recortan (UI, Acc.) | Chips con palomita en `FlowRow`, como en "¿Cuánto te cobran?" |
| 10 | Modo oscuro: anuncio como franja blanca de borde a borde; insignias oscuras (UI) | Anuncio con margen, esquinas y borde; insignia con fondo claro atenuado |
| 11 | Tarjeta del mapa de gasolina apretada y sin sombra (UI, Acc.) | Tarjeta propia elevada: nombre y cerrar arriba, detalle a todo lo ancho, precio grande e "Ir" abajo |
| 12 | Buscadores distintos entre pantallas; el de Precios sin borde (1.17:1) ni cambio al enfocar (UI, Acc.) | Componente común `CampoBusqueda` con borde `outline` (≥ 3:1) y borde principal al enfocar |
| 13 | Mis precios fuera del estilo de la app; "Enviar tabla"; resumen que sonaba a regaño; sin central (UI, Usab., UX) | Tarjeta como las demás, precio y borrar en una fila; "Enviar mis precios"; "X de N fueron precios justos"; dice la ciudad si el precio es de otra central |
| 14 | Estados de error/vacío/carga distintos; dos "Reintentar" en Gasolina; Mandado vacío sin desplazamiento (UI, UX) | `EstadoVacio` en Precios y Gasolina, aviso de error único con `errorContainer`, `LoadingIndicator` de 56 dp, Mandado vacío desplazable, presentación también sin conexión |
| 15 | Botones del mapa en verde llamativo (UI) | Superficie neutra |
| 16 | "¿Dónde compras?" repetido; central actual enterrada; "Usar mi ubicación" no llevaba a las cercanas; elegir central desde un producto perdía el producto (UI, UX, Usab.) | Sin título repetido; "Tu central actual" arriba; se desplaza a "Más cercanos a ti"; vuelve al producto |
| 17 | Ajustes: interruptores en verde sin permiso de notificaciones; productos seguidos sin abrir (UX, Usab., UI) | Aviso "en pausa" arriba y los interruptores no se ven encendidos sin permiso; filas tocables; Plus y Fuentes con la forma y tarjeta de las demás |
| 18 | Iconos de botones de tamaños distintos, tres iconos de borrar, dos estilos de "Activar notificaciones" (UI) | 18 dp en botones, 24 dp en filas; un icono de borrar; mismo botón con campana |
| 19 | Gasolina: cambiar a la ubicación real era un icono sin texto; resumen sin "Ir"; sin deslizar para actualizar; "(centro)" inexacto; orden ambiguo; filas sin indicio; el mapa no se movía a la elegida (UX, Usab.) | Botón "Usar mi ubicación"; resumen tocable con "Ir"; deslizar para actualizar; "Cerca de la central de abasto de Toluca"; "Orden: más baratas"; línea "Toca una gasolinera para verla en el mapa"; la cámara la deja arriba de la tarjeta |
| 20 | Detalle: veredicto tapado por el teclado; línea repetida; "¿Dónde?" sin borrar; "Está caro" debajo del mandado; "Más datos" se abría sin que se notara (UX, Usab.) | El veredicto se desplaza a la vista; la línea dice lo justo en la unidad elegida ("Por ½ kg, lo justo es hasta $53"); botón para borrar el lugar; "Está caro, mejor cambia" sube cuando aplica; al abrir "Más datos" se desplaza a su inicio |
| 21 | Número sospechoso: el semáforo verde/rojo dominaba sobre el aviso pequeño (Usab., Acc.) | Tarjeta "Revisa el número" con el caso (alto o bajo) y "Sí, es correcto"; `error()` en el campo |
| 22 | Tecnicismos y unidades (Usab., UX) | "Se vendió entre $60 y $73 el kilo"; "Mayoreo:" en la gráfica; "/kg" y explicación en mapa y mercados cercanos; "precios oficiales (CNE)" |
| 23 | "Actualizar precios" sin confirmación (Usab.) | Snackbar "Precios al día." |
| 24 | "-36 % contra su promedio" sin decir de qué (Usab.) | "36 % abajo de lo normal" |
| 25 | TalkBack: cambios sin anunciar, contraste en filas elegidas (Plus oscuros 4.06:1), favoritas solo por color, títulos sin `heading()`, "≈" e "Ir" leídos dos veces, chips de opción única como filtros, enlaces pequeños (Acc.) | `liveRegion` en resumen de gasolina, sin resultados, compra; `onSecondaryContainer` en filas elegidas; favoritas más grandes y precios desde zoom 10; `heading()` en todas las barras; `clearAndSetSemantics` sin símbolos; `selectableGroup` + `RadioButton`; enlaces como filas de 56 dp |
| 26 | El total del mandado no decía de qué central ni de cuándo (Usab.) | "Con precios de Toluca del mié 16 dic" |

## REBATIR

* **Barra superior que se oculta / cromo fijo** (UI 2, Acc. 11): el buscador fijo fue decisión de la ronda 2. Se
  atendió la causa (al buscar ya no aparecen la central ni la explicación, y la lista respeta el teclado).
* **Fijar combustible y radio en Gasolina** (Usab. 9.3): contradice la compactación decidida en la ronda 2; al
  subir un poco se ven de nuevo.
* **"Mis precios" en la barra superior** (UX 8, Usab. 10): se agregó "Ver mis precios anotados" en el semáforo
  cuando hay registros. El menú se queda porque "Actualizar precios" es la alternativa accesible al gesto, algo que
  el revisor de accesibilidad pidió conservar.
* **Central como subtítulo en la portada** (UX 2): al buscar ya no ocupa lugar; en la portada es la forma visible
  de cambiar de central.
* **Botones segmentados de Modo y Combustible con letra al 200 %** (Acc. 5): son tres opciones cortas con palomita;
  se cambiaron los de la gráfica (cuatro opciones), que eran los que se recortaban.
* **Subtítulo del mercado en la barra del Detalle al 200 %** (Acc. 11): `maxLines = 1` con elipsis; el nombre del
  mercado también está en el pie y en "En mercados cercanos".

## DECIDIR

Ninguno.
