# Informe consolidado — ronda 4 (v0.6.3)

Revisores: UI visual, UX y flujos, accesibilidad, usabilidad (Gemini, `agy`, modo plan, esfuerzo alto).
Resultado: **0 Blocker**, 38 Major y 8 Nit (con duplicados entre revisores). La ronda **no es limpia**.
Cada hallazgo se comprobó contra el código. Correcciones en v0.6.4 (versionCode 15); capturas en `capturas/ronda5/`.

## CORREGIR (hecho en v0.6.4)

### Gasolina
1. **"Ir" y "Activar notificaciones" sin contraste de contorno.** Eran tonales sobre primaryContainer y errorContainer (acc 3, ui 1).
   - "Ir" de la tarjeta resumen ahora es `Button` relleno.
   - El aviso de Ajustes usa `Button` sobre una nota secondaryContainer.
2. **Punto de referencia engañoso sin ubicación** (usa 3, ux 4).
   - El encabezado dice "Cerca de la central" ("Cerca de ti" con ubicación).
   - Los errores de ubicación dicen "Medimos desde la central de abasto de X".
3. **Ubicación duplicada** (ui 9, ux 4). El icono de la barra solo aparece cuando ya se usa la ubicación; si no, queda el botón con texto.
4. **Recargar solo deslizando** (acc 6, ux 11). Icono "Actualizar precios" en la barra (lista y mapa).
5. **Live regions mal puestas** (acc 4).
   - La del resumen pasó al nodo con el texto; la de la tarjeta del mapa, al nombre.
   - En AvisoError, Aviso de Precios y la nota de Ajustes va en el texto.
6. **Sin pista de que el resumen se toca** (usa 12). "Ver en el mapa ›" en la tarjeta.
7. **Formato del precio** (ui 12, acc 5). Siempre "$22.89/L" a la vista, leído "el litro"; resumen y promedio hablados.
8. **Empates** (usa 12). Todas las empatadas en el precio mínimo dicen "la más barata".
9. **Quitar favorita sin deshacer** (usa 8). Snackbar "Quitaste X de tus gasolineras. Deshacer". En Detalle, quitar el favorito también ofrece "Deshacer".
10. **Mapa** (ui 4, acc 2, ui 11, ux 2).
    - El logo, la atribución y la cámara usan el alto real de la tarjeta (`onSizeChanged`), no 150/170 dp fijos.
    - Leyenda con `itemVerticalAlignment`.
    - Sin internet: mensaje "El mapa necesita internet…" con "Ver en lista".
11. **"Orden"** (acc 11, ui 10).
    - Se quitó ". Tocar para cambiar" y se añadió `onClickLabel` "cambiar orden".
    - Alineado al encabezado; icono Mapa/Lista de 18 dp.

### Selectores
12. **Botones segmentados que se recortan con letra grande e inconsistentes con los chips** (acc 2, ui 5, ui 8). Nuevo `SelectorUnico` (FilterChip con palomita, `Role.RadioButton`, `selectableGroup`, FlowRow) en:
    - Combustible
    - Modo de Ajustes
    - Por estado/Por central
    - Unidad del semáforo
    - Periodo de la gráfica

### Precios
13. **Placeholder cortado** (acc 7, ui 5). "Buscar: jitomate, limón…" con elipsis.
14. **"hasta" explicado tarde; dos porcentajes distintos** (usa 6, ux 3).
    - La explicación va bajo la tarjeta de la central.
    - Al buscar queda una pista breve.
    - El cambio semanal de cada fila lleva "sem.".
15. **Datos viejos invisibles fuera de la portada** (usa 7). El aviso sale también al buscar o filtrar y en la tarjeta principal del Detalle.
16. **Filtros ocultos a la derecha** (ux 9). Degradado en el borde mientras `canScrollForward`.
17. **Letra grande en filas** (acc 1). Desde 1.3× se apila el precio:
    - En la fila de producto va bajo el nombre.
    - En "mejor cambia", bajo el nombre.
    - El selector de cantidad de Mandado y de "En tu mandado" baja de línea.
18. **Carruseles con letra grande** (acc 7). `escalaTarjeta` llega a 1.6 y el nombre a 3 líneas.
19. **Snackbar sin cantidad** (usa 11). "Agregaste 1 kg / 250 g / 1 pieza de …".

### Detalle
20. **Precio por fracción solo después de escribir** (usa 5, ux 6).
    - Al elegir ½ kg, ¼ kg o pieza aparece "Por ½ kg, lo justo es hasta $53" antes de teclear.
    - El veredicto y esa línea suben juntos sobre el teclado.
21. **"Revisa el número"** (usa 4, ui 7).
    - Dice lo escrito y la unidad, y sugiere revisar la unidad.
    - "Sí, es correcto" es `OutlinedButton`.
    - Umbral `muyAlto` de >300 % a >200 % (355 por 35.50 ya se detecta).
22. **Duplicado al cambiar "¿Dónde?" después de guardar** (usa 4). "Guardar con este lugar" reemplaza el registro (deshace el anterior y guarda).
23. **Confirmación y botón del mismo color** (ui 7). "Guardado en Mis precios" en onSurfaceVariant.
24. **Filas de alternativas sin indicio de que se tocan** (ux 8, ui 7). Flecha › en `FilaAlternativa`.
25. **Redacción** (usa 10).
    - "68% arriba de lo normal"; "hoy está 68% arriba de lo normal".
    - "Se vendió entre $X y $Y" en vez de "rango".
    - "ordenar las centrales"; "En centrales cercanas"; "Mayoreo en el país".
26. **Precios sin nombre hablado** (acc 5). Función común `hablado()` (/kg → el kilo, /L → el litro, ½ kg → medio kilo, g → gramos) en:
    - Precio principal y mayoreo fusionado
    - Sufijo y chips
    - Temporada, mapa, gráfica y cantidades del mandado
27. **"Más datos"** (acc 11). `heading()` y titleMedium.
28. **Cercanos** (ui 12). Espacio antes del precio; la más barata en verde y negritas.

### Mandado
29. **El total no cuadraba con las filas** (usa 9).
    - `totalEstimado` suma los subtotales redondeados.
    - "≈" cambió a "hasta"/"unos"; "Vas a gastar hasta".
30. **Dos live regions a la vez** (acc 4).
    - Se quitó la del total.
    - La fila ya no se fusiona con el selector: solo el producto abre el detalle.
31. **Sin pista de que la fila se toca** (ux 8). La línea "Toca un producto para revisar su precio en el puesto". La flecha se probó y se quitó: apretaba el nombre.

### Ajustes y Mis precios
32. **Interruptores falseados sin permiso; recuadro rojo** (usa 1, ux 5).
    - Los interruptores muestran la preferencia real y se apagan sin pedir permiso.
    - El aviso es una nota neutra con botón.
33. **Ajustes útiles enterrados; sin acceso a la central** (ux 10). Orden: Plus, "Tu central de abasto" (Cambiar), Avisos, Modo, Color.
34. **`selectableGroup` con roles mezclados** (acc 10). El grupo de color solo es `selectableGroup` con Plus.
35. **"(normal en el puesto)" fijo** (usa 2). Ahora depende del resultado: dentro de / arriba de lo normal.
36. **Precio en trailing partía líneas; título largo** (ui 12, ui 5).
    - El precio va bajo el nombre.
    - El botón superior dice "Enviar" y se lee "Enviar mis precios".

### Comunes
37. **TituloTarjeta menor que el cuerpo** (ui 3). Pasó a titleMedium.
38. **Insignias oscuras sobre gris oscuro** (ui 6). En modo oscuro el fondo por defecto es claro y opaco (onSurfaceVariant).
39. **Enlace del SNIIM de ~16 dp** (acc 9). `FuenteSniim` usa `FilaEnlace` de 56 dp.
40. **Mapa nacional: la fila elegida solo se distinguía por el color** (acc 8). Borde onSecondaryContainer, palomita y `Role.RadioButton`.
41. **Ejes de la gráfica leídos sueltos** (acc 10). Ocultos a TalkBack; el resumen del Canvas incluye el rango de fechas.
42. **Elegir mercado** (ux 1, acc 10).
    - `imePadding`.
    - Al escribir se ocultan la presentación, la explicación y el botón; el buscador tiene clave fija y conserva el foco.
    - La central actual no se repite en la lista.
    - `selectableGroup`.
43. **Temporada** (acc 7, acc 12, ui 11).
    - Punto "sin datos" en outline de 3 dp.
    - La línea base se dibuja antes que el marco.
    - Las iniciales del eje crecen solo hasta 1.3×.
44. **Anuncio pegado a las pestañas** (ui 2). Margen inferior de 12 dp y rótulo con aire.
45. **Emojis engañosos** (usa 12). Tomate verde 🟢, calabaza 🎃, caña 🎋.

## REBATIR

* **Colapsar la barra superior o los filtros al desplazar en Precios** (ui 4). El buscador fijo fue una decisión de la persona usuaria en la ronda 2.
* **Botones segmentados para las selecciones excluyentes** (ui 8). Choca con acc 2. Se unificó al revés: chips que pasan de línea, ya usados en el semáforo y la gráfica.
* **Abreviar el periodo a "1M/3M/6M/1A"** (ui 8). Menos claro para el público; que "1 año" baje de línea es intencional y quedó documentado.
* **Fondo blanco del banner en modo oscuro** (ui 2). Lo dibuja AdMob; la app no lo controla.
* **Mover "Mis precios" a la barra o plegar "Guardar" tras "Anotar este precio"** (ux 7). En la ronda 2 se decidió dejar Mis precios en el menú. Plegar el guardado agrega un toque en el puesto.
* **Quitar favoritos desde la lista de Precios** (ux 11). Se quitan desde el Detalle (con "Deshacer"). Otro control en cada fila aumenta los toques accidentales.
* **Anunciar el cambio de orden** (acc 4). El botón tiene el foco al tocarse y TalkBack lee su nueva etiqueta ("Ordenadas: más cercanas primero").
* **Marcar la central en el mapa de gasolina** (usa 3). El texto y los encabezados ya dicen desde dónde se mide. Se deja para después.
* **Agrupar visualmente las tarjetas de "Más datos"** (ui 11, Nit). La animación y el desplazamiento al abrir ya marcan el bloque.
* **Divisores distintos entre pantallas** (ui 10, Nit). Cada lista usa el divisor de su componente; sin impacto en el uso.

## DECIDIR

Ninguno.
