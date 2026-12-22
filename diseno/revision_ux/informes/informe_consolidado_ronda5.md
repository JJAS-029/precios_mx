# Informe consolidado — ronda 5 (v0.6.4 → v0.6.5)

Cuatro revisores Gemini (UI visual, UX y flujos, accesibilidad, usabilidad) con las capturas de `capturas/ronda5/`
y el código de v0.6.4. Resultado: **no limpia** (1 Blocker, ~37 Major, ~9 Nit). Es la quinta y última ronda que
permite la metodología, así que no hay ronda 6: lo que queda pendiente se lista abajo.

## Blocker

| # | Hallazgo | Decisión |
|---|---|---|
| a11y-1 | Dentro de filas fusionadas (`clickable`/`selectable`/`mergeDescendants`), los textos con `contentDescription` propio hacían que TalkBack leyera **solo el precio** y se saltara el nombre del producto, la gasolinera o la central. | **CORREGIR.** Nuevo `Modifier.leerComo(texto)` en `Comunes.kt`: usa la propiedad `text` (que se une en orden con los textos de alrededor) en vez de `contentDescription`. Se aplicó en 15 lugares (Lista, Temporada, Detalle, Equivalencias, MapaPrecios, Gasolina, Mis precios, Mandado), incluido un caso que el revisor no vio: el subtotal de Mandado. |

## CORREGIR (hecho en v0.6.5)

**Detalle / semáforo**
- usab-1: "Deshacer" de "Lugar actualizado" **borraba el precio guardado** (`dropLast(1)`). Ahora `guardarPrecio` devuelve el id, `cambiarLugar(id, lugar)` corrige ese registro y Deshacer regresa el lugar anterior; Deshacer de "Guardado" borra por id (`borrarRegistro`). Si el registro ya se había borrado en Mis precios, se guarda uno nuevo en lugar de borrar otro.
- usab-3: el veredicto dice los pesos de más en la unidad elegida: "Te cobran $12 de más por medio kilo (23% arriba de lo justo)".
- usab-4: "Revisa el número" muestra lo escrito tal cual ($450, no $450.00); botón principal "Corregir precio" (borra y enfoca el campo), "Sí, es correcto" pasa a texto secundario; con 0 dice "Escribe un precio mayor a cero".
- a11y-8: las líneas "Por ½ kg, lo justo es…" se leen "por medio kilo".
- a11y-4: con letra grande la barra superior muestra solo el producto (las dos líneas se recortaban).
- a11y-3: "Guardado en Mis precios · Ver mis precios" en FlowRow.
- ux-7 (parte): si ya anotaste ese producto, se ve "La última vez anotaste $130/kg, el lun 21 dic, en Tianguis".
- ui-7: el aviso de notificaciones usa el mismo recuadro que Ajustes.
- ui-9/10: el precio de la central más barata va en verde y negrita; se quitó el subrayado de "¿Cómo se calcula?".

**Gasolina**
- a11y-2, ux-6, ui-2: en el mapa, los filtros se pliegan en una sola fila ("Magna · 5 km ⌄" + "Usar mi ubicación"); el mapa gana casi un tercio de pantalla.
- ux-2: si Android ya no vuelve a pedir el permiso de ubicación, el botón dice "Permitir ubicación (ajustes)" y abre los ajustes de la app (antes no pasaba nada).
- usab-10: arreglado el texto repetido "la más barata · la más barata cerca" en empates; una favorita fuera del radio ya no se llama "cerca".
- usab-10, ux-11, a11y-7: barra de progreso en el mapa al recargar; al terminar una recarga manual, aviso "Precios de gasolina al día." o el error con "Reintentar".
- usab-6: sin ubicación, la tarjeta dice "a 4.1 km de la central de Toluca".
- a11y-7: el cambio de orden se anuncia; la tarjeta del mapa anuncia nombre, distancia y precio.
- ui-5: "Usar mi ubicación" es un botón (no un chip parecido a los filtros).
- a11y-3, ui-8: encabezado "Cerca de la central" y botón de orden en FlowRow, alineados.
- a11y-10: en el mapa, el borde de "elegida" gana al de "favorita"; en la leyenda, "Favorita" es un aro más grande.

**Precios (lista)**
- ux-9: al filtrar por categoría se siguen viendo la central y la fecha (solo se ocultan al escribir).
- usab-7: al buscar se oculta la pista de "Hasta"; en la portada ya no se repite.
- ux-8: búsqueda sin resultados en una categoría: también "Borrar la búsqueda y ver frutas".
- ux-11: si "Actualizar precios" falla, el error sale abajo con "Reintentar" (arriba no se veía con la lista desplazada).
- ui-1: la cifra del precio con el color del texto principal (salía gris).
- a11y-8: "por kilo" en vez de "por kg" en el pie; la pista se lee sin "(sem.)".

**Mis precios**
- usab-2: cada fila y el resumen comparan contra **lo justo** ("Lo justo era hasta $106 el kilo · 23% arriba de lo justo · mayoreo $70.41"); con un solo precio no dice "en promedio".
- a11y-8: el diálogo de borrar dice "el kilo".

**Ajustes**
- usab-5, ux-4: sin permiso, los avisos encendidos dicen "En pausa hasta que permitas las notificaciones"; sin productos elegidos se dice cómo elegirlos.
- usab-12: "Como el teléfono" en vez de "Sistema"; "Productos con aviso de bajada" en vez de "Productos que sigues".

**Mandado**
- usab-8: si la cantidad no es 1 kg, también el precio por kilo bajo el subtotal; "Cambiar a kilos (unos 200 g)" / "Cambiar a piezas" subrayado para que se vea tocable.
- a11y-5: borde de "Compartir" y "Guardar lista" con más opacidad.

**Comunes y otros**
- a11y-5: bordes de chips y botones con contorno en `outline` (contraste ≥ 3:1).
- a11y-6: `EstadoVacio` se puede desplazar con letra grande (sin desplazamiento propio dentro de listas).
- a11y-3, ui-8: en el mapa del país, el nivel ("Mucho más caro") va bajo el nombre y la palomita a la izquierda con su lugar reservado (precios alineados).
- ui-3 (parte): la descripción hablada de "sin datos" ya no dice "blanco".
- a11y-11: "Toca una barra o usa las flechas para ver cada mes".
- ui-4 (parte): el anuncio usa `surfaceContainerHigh` y más aire arriba del rótulo.
- ui-9: motivo y nota de "Está caro, mejor cambia" en color secundario.
- ui-11, usab-12: porcentajes sin espacio ("9%") en todas partes.
- usab-11: tocar la central actual solo cierra la pantalla (no vuelve a descargar).

## REBATIR

- **ux-1, ui-6 (la portada entierra "Todos los productos"; quitar `minLines = 2`)**: la portada con secciones fue una decisión de la ronda 2; el buscador fijo y los chips llevan directo a la lista. `minLines = 2` alinea los precios entre tarjetas vecinas del carrusel. Sí se quitó la explicación repetida.
- **ux-7 (Mis precios fuera del menú)**: decisión de la ronda 2 (se queda en el menú); se mitigó mostrando el último precio anotado en Detalle.
- **ux-10 (pila de navegación, orden de tarjetas en Detalle)**: "Ver mandado" cambia de pestaña, y las pestañas tienen su propia pila. La tarjeta de alternativas sube solo cuando el producto está caro, a propósito.
- **ux-12 (hoja inferior para "Ver todos los estados")**: la lista es la alternativa accesible al mapa; en una hoja inferior se pierde la relación con el mapa de arriba.
- **ui-3 (fondo de insignias en modo oscuro)**: `onSurfaceVariant` se eligió en la ronda 4 para que los emoji oscuros (🍆, 🫑) se distingan.
- **ui-4 (quitar el borde del anuncio)**: el borde separa el banner blanco de AdMob del contenido (ya se rebatió en la ronda 4).
- **a11y-9 (ancho de tarjetas de carrusel al 200%)**: a 200% una tarjeta casi del ancho de la pantalla deja de ser carrusel; con letra grande el nombre ya va en 3 líneas y la lista completa está abajo.
- **usab-9 ("SNIIM"/"CNE" en encabezados; "sem.")**: ya dice "Precios oficiales de mayoreo (SNIIM)"; la sigla va entre paréntesis después del texto claro. "sem." se adoptó en la ronda 4 por espacio y la pista lo explica ("su cambio en la semana").
- **ui-11 (peso del título de barra; `Titulo` de Ajustes)**: "¿A cómo?" en negrita es la marca; el resto son títulos de pantalla.
- **usab-12 ("Datos abiertos", "venta al menudeo")**: son nombres de las fuentes oficiales y de su atribución.
- **usab-11 (Deshacer al cambiar de central)**: se volvió a la central actual sin recargar; cambiar otra vez es un toque desde la tarjeta de central.

## Corregidos en un segundo paso (también v0.6.5)

Al revisar el informe se vio que estos hallazgos no estaban corregidos ni rebatidos:

- ux-5 (b): "Agregar productos" en Mandado abre Precios con la búsqueda vacía y el teclado listo.
- ux-5 (c): al guardar una lista otra vez, se propone el nombre de la última lista usada (para reemplazarla).
- ux-4 (2.ª parte): en Detalle, si el producto tiene aviso pero "Avisarme cuando bajen" está apagado en Ajustes, se dice y hay un botón "Encender avisos".
- a11y-7 (d): al buscar centrales, TalkBack dice cuántas hay; "Más cercanos a ti" se anuncia al ordenar por ubicación.
- ux-2 (Elegir central): mismo arreglo del permiso de ubicación bloqueado que en Gasolina.
- usab-12: "Enviar" en Mis precios lleva icono de sobre y se lee "Enviar mis precios por correo"; la explicación dice que se abre el correo.
- ui-10 (b): icono de enlace de 24 dp y separado del texto.
- ui-8 (c): divisor de Elegir central con el mismo margen de 16 dp que las demás listas (Precios no usa divisores: son filas de lista con su propio espacio).
- ui-11 (c): los encabezados de Ajustes con el mismo espacio que `EncabezadoSeccion`.
- ui-10 (c): en Mandado, el nombre se alinea arriba con el selector de cantidad.

## Ideas que se hicieron después (v0.6.5)

- ux-3: en el mapa de Gasolina, al moverlo lejos del centro aparece "Buscar en esta zona"; la lista y el mapa
  buscan alrededor de ese punto ("En la zona que elegiste en el mapa") y hay "Volver a la central de …". Desde
  la lista, "Buscar en otra zona (en el mapa)" lleva al mapa.
- ux-5 (a): las tarjetas de "Barato esta semana" y "De temporada" tienen su botón de carrito (con palomita si
  ya está en el mandado y aviso con "Deshacer"). Para TalkBack, la tarjeta y el carrito son elementos aparte.
- Ajustes al probarlas: "Volver a la central de …" pasó de la fila de filtros (bajaba a otra línea y achicaba
  el mapa) a un botón sobre el mapa, bajo "Buscar en esta zona". El aviso del carrito dura unos 4 s en vez de
  10 s para no tapar las tarjetas de abajo (el mismo botón deshace; con TalkBack Android alarga el aviso).

### Funciones nuevas (0.6.6)

- Avisos de gasolina: si el litro baja 25 ¢ o más en una gasolinera favorita (contra el último precio avisado o
  el más alto visto desde entonces), llega una notificación que abre Gasolina. Interruptor en Ajustes > Avisos.
  La app recuerda el combustible elegido (Magna, Premium o Diésel) y lo usa para los avisos.
- Mandado para compartir: cada producto lleva "hasta $X/kg" además del estimado, y una línea para quien va a
  comprar ("Si te piden más del 'hasta' por kilo, está caro"). El botón Compartir tiene icono.
- Widget "Precios de hoy" (3×2, se puede agrandar): 3 productos (favoritos, con aviso, del mandado o los más
  baratos) con lo justo por kilo y la flecha de la semana; tocar un renglón abre ese producto. Colores para
  modo claro y oscuro; TalkBack lee cada renglón completo ("Ajo Morado, hasta 135 pesos el kilo, bajó 5% esta
  semana"). Se actualiza al abrir la app, al cambiar favoritos o mandado, con la revisión de cada 12 h y al
  actualizar la app.
- De paso: al abrir Gasolina en frío ya no aparece "Sin precios de gasolina" mientras se lee la copia guardada.

## DECIDIR

Ninguno.

## Estado final de la metodología

Cinco rondas, ninguna limpia (la metodología pedía dos limpias seguidas, con máximo 5). Los Blocker de todas las
rondas están corregidos. En cada ronda los hallazgos fueron más finos, y en la 5 casi todo fue Major de pulido
(letra grande, mensajes, consistencia).
