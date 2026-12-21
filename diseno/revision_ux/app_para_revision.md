# ¿A cómo? — Documento para revisión de UI, UX, accesibilidad y usabilidad

Versión de la app revisada: 0.6.0 (versionCode 11), Android, Kotlin + Jetpack Compose, Material 3 Expressive.
Capturas: `diseno/revision_ux/capturas/ronda2/` (720×1600, teléfono de 6.4"; el emulador usa reloj de 12 h). Código
de la interfaz: `android/app/src/main/java/mx/acomo/app/ui/` y `android/app/src/main/java/mx/acomo/app/MainActivity.kt`.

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
cierran con la flecha "Volver" (icono vectorial con nombre accesible) o el botón atrás del sistema. Ajustes (icono de
engrane) y un menú "Más opciones" (Mis precios, Actualizar precios) están en la barra superior de Precios. Las
confirmaciones y "Deshacer" usan Snackbar. La primera vez se pide elegir mercado.

## 4. Pantallas

### 4.1 Elegir mercado — `01_elegir_mercado.png`
Primera pantalla al instalar (y desde "Cambiar"). Frase que explica para qué sirve elegir central; buscador con
etiqueta, icono y botón para borrar; botón "Usar mi ubicación" (permiso de ubicación aproximada) y aviso de
privacidad; lista agrupada por estado con encabezados (o por distancia si se usó la ubicación); "Datos al <fecha>" (en
rojo si está desactualizada); si la búsqueda no encuentra nada, sugiere usar la ubicación. Fuente SNIIM al final.

### 4.2 Precios (lista principal) — `02_lista_arriba.png`, `03_lista_productos.png`, `03b_lista_cambios.png`, `10_snackbar_agregado.png`
Barra superior con logo, "¿A cómo?", Ajustes y menú. Tarjeta del mercado con "Cambiar"; línea "Precios oficiales de
mayoreo (SNIIM) del …"; buscador; filtros Todos/Frutas/Verduras/Chiles/Huevo/Pollo; secciones horizontales "Mis
favoritos" (si hay), "Barato esta semana", "De temporada en <mes>", "Está caro, mejor cambia" (solo en la vista
inicial, sin búsqueda ni filtro); "Todos los productos" (emoji, nombre, categoría, precio por kg, cambio semanal con
▲/▼ y color, botón para agregar al mandado que cambia a palomita). Banner de anuncio enmarcado y rotulado "Anuncio"
encima de la barra inferior (versión gratuita).

### 4.3 Detalle de producto — `04_detalle_arriba.png` … `09_detalle_mapa.png`, `19_guardado_snackbar.png`
Barra con "Volver", nombre, mercado y estrella de favorito. Orden:
1. Tarjeta principal: "En mercado o tianguis, un precio justo es **hasta $X/kg**" + "¿Cómo se calcula?" (diálogo);
   debajo el mayoreo de la semana, cambio semanal, rango y promedio de 8 semanas.
2. **Semáforo** "¿Cuánto te cobran?": campo con $ y /kg (o "Por kilo / Por pieza" en productos por pieza), resultado
   verde/amarillo/rojo con texto ("Buen precio", "Muy barato", "Un poco caro", "Caro") anunciado por TalkBack; aviso si
   el número parece erróneo; "¿Dónde? (opcional)" y "Guardar en Mis precios" (Snackbar con Deshacer y "Ver").
3. "¿Lo vas a comprar?": Agregar al mandado + interruptor "Avisarme cuando baje".
4. "También te sirve" / "Está caro, mejor cambia" (en este caso solo alternativas más baratas).
5. Sección plegable **"Más datos"** (cerrada al entrar): gráfica con periodos y flechas semana anterior/siguiente,
   temporada (barras tocables con el mes y %), mapa "En el país" (por estado o central, lista tocable, leyenda), y
   "En mercados cercanos". Pie con la fuente enlazada.

### 4.4 Mi mandado — `11_mandado.png`
Total estimado grande, total de mayoreo, "Compartir" y "Guardar lista" (aviso si sobrescribe); listas guardadas con
"Usar" y borrar; filas con emoji, nombre, subtotal y selector −/cantidad/+ de 48 dp (papelera al mínimo; "Deshacer"
al quitar); productos por pieza con "≈ 200 g · usar kilos"; "Agregar productos"; "Vaciar" arriba (con confirmación).
Estado vacío con explicación y botón.

### 4.5 Ajustes — `15_ajustes_arriba.png`, `16_ajustes_avisos.png`, `17_ajustes_fuentes.png`, `18_ajustes_plus_bloqueado.png`
Tarjeta de Plus; modo Sistema/Claro/Oscuro; colores como opciones de radio (los de Plus con candado; al tocarlos sale
un Snackbar con "Obtener Plus"); avisos con interruptores de fila completa, aviso y botón "Activar notificaciones" si
el permiso está apagado, lista de productos seguidos con "Quitar" (y Deshacer); "Pruebas" solo en la versión de
desarrollo (las capturas son de esa versión); fuentes oficiales como filas tocables con icono de enlace externo;
renuncia de responsabilidad; versión.

### 4.6 Gasolina — `12_gasolina_lista.png`, `13_gasolina_mapa.png`, `14_gasolina_mapa_tarjeta.png`
"Cerca de <ciudad> (centro)" o "de tu ubicación" + "Actualizar ubicación"; Magna/Premium/Diésel; radio 3/5/10 km y
orden "Más cercanas primero"; hora de revisión según el formato 12/24 h del teléfono. Lista: resumen (más barata,
promedio, ahorro por tanque de 40 L), "Mis gasolineras", filas con estrella, nombre, distancia, precio y botón "Ir";
tocar la fila la muestra en el mapa. Mapa: puntos con borde coloreados por nivel de precio, leyenda, botones de
acercar/alejar/centrar, tarjeta de la gasolinera elegida con "Ir" y cerrar.

### 4.7 Mis precios — `20_mis_precios.png`
Resumen ("En promedio pagas X % más/menos que el mayoreo"), filas tocables (abren el producto) con veredicto, fecha,
lugar, mayoreo y "Borrar" (con confirmación); "Compartir tabla".

### 4.8 Modo oscuro y letra grande — `21_lista_oscuro.png`, `22_detalle_oscuro.png`, `23_detalle_oscuro_mapa.png`, `24_lista_letra_grande.png`, `25_detalle_letra_grande.png` (letra del sistema al 130 %)

## 5. Decisiones de diseño que queremos validar

* Barra inferior de 3 pestañas con el anuncio encima.
* Detalle: decisión de compra arriba y el análisis ("Más datos") plegado.
* Semáforo con color **y** texto; escala divergente azul–rojo (pensada para daltonismo) con leyenda.
* Snackbar con "Deshacer" para acciones destructivas y de guardado.
* Iconos vectoriales con nombre accesible; los emoji solo decoran (TalkBack no los lee).

## 6. Lo que pedimos a la revisión

Hallazgos concretos (pantalla y, si aplica, archivo/línea) sobre interfaz visual, flujos y arquitectura de
información, accesibilidad (TalkBack, contraste, tamaño de toque, escalado de texto, color) y usabilidad para estas
personas usuarias en su contexto real, con recomendaciones accionables y su severidad.
