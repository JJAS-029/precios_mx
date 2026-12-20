# ¿A cómo? — Documento para revisión de UI, UX, accesibilidad y usabilidad

Versión de la app revisada: 0.5.1 (versionCode 10), Android, Kotlin + Jetpack Compose, Material 3 Expressive.
Capturas: `diseno/revision_ux/capturas/` (720×1600, teléfono de 6.4"). Código de la interfaz:
`android/app/src/main/java/mx/acomo/app/ui/` y `android/app/src/main/java/mx/acomo/app/MainActivity.kt`.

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

Una sola pila de pantallas, sin barra de navegación inferior. Desde la lista (pantalla principal) se llega a todo:
botones en la barra superior "Mis precios" (texto), ⛽ (gasolina), 🛒 (mandado, con contador) y ⚙ (ajustes); tocar
un producto abre su detalle. La flecha "←" (texto) regresa. La primera vez se pide elegir mercado.

## 4. Pantallas

### 4.1 Elegir mercado — `01_elegir_mercado.png`
Primera pantalla al instalar (y desde "Cambiar"). Buscador de ciudad/estado, botón "Usar mi ubicación" (permiso de
ubicación aproximada), aviso de privacidad de la ubicación, fuente SNIIM enlazada, y lista alfabética de centrales con
letra inicial del estado y "Datos al <fecha>" (en rojo con ⚠ si está desactualizada).

### 4.2 Lista principal — `02_lista_arriba.png`, `03_lista_secciones.png`
Barra superior grande que se encoge al desplazar (logo, título "¿A cómo?", subtítulo con la fecha de los datos;
acciones Mis precios, ⛽, 🛒, ⚙). Tarjeta del mercado elegido con "Cambiar"; línea "Último dato del SNIIM…";
buscador; secciones horizontales "★ Mis favoritos" (si hay), "Barato esta semana", "De temporada en <mes>"; sección
"Está caro, mejor cambia" (producto caro → sustituto barato); "Todos los productos" (emoji del producto, nombre,
categoría, precio por kg, cambio contra la semana anterior con ▲/▼ y color). Banner de anuncio abajo (en la versión
gratuita). Al desplazar, la barra encogida muestra el título en 2–3 líneas (ver `03_lista_secciones.png`).

### 4.3 Detalle de producto — `04_detalle_arriba.png` … `08_detalle_mapa.png`
Barra con "←", nombre, mercado y ☆ (favorito). Tarjetas en orden:
1. Precio de mayoreo de la semana (grande), cambio semanal, rango, promedio de 8 semanas.
2. **Semáforo**: "¿Cuánto te cobran por kilo?" → resultado verde/amarillo/rojo ("Buen precio", "Un poco caro",
   "Caro") con % sobre la referencia de menudeo; campo opcional "¿Dónde?" y "Guardar en Mis precios"
   (`05_detalle_semaforo.png`).
3. "¿Lo vas a comprar?" → Agregar al mandado (por kg o por pieza).
4. "🔔 Avisarme cuando baje" (interruptor; pide permiso de notificaciones).
5. "Está caro, mejor cambia" / "También te sirve" (sustitutos).
6. Temporada: texto + 12 barras divergentes (azul = suele estar más barato, rojo = más caro), mes actual resaltado.
7. Gráfica "¿Cómo ha cambiado en <ciudad>?" con periodos 1 mes / 3 / 6 meses / 1 año, resumen "subió/bajó X %",
   línea + banda min–máx; tocar o deslizar muestra el precio de esa semana.
8. "En el país": mapa de México por estado o por central (coropletas azul–gris–rojo), tocar un estado muestra
   su precio; leyenda; "Ver todos los estados" despliega una lista.
9. "En mercados cercanos" (4 centrales), y pie con la fuente enlazada.
`19_detalle_letra_grande.png`: con letra del sistema al 130 %.

### 4.4 Mi mandado — `09_mandado.png`
Total estimado grande ("Vas a gastar aprox. $89"), total de mayoreo, botones "Compartir" y "Guardar lista"; chips de
listas guardadas; filas con emoji, nombre, subtotal y selector − cantidad + (🗑 cuando llega al mínimo); productos
por pieza muestran "≈ 200 g · usar kg". "Vaciar" arriba a la derecha (con confirmación).

### 4.5 Ajustes — `10_ajustes_arriba.png`, `11_ajustes_medio.png`, `12_ajustes_fuentes.png`
Tarjeta de Plus ("Obtener Plus · $precio"), modo Sistema/Claro/Oscuro, colores (los de Plus con 🔒), avisos (bajadas y
temporada, lista de productos seguidos), "Fuentes oficiales y aviso" con enlaces, versión.

### 4.6 Gasolina — `13_gasolina_lista.png`, `14_gasolina_mapa.png`, `15_gasolina_mapa_tarjeta.png`
"Cerca de <ciudad> (centro)" o "de tu ubicación" + "Usar mi ubicación"; Magna/Premium/Diésel; radio 3/5/10 km; fecha de
revisión. Lista: resumen (más barata, promedio, ahorro por tanque de 40 L), "★ Mis gasolineras", filas con ☆, nombre,
distancia, precio y "Ir" (abre Google Maps). Mapa (botón "🗺 Mapa / ☰ Lista"): puntos coloreados por quintil de
precio entre las visibles, leyenda arriba, tocar un punto abre una tarjeta abajo.

### 4.7 Mis precios — `16_mis_precios.png`
Registros de precios que la persona guardó (estado vacío en la captura), con opción de compartir CSV.

### 4.8 Modo oscuro y letra grande — `17_lista_oscuro.png`, `18_lista_letra_grande.png`

## 5. Decisiones de diseño que queremos validar

* Iconos de la barra superior hechos con **emoji y texto** ("←", "⛽", "🛒", "⚙", "☆/★") en lugar de iconos vectoriales.
* Semáforo con colores verde/amarillo/rojo **y** texto ("Buen precio / Un poco caro / Caro").
* Escala divergente azul–rojo en mapas y temporada (pensada para daltonismo), con leyenda.
* Mucha información en el detalle (9 tarjetas) en una sola columna desplazable.
* Banner de anuncio fijo abajo en la versión gratuita.
* Navegación sin barra inferior: todo desde la barra superior de la lista.

## 6. Lo que pedimos a la revisión

Hallazgos concretos (pantalla y, si aplica, archivo/línea) sobre interfaz visual, flujos y arquitectura de
información, accesibilidad (TalkBack, contraste, tamaño de toque, escalado de texto, color) y usabilidad para estas
personas usuarias en su contexto real, con recomendaciones accionables y su severidad.
