# ¿A cómo? — Documento para revisión de UI, UX, accesibilidad y usabilidad

Versión de la app revisada: 0.6.2 (versionCode 13), Android, Kotlin + Jetpack Compose, Material 3 Expressive.
Capturas: `diseno/revision_ux/capturas/ronda3/` (1080×2400; el emulador usa reloj de 12 h; la pantalla de Ajustes
aún dice 0.6.1 porque la captura se tomó antes de subir el número, el código es el mismo). Código de la interfaz:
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
buscador; lista agrupada por estado (o por distancia si se usó la ubicación) con "Datos al <fecha>". Desde "Cambiar"
la misma pantalla se titula "¿Dónde compras?" y tiene "Volver". Sin conexión: estado vacío con "Reintentar".

### 4.2 Precios (lista principal) — `02_lista_arriba.png`, `03_lista_productos.png`, `04_busqueda.png`, `05_snackbar_deshacer.png`
Barra superior con logo, "¿A cómo?", Ajustes y menú. **Buscador y filtros fijos** arriba (no se van al desplazar).
Tarjeta del mercado con "Cambiar"; "Precios oficiales de mayoreo (SNIIM) del …"; secciones horizontales "Mis
favoritos", "Barato esta semana", "De temporada en <mes>", "Está caro, mejor cambia" (solo sin búsqueda ni filtro).
Lista de productos: la cifra principal ahora es el **precio justo en el puesto, "hasta $X/kg"**; debajo, en pequeño,
"mayoreo $Y" y el cambio semanal (▲/▼ con color). Una línea explica qué es "hasta" y qué es el mayoreo. Botón de
carrito para agregar al mandado (cambia a palomita; tocar la palomita lo quita), ambos con Snackbar "Deshacer".
Banner de anuncio rotulado "Anuncio" encima de la barra inferior.

### 4.3 Detalle de producto — `06_detalle_arriba.png` … `12_detalle_mapa_lista.png`, `13_detalle_guardado.png`
Barra con "Volver", nombre, mercado y estrella de favorito. Orden:
1. Tarjeta principal: "En mercado o tianguis, un precio justo es **hasta $X/kg**" + "¿Cómo se calcula?" (diálogo);
   mayoreo de la semana y cambio semanal.
2. **"¿Cuánto te cobran?"**: chips "Por kilo / Por ½ kg / Por ¼ kg" (y "Por pieza" en productos por pieza); campo
   con $ y la unidad; "Equivale a $X/kg"; resultado verde/amarillo/rojo con texto ("Buen precio", "Muy barato", "Un
   poco caro", "Caro") anunciado por TalkBack; aviso si el número parece erróneo (y no deja guardar); "¿Dónde?
   (opcional)" y "Guardar en Mis precios" (Snackbar con Deshacer; "Ver mis precios").
3. "En tu mandado" (selector −/cantidad/+ o "Agregar al mandado") + "Avisarme cuando baje" (si faltan permisos de
   notificación, botón "Activar notificaciones").
4. "También te sirve" / "Está caro, mejor cambia".
5. Sección plegable **"Más datos"** (cerrada; subtítulo con lo que contiene): "Mayoreo esta semana" (rango y promedio
   de 8 semanas), gráfica con periodos y flechas, temporada (barras tocables), mapa "En el país" (por estado o
   central, lista, leyenda) y "En mercados cercanos". Pie con la fuente enlazada.

### 4.4 Mi mandado — `14_mandado.png`
Total estimado grande, total de mayoreo, "Compartir" y "Guardar lista"; listas guardadas con "Usar la lista X" y
borrar; filas con emoji, nombre, subtotal ("≈ $X") y selector −/cantidad/+ de 48 dp (papelera al mínimo; "Deshacer");
ajo y chiles empiezan en 250 g; "Agregar productos"; "Vaciar" arriba (con confirmación). Estado vacío con botón.

### 4.5 Ajustes — `17_ajustes.png`, `18_ajustes_abajo.png`, `19_ajustes_final.png`
Tarjeta de Plus; modo Sistema/Claro/Oscuro; colores como opciones de radio (los de Plus con candado, tocables para ver
Plus); avisos con interruptores de fila completa y "Activar notificaciones" si el permiso está apagado; productos
seguidos con "Quitar"; "Pruebas" solo en la versión de desarrollo (las capturas son de esa versión); fuentes
oficiales como filas con enlace externo; renuncia de responsabilidad; versión.

### 4.6 Gasolina — `20_gasolina_lista.png`, `21_gasolina_lista_abajo.png`, `22_gasolina_mapa.png`, `23_gasolina_mapa_tarjeta.png`
Compactada: la ubicación es un icono en la barra superior (junto a "Mapa"/"Lista"); Magna/Premium/Diésel; radio
3/5/10 km; **una sola línea** "Cerca de <lugar> · precios de la CNE <cuándo>". Lista: resumen (más barata, promedio,
ahorro por tanque de 40 L), "Mis gasolineras", encabezado "Cerca de aquí" con botón de orden ("Más baratas"/"Más
cercanas"), filas con estrella, nombre, distancia, precio y "Ir". Mapa: **sin anuncio** (más espacio), puntos
coloreados por nivel de precio, leyenda, acercar/alejar/centrar, tarjeta de la gasolinera elegida con diferencia contra
la más barata ("unos $X por tanque"), "Ir" y cerrar; atrás cierra la tarjeta y luego vuelve a la lista.

### 4.7 Mis precios — `16_mis_precios.png`
Resumen ("En promedio pagas X % más/menos que el mayoreo") y explicación de **"Enviar tabla"**: abre el correo para
mandar los precios a la app (ayudan a ajustar el semáforo); filas tocables con veredicto, fecha, lugar, mayoreo y
borrar (con confirmación).

### 4.8 Modo oscuro y letra grande — `25_oscuro_lista.png`, `26_oscuro_detalle.png`, `27_oscuro_gasolina.png`, `28_texto_grande_lista.png`, `29_texto_grande_detalle.png`, `30_texto_grande_detalle_cobro.png` (letra del sistema al 130 %)

## 5. Decisiones de diseño que queremos validar

* Barra inferior de 3 pestañas con el anuncio encima (no en el mapa de gasolina).
* Lista: el precio justo en el puesto como cifra principal y el mayoreo como dato secundario.
* Buscador y filtros fijos arriba de la lista.
* Detalle: decisión de compra arriba y el análisis ("Más datos") plegado.
* Semáforo con color **y** texto; escala divergente azul–rojo (pensada para daltonismo) con leyenda.
* Snackbar con "Deshacer" para acciones destructivas y de guardado.
* Iconos vectoriales con nombre accesible; los emoji solo decoran (TalkBack no los lee).

## 6. Lo que pedimos a la revisión

Hallazgos concretos (pantalla y, si aplica, archivo/línea) sobre interfaz visual, flujos y arquitectura de
información, accesibilidad (TalkBack, contraste, tamaño de toque, escalado de texto, color) y usabilidad para estas
personas usuarias en su contexto real, con recomendaciones accionables y su severidad.
