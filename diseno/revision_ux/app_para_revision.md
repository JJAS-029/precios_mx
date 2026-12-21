# ¿A cómo? — Documento para revisión de UI, UX, accesibilidad y usabilidad

Versión de la app revisada: 0.6.3 (versionCode 14), Android, Kotlin + Jetpack Compose, Material 3 Expressive.
Capturas: `diseno/revision_ux/capturas/ronda4/` (720×1600 de un teléfono de 1080×2400; el emulador usa reloj de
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
"Volver" y muestra arriba "Tu central actual". Sin conexión: presentación y estado vacío con "Reintentar".

### 4.2 Precios (lista principal) — `02_lista_arriba.png`, `03_lista_productos.png`, `04_busqueda_deshacer.png`
Barra superior con logo, "¿A cómo?", Ajustes y menú. **Buscador y filtros fijos** arriba (no se van al desplazar).
Tarjeta del mercado con "Cambiar"; "Precios oficiales de mayoreo (SNIIM) del …"; secciones horizontales "Mis
favoritos", "Barato esta semana", "De temporada en <mes>", "Está caro, mejor cambia" (solo sin búsqueda ni filtro).
Lista de productos: la cifra principal ahora es el **precio justo en el puesto, "hasta $X/kg"**; debajo, en pequeño,
"mayoreo $Y" y el cambio semanal (▲/▼ con color). Una línea explica qué es "hasta" y qué es el mayoreo. Botón de
carrito para agregar al mandado (cambia a palomita; tocar la palomita lo quita), ambos con Snackbar "Deshacer" que
aparece sobre el teclado y restaura la cantidad que había. **Al buscar o filtrar**, se ocultan la tarjeta de la central,
la fecha y la explicación (los resultados van primero); al empezar a escribir se busca en "Todos"; si hay un filtro y
no hay resultados: "No encontramos X en frutas" + "Buscar X en todos". "Actualizar precios" confirma "Precios al día".
Banner de anuncio rotulado "Anuncio" encima de la barra inferior.

### 4.3 Detalle de producto — `05_detalle_arriba.png` … `14_detalle_cercanos.png`
Barra con "Volver", nombre, mercado y estrella de favorito. Orden:
1. Tarjeta principal: "En mercado o tianguis, un precio justo es **hasta $X/kg**" + "¿Cómo se calcula?" (diálogo);
   mayoreo de la semana y cambio semanal.
2. **"¿Cuánto te cobran?"**: chips "Por kilo / Por ½ kg / Por ¼ kg" (y "Por pieza" en productos por pieza); campo
   con $ y la unidad; "Equivale a $X/kg"; resultado verde/amarillo/rojo con texto ("Buen precio", "Muy barato", "Un
   poco caro", "Caro") anunciado por TalkBack, que se desplaza para verse sobre el teclado; debajo, lo justo en la
   unidad elegida ("Por ½ kg, lo justo es hasta $53"). Si el número parece mal escrito, en lugar del semáforo sale
   "Revisa el número" con el caso y "Sí, es correcto". "¿Dónde? (opcional)" con botón para borrar y "Guardar en Mis
   precios" (Snackbar con Deshacer; "Ver mis precios"). Si ya hay precios guardados: "Ver mis precios anotados".
3. "En tu mandado" (selector −/cantidad/+ o "Agregar al mandado") + "Avisarme cuando baje" (si faltan permisos de
   notificación, botón "Activar notificaciones").
4. "También te sirve" / "Está caro, mejor cambia" (esta última sube arriba del mandado cuando aplica).
5. Sección plegable **"Más datos"** (cerrada; al abrir se desplaza a su inicio): "Mayoreo esta semana" ("Se vendió
   entre $X y $Y el kilo", lo normal de 8 semanas), "Mayoreo: ¿cómo ha cambiado?" con chips de periodo y flechas,
   temporada (barras tocables), mapa "En el país" (por estado o central, lista, leyenda) y "En mercados cercanos"
   (mayoreo por kilo). Pie con la fuente enlazada.

### 4.4 Mi mandado — `15_mandado.png`
Total estimado grande, total de mayoreo, "Con precios de <ciudad> del <fecha>", "Compartir" y "Guardar lista"; listas guardadas con "Usar la lista X" y
borrar; filas con emoji, nombre, subtotal ("≈ $X") y selector −/cantidad/+ de 48 dp (papelera al mínimo; "Deshacer");
ajo y chiles empiezan en 250 g; "Agregar productos"; "Vaciar" arriba (con confirmación). Estado vacío con botón.

### 4.5 Ajustes — `17_ajustes.png`, `18_ajustes_avisos.png`, `19_ajustes_fuentes.png`
Tarjeta de Plus; modo Sistema/Claro/Oscuro; colores como opciones de radio (los de Plus con candado, tocables para ver
Plus); avisos: si el teléfono no permite notificaciones, primero un recuadro "Los avisos están en pausa" con
"Activar notificaciones" y los interruptores no se muestran encendidos; productos seguidos tocables (abren el
producto) con "Quitar"; "Pruebas" solo en la versión de desarrollo (las capturas son de esa versión); fuentes
oficiales como filas con enlace externo; renuncia de responsabilidad; versión.

### 4.6 Gasolina — `20_gasolina_lista.png`, `21_gasolina_lista_abajo.png`, `22_gasolina_mapa.png`, `23_gasolina_mapa_tarjeta.png`
Compactada: la ubicación es un icono en la barra superior (junto a "Mapa"/"Lista"); Magna/Premium/Diésel; radio
3/5/10 km; una línea "Cerca de la central de abasto de <ciudad> · precios oficiales (CNE) <cuándo>" y, si no se usa
la ubicación real, un botón "Usar mi ubicación". Deslizar hacia abajo vuelve a descargar. Lista: resumen tocable (lo
muestra en el mapa) con "Ir", "Mis gasolineras", "Cerca de aquí" con "Orden: más baratas/más cercanas", la línea
"Toca una gasolinera para verla en el mapa", filas con estrella, nombre, distancia, precio y "Ir"; pie con enlaces
como filas. Mapa: **sin anuncio**, puntos coloreados por nivel de precio (favoritas más grandes y con borde dorado),
leyenda, acercar/alejar/centrar (neutros), tarjeta elevada de la elegida (nombre y cerrar arriba, diferencia contra la
más barata, precio grande e "Ir"); la cámara se mueve para que la elegida quede arriba de la tarjeta; atrás cierra la
tarjeta y luego vuelve a la lista. Sin datos: un solo estado vacío con "Reintentar".

### 4.7 Mis precios — `16_mis_precios.png`
Resumen ("X de N fueron precios justos. En promedio, Y % más que el mayoreo (normal en el puesto)") y explicación de
**"Enviar mis precios"**: abre el correo para mandar los precios a la app (ayudan a ajustar el semáforo); filas
tocables con veredicto, fecha, lugar, mayoreo (y la ciudad si fue otra central), precio y borrar en la misma fila.

### 4.8 Modo oscuro y letra grande — `25_oscuro_lista.png`, `26_oscuro_detalle.png`, `27_oscuro_gasolina.png`, `28_texto_grande_lista.png` … `31_texto_grande_detalle_abajo.png` (letra del sistema al 130 %)

## 5. Decisiones de diseño que queremos validar

* Barra inferior de 3 pestañas con el anuncio encima (no en el mapa de gasolina).
* Lista: el precio justo en el puesto como cifra principal y el mayoreo como dato secundario.
* Buscador y filtros fijos arriba de la lista.
* "Mis precios" y "Actualizar precios" en el menú de Precios (además de "Ver mis precios anotados" en el semáforo):
  "Actualizar precios" es la alternativa accesible a deslizar para actualizar.
* En Gasolina los controles (combustible, radio) se desplazan con la lista para dejar más gasolineras a la vista.
* Detalle: decisión de compra arriba y el análisis ("Más datos") plegado.
* Semáforo con color **y** texto; escala divergente azul–rojo (pensada para daltonismo) con leyenda.
* Snackbar con "Deshacer" para acciones destructivas y de guardado.
* Iconos vectoriales con nombre accesible; los emoji solo decoran (TalkBack no los lee).

## 6. Lo que pedimos a la revisión

Hallazgos concretos (pantalla y, si aplica, archivo/línea) sobre interfaz visual, flujos y arquitectura de
información, accesibilidad (TalkBack, contraste, tamaño de toque, escalado de texto, color) y usabilidad para estas
personas usuarias en su contexto real, con recomendaciones accionables y su severidad.
