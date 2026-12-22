# ¿A cómo? — Documento para revisión de UI, UX, accesibilidad y usabilidad

Versión de la app revisada: 0.6.4 (versionCode 15); después de la ronda 5 la app pasó a 0.6.5 (versionCode 16), con las correcciones de `informes/informe_consolidado_ronda5.md`, y luego a 0.6.6 (versionCode 17) con avisos de gasolina, mandado para compartir con precios justos y widget (las capturas siguen siendo de 0.6.4). Android, Kotlin + Jetpack Compose, Material 3 Expressive.
Capturas: `diseno/revision_ux/capturas/ronda5/` (720×1600 de un teléfono de 1080×2400; el emulador usa reloj de
12 h). Código de la interfaz:
`android/app/src/main/java/mx/acomo/app/ui/` y `android/app/src/main/java/mx/acomo/app/MainActivity.kt`.
Nota del emulador: el mapa de gasolina (MapLibre) no dibuja texto en el emulador (ni nombres de calles ni las
etiquetas de precio sobre los puntos); en un teléfono real sí aparecen. No reportar eso como hallazgo.

## 1. Propósito

App gratuita (con anuncios; "Plus" de pago único los quita y da temas de color) para que una persona en México sepa
si le están cobrando de más por frutas, verduras, chiles, huevo y pollo en el mercado o tianguis, comparando con los
precios de mayoreo que publica el gobierno (SNIIM, semanal) en ~42 centrales de abasto. También muestra las
gasolineras más baratas cerca (datos diarios de la Comisión Nacional de Energía).

## 2. Personas usuarias y contexto de uso

* Público general de México, 16 años en adelante; muchas personas de 40–70 años que hacen el mandado.
* Alfabetización digital variable; español coloquial de México ("mandado", "tianguis", "jitomate").
* Teléfonos Android de gama baja y media (pantallas de 5.5–6.7", Android 8+), a veces con letra grande del sistema.
* Uso **en el mercado**: de pie, con una mano (la otra con bolsas), a pleno sol, con señal mala; consultas cortas
  ("¿a cuánto está el jitomate?", "¿me están cobrando de más?").
* Uso **en casa**: planear el mandado, ver qué está barato o de temporada, comparar gasolineras.

## 3. Navegación

Barra de navegación inferior con tres pestañas: **Precios** (lista, pantalla principal), **Mandado** (con contador) y
**Gasolina**. Detalle de producto, Ajustes, Mis precios y Elegir mercado se abren encima (sin barra inferior) y se
cierran con la flecha "Volver" o el botón atrás del sistema. Ajustes (engrane) y un menú "Más opciones" (Mis precios,
Actualizar precios) están en la barra superior de Precios. Las confirmaciones y "Deshacer" usan Snackbar. La primera
vez se muestra una bienvenida que pide elegir mercado.

## 4. Pantallas

### 4.1 Bienvenida / Elegir mercado — `01_bienvenida.png`, `24_cambiar_central.png`
Primer uso: título "Bienvenida", logo, "¿A cómo?" y una frase de qué hace la app; sección "¿Dónde compras?" que
explica para qué sirve elegir central; botón principal de ancho completo "Usar mi ubicación" con aviso de privacidad;
buscador común de la app (cápsula con borde); lista agrupada por estado (o por distancia si se usó la ubicación: la
lista se desplaza a "Más cercanos a ti") con "Datos al <fecha>". Desde "Cambiar" se titula "¿Dónde compras?", tiene
"Volver" y muestra arriba "Tu central actual" (que ya no se repite en la lista por estado). Al escribir en el
buscador se ocultan la presentación, la explicación y el botón (el buscador sube y conserva el foco; los resultados caben
sobre el teclado). Sin conexión: presentación y estado vacío con "Reintentar".

### 4.2 Precios (lista principal) — `02_lista_arriba.png`, `03_lista_productos.png`, `04_busqueda_deshacer.png`
Barra superior con logo, "¿A cómo?", Ajustes y menú. **Buscador y filtros fijos** arriba (no se van al desplazar).
Tarjeta del mercado con "Cambiar"; "Precios oficiales de mayoreo (SNIIM) del …" y, desde arriba, qué es "hasta"
(lo justo en el puesto) y qué es el mayoreo; si hay más filtros a la derecha, el borde de la fila se desvanece; secciones horizontales "Mis
favoritos", "Barato esta semana", "De temporada en <mes>", "Está caro, mejor cambia" (solo sin búsqueda ni filtro).
Lista de productos: la cifra principal ahora es el **precio justo en el puesto, "hasta $X/kg"**; debajo, en pequeño,
"mayoreo $Y" y el cambio semanal (▲/▼ con color y "sem."). Con letra grande el precio pasa debajo del nombre. Botón de
carrito para agregar al mandado ("Agregaste 1 kg de …"; cambia a palomita; tocar la palomita lo quita), ambos con Snackbar "Deshacer" que
aparece sobre el teclado y restaura la cantidad que había. **Al buscar o filtrar**, se ocultan la tarjeta de la central,
la fecha (queda una pista breve de "hasta"; si los datos son viejos, el aviso sí se ve); al empezar a escribir se busca en "Todos"; si hay un filtro y
no hay resultados: "No encontramos X en frutas" + "Buscar X en todos". "Actualizar precios" confirma "Precios al día".
Banner de anuncio rotulado "Anuncio" encima de la barra inferior, con más separación de las pestañas.

### 4.3 Detalle de producto — `05_detalle_arriba.png` … `14_detalle_cercanos.png`
Barra con "Volver", nombre, mercado y estrella de favorito. Orden:
1. Tarjeta principal: "En mercado o tianguis, un precio justo es **hasta $X/kg**" + "¿Cómo se calcula?" (diálogo);
   mayoreo de la semana y cambio semanal. Si la central lleva días sin publicar, un aviso aquí mismo.
2. **"¿Cuánto te cobran?"**: chips "Por kilo / Por ½ kg / Por ¼ kg" (y "Por pieza" en productos por pieza); campo
   con $ y la unidad; al elegir ½ kg, ¼ kg o pieza, antes de escribir ya dice "Por ½ kg, lo justo es hasta $53";
   "Equivale a $X el kilo"; resultado verde/amarillo/rojo con texto ("Buen precio", "Muy barato", "Un
   poco caro", "Caro") anunciado por TalkBack, que se desplaza para verse sobre el teclado; debajo, lo justo en la
   unidad elegida ("Por ½ kg, lo justo es hasta $53"). Si el número parece mal escrito, en lugar del semáforo sale
   "Revisa el número" con lo que se escribió y en qué unidad ("Escribiste $450 por medio kilo (son $900 el kilo)…")
   y el botón con borde "Sí, es correcto" (umbral: más de 3 veces lo justo, o menos del 30 % del mayoreo).
   "¿Dónde? (opcional)" con botón para borrar y "Guardar en Mis precios" (Snackbar con Deshacer; "Ver mis precios");
   si después de guardar solo se cambia el lugar, el botón dice "Guardar con este lugar" y corrige ese registro (no lo
   duplica). Si ya hay precios guardados: "Ver mis precios anotados". Quitar el favorito ofrece "Deshacer".
3. "En tu mandado" (selector −/cantidad/+ o "Agregar al mandado") + "Avisarme cuando baje" (si faltan permisos de
   notificación, botón "Activar notificaciones"). Con letra grande, el selector de cantidad baja a su propia línea.
4. "También te sirve" / "Está caro, mejor cambia" (esta última sube arriba del mandado cuando aplica): "X está 68%
   arriba de lo normal"; las filas llevan flecha ›.
5. Sección plegable **"Más datos"** (cerrada; al abrir se desplaza a su inicio): "Mayoreo esta semana" ("Se vendió
   entre $X y $Y el kilo", lo normal de 8 semanas), "Mayoreo: ¿cómo ha cambiado?" con chips de periodo y flechas,
   temporada (barras tocables), mapa "Mayoreo en el país" (por estado o central; la fila elegida de la lista lleva
   borde y palomita) y "En centrales cercanas" (mayoreo por kilo; la más barata resaltada). Pie con la fuente y el
   enlace del SNIIM como fila tocable de 56 dp (igual en Precios y Elegir mercado).

### 4.4 Mi mandado — `15_mandado.png`
"Vas a gastar hasta $X" (la suma exacta de los subtotales que se ven), total de mayoreo, "Con precios de <ciudad> del <fecha>", "Compartir" y "Guardar lista"; listas guardadas con "Usar la lista X" y
borrar; la línea "Toca un producto para revisar su precio en el puesto"; filas con emoji, nombre, subtotal ("hasta $X") y selector −/cantidad/+ de 48 dp (papelera al mínimo; "Deshacer");
ajo y chiles empiezan en 250 g; con letra grande el selector baja de línea; "Agregar productos"; "Vaciar" arriba (con confirmación). Estado vacío con botón.

### 4.5 Ajustes — `17_ajustes.png`, `18_ajustes_avisos.png`, `19_ajustes_fuentes.png`
Orden: tarjeta de Plus; "Tu central de abasto" (con "Cambiar"); avisos; modo (chips Sistema/Claro/Oscuro); colores
como opciones de radio (los de Plus con candado, tocables para ver Plus). Avisos: si el teléfono no permite
notificaciones, una nota (no un error) "Para que te lleguen estos avisos, permite las notificaciones…" con el botón
"Activar notificaciones"; los interruptores muestran lo que la persona eligió y se pueden apagar sin dar permiso; productos seguidos tocables (abren el
producto) con "Quitar"; "Pruebas" solo en la versión de desarrollo (las capturas son de esa versión); fuentes
oficiales como filas con enlace externo; renuncia de responsabilidad; versión.

### 4.6 Gasolina — `20_gasolina_lista.png`, `21_gasolina_lista_abajo.png`, `22_gasolina_mapa.png`, `23_gasolina_mapa_tarjeta.png`
Barra superior: "Actualizar precios" (icono) y "Mapa"/"Lista"; el icono de ubicación solo aparece cuando ya se usa
la ubicación (para actualizarla). Chips Magna/Premium/Diésel y 3/5/10 km; una línea "Cerca de la central de abasto de <ciudad> · precios oficiales (CNE) <cuándo>" y, si no se usa
la ubicación real, un botón "Usar mi ubicación" (si falla, el aviso dice que se mide desde la central). Deslizar
hacia abajo también vuelve a descargar. Lista: resumen con "Ir" (botón relleno) y "Ver en el mapa ›"; "Mis
gasolineras"; "Cerca de la central" (o "Cerca de ti" con ubicación) con "Orden: más baratas/más cercanas", la línea
"Toca una gasolinera para verla en el mapa", filas con estrella, nombre, distancia, precio ("$22.89/L", leído "el litro") y "Ir"; las empatadas en el precio
más bajo dicen todas "la más barata"; quitar una favorita ofrece "Deshacer"; pie con enlaces
como filas. Mapa: **sin anuncio**, puntos coloreados por nivel de precio (favoritas más grandes y con borde dorado),
leyenda, acercar/alejar/centrar (neutros), tarjeta elevada de la elegida (nombre y cerrar arriba, diferencia contra la
más barata, precio grande e "Ir"; el logo y la cámara se ajustan a su alto real); sin internet, el mapa dice que lo
necesita y ofrece "Ver en lista"; la cámara se mueve para que la elegida quede arriba de la tarjeta; atrás cierra la
tarjeta y luego vuelve a la lista. Sin datos: un solo estado vacío con "Reintentar".

### 4.7 Mis precios — `16_mis_precios.png`
Resumen ("X de N fueron precios justos. En promedio, Y % más que el mayoreo (dentro de / arriba de lo normal en el
puesto)", según lo que pasó) y explicación de **"Enviar"** (arriba): abre el correo para mandar los precios a la app
(ayudan a ajustar el semáforo); filas tocables con el precio bajo el nombre, veredicto, fecha, lugar, mayoreo (y la
ciudad si fue otra central) y borrar a la derecha.

### 4.8 Modo oscuro y letra grande — `25_oscuro_lista.png`, `26_oscuro_detalle.png`, `27_oscuro_gasolina.png`, `28_texto_grande_lista.png` … `31_texto_grande_detalle_abajo.png` (letra del sistema al 130 %)

## 5. Decisiones de diseño que queremos validar

* Barra inferior de 3 pestañas con el anuncio encima (no en el mapa de gasolina). El banner es de AdMob: su fondo
  blanco en modo oscuro no lo controla la app.
* Lista: el precio justo en el puesto como cifra principal y el mayoreo como dato secundario.
* Buscador y filtros fijos arriba de la lista.
* "Mis precios" y "Actualizar precios" en el menú de Precios (además de "Ver mis precios anotados" en el semáforo):
  "Actualizar precios" es la alternativa accesible a deslizar para actualizar.
* En Gasolina los controles (combustible, radio) se desplazan con la lista para dejar más gasolineras a la vista.
* Selección de una opción entre pocas (combustible, radio, modo, unidad, periodo, estado/central): siempre chips con
  palomita que pasan de línea con letra grande (no botones segmentados que se recortan). Que "1 año" baje a una segunda
  línea es intencional: preferimos eso a abreviar ("1A") o recortar.
* Detalle: decisión de compra arriba y el análisis ("Más datos") plegado.
* Semáforo con color **y** texto; escala divergente azul–rojo (pensada para daltonismo) con leyenda.
* Snackbar con "Deshacer" para acciones destructivas y de guardado.
* Iconos vectoriales con nombre accesible; los emoji solo decoran (TalkBack no los lee).

## 6. Lo que pedimos a la revisión

Hallazgos concretos (pantalla y, si aplica, archivo/línea) sobre interfaz visual, flujos y arquitectura de
información, accesibilidad (TalkBack, contraste, tamaño de toque, escalado de texto, color) y usabilidad para estas
personas usuarias en su contexto real, con recomendaciones accionables y su severidad.
