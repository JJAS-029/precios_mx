# Cómo publicar ¿A cómo? en Google Play

## 1. Firma (ya está lista)
* Llave de subida: `android/acomo-upload.jks`, con sus contraseñas en `android/keystore.properties`.
  **Ninguno de los dos se sube a git.**
* **Guarda una copia de los dos archivos** (Drive, USB). Sin ellos no puedes subir actualizaciones
  (Google permite restablecer la llave de subida, pero tarda unos días).
* En Play Console activa **Play App Signing** (viene activado por defecto): Google guarda la llave
  final y tú solo usas la de subida.

## 2. Compilar
```
cd android
gradlew bundleRelease     # -> app/build/outputs/bundle/release/app-release.aab (esto se sube a Play)
gradlew assembleRelease   # -> APK firmado para probar en un teléfono
gradlew assembleRevision  # -> igual que la de Play (R8), firmada con la llave de desarrollo y con paquete
                          #    mx.acomo.app.revision: se instala junto a la de desarrollo sin borrar datos
```
Antes de cada versión nueva, subir `versionCode` (y `versionName`) en `app/build.gradle.kts`, y probar la
de revisión en el emulador (R8 puede romper lo que se guarda, el mapa, los avisos o el widget).
Si Gradle falla con "jlink executable … does not exist", está usando el Java de la extensión de VS Code:
`gradlew --no-daemon -Dorg.gradle.java.home="C:/Program Files/Android/Android Studio1/jbr" bundleRelease`.

## 3. AdMob (ya está lista)
* App "¿A cómo?" en la cuenta de AdMob, con su bloque Banner. Los IDs están en
  `android/gradle.properties` (`admob.appId`, `admob.banner`); solo los usa la versión release,
  la de desarrollo siempre muestra anuncios de prueba.
* `app-ads.txt` ya está en `https://jjas-029.github.io/app-ads.txt` (misma cuenta que Lab Pomodoro).
  En la ficha de Play hay que poner como **sitio web** `https://jjas-029.github.io/acomo/`
  (mismo dominio, así AdMob encuentra el `app-ads.txt`).
* Cuando esté publicada, vincularla con Play desde AdMob (Apps → Configuración de la app).

## 4. Sitio y política de privacidad (ya publicadas)
* Viven en el repo del sitio `JJAS-029/JJAS-029.github.io`, carpeta `acomo/`:
  * Página: `https://jjas-029.github.io/acomo/`
  * Aviso de privacidad: `https://jjas-029.github.io/acomo/privacidad.html`
* Contacto: ciencia.koala@gmail.com. Si la app cambia lo que hace con datos, actualizar el aviso ahí.
* Cuando salga en Play, cambiar en `acomo/index.html` el letrero "Muy pronto en Google Play" por el
  enlace `https://play.google.com/store/apps/details?id=mx.acomo.app`.

## 5. Ficha de la tienda

**Nombre (30):** ¿A cómo? Precios de mercado

**Descripción corta (80):** ¿Te están cobrando de más? Compara con los precios de mayoreo del SNIIM.

**Descripción completa** (rechazada el 2026-11-18 por "afirmaciones engañosas" porque no enlazaba las fuentes
gubernamentales ni decía que la app no representa a ninguna entidad pública; esta versión lo corrige):
> ¿A cómo está el jitomate? ¿Te están cobrando de más por el aguacate?
>
> ¿A cómo? te muestra los precios de mayoreo de frutas, verduras, chiles, huevo y pollo en las centrales de abasto de México, con datos públicos del SNIIM (Secretaría de Economía), para que sepas cuánto es un precio justo en el mercado o tianguis. También te dice dónde está la gasolina más barata cerca de ti.
>
> • Más de 40 centrales de abasto: elige la tuya o usa tu ubicación.
> • Semáforo: escribe lo que te cobran y ve si es buen precio, un poco caro o caro.
> • "Barato esta semana" y "De temporada": lo que bajó y lo que suele estar barato este mes.
> • "Está caro, mejor cambia": si el jitomate subió, te dice qué sustituto está barato.
> • Mapa de precios por estado y por central, y gráfica de 1 mes a 1 año.
> • Mi mandado: arma tu lista (por kilo o por pieza), calcula cuánto vas a gastar y compártela.
> • Favoritos y avisos cuando baja un producto que sigues.
> • Gasolina: las gasolineras más baratas cerca de ti (Magna, Premium y Diésel), y un aviso cuando baja en tus gasolineras favoritas.
> • Widget para tu pantalla de inicio: lo justo por kilo de tus productos, sin abrir la app.
> • Funciona sin internet con los últimos precios descargados. Modo oscuro.
>
> FUENTES OFICIALES
> • Precios de mayoreo: Sistema Nacional de Información e Integración de Mercados (SNIIM), Secretaría de Economía — https://www.economia-sniim.gob.mx
> • Precios de gasolina y diésel: Comisión Nacional de Energía (antes CRE) — https://www.gob.mx/cne
>
> AVISO: ¿A cómo? es una app independiente. No representa a ninguna entidad pública ni está afiliada al Gobierno de México, la Secretaría de Economía ni la Comisión Nacional de Energía. Los precios de menudeo, el semáforo y la temporada son estimados de la app.

**Categoría:** Compras. **Sitio web:** `https://jjas-029.github.io/acomo/` · **Condiciones:** `https://jjas-029.github.io/acomo/condiciones.html`.

*Agregar la línea "¿A cómo? Plus (pago único): sin anuncios y temas de color extra." cuando el cobro esté activo.*

 **Etiquetas:** precios, mercado, ahorro.

**Gráficos (listos en `diseno/play/`):**
* Ícono 512 px: `diseno/play_store_512.png`.
* Imagen destacada 1024×500: `diseno/play/destacada_1024x500.png`.
* 6 capturas de teléfono 1080×1920 (`01_lista` … `06_oscuro`), en ese orden. Play pide que el lado
  largo no pase del doble del corto; las capturas directas del emulador (1080×2400) no sirven tal cual.
* Se generan con un script de Pillow (fondo, título y la captura con marco) a partir de capturas del
  emulador con la barra de estado en modo demo (10:00, batería llena) y Plus de prueba (sin anuncio).

## 6. Formularios de Play Console
* **Acceso a la app:** todo disponible sin cuenta.
* **Anuncios:** Sí, contiene anuncios.
* **Clasificación de contenido:** cuestionario IARC → utilidad / compras, sin contenido sensible.
* **Público objetivo:** 18+ (o 13+). No marcar "dirigida a niños" (cambia las reglas de anuncios).
* **Seguridad de los datos:**
  * ¿Recopila o comparte datos? **Sí** (por el SDK de AdMob).
  * *Identificadores del dispositivo* (ID de publicidad): recopilado y compartido, para **publicidad**
    y **estadísticas**, no opcional en la versión gratuita.
  * *Información y rendimiento de la app* (diagnósticos/fallas de AdMob): recopilado, estadísticas.
  * *Ubicación aproximada*: **sí**, recopilada y compartida, por AdMob (la estima con la dirección IP).
    La ubicación que usa la app para ordenar mercados no sale del teléfono y no cuenta.
  * *Actividad en apps → Interacciones con la app* (toques y vistas de anuncios): recopilado y compartido.
  * En los cuatro tipos (ubicación aproximada, interacciones, fallas/diagnóstico e IDs): no efímero,
    obligatorio, finalidades Publicidad, Estadísticas y Prevención de fraudes.
  * Cuentas: "Mi app no permite que los usuarios creen cuentas".
  * Los productos seguidos para avisos se quedan en el teléfono: no cuentan como datos recopilados. Lo mismo
    las gasolineras favoritas y sus precios de referencia para el aviso de gasolina, y el widget.
  * "Enviar" en Mis precios: la app no transmite nada; abre la app de correo y la persona decide mandarlo.
    Por eso no se declara en el formulario, pero sí está explicado en el aviso de privacidad
    ("Si nos mandas tus precios"). Si algún día la app lo enviara por su cuenta, habría que declarar
    "Actividad en apps → Otro contenido generado por el usuario" y el correo.
  * Datos cifrados en tránsito: **Sí**. Opción para borrar datos: no aplica (no hay cuenta).
* **Países:** empezar solo con **México** (evita el formulario de consentimiento europeo, GDPR).
* **ID de publicidad:** declarar que la app lo usa (AdMob agrega el permiso `AD_ID`).

## 7. Prueba cerrada (cuentas personales nuevas)
12 testers durante 14 días antes de poder pasar a producción. Crear una lista de correos en
Play Console → Pruebas → Prueba cerrada, subir el `.aab` y mandarles el enlace de suscripción.

## 8. Plus (Google Play Billing)
La app ya trae la librería de pagos (versión 2 / 0.2.0, `Compras.kt`). Pasos en Play Console:
1. **Perfil de pagos:** Configuración → Perfil de pagos (cuenta de comerciante, datos fiscales y banco).
   Sin esto no se pueden crear productos de pago.
2. Subir la versión 2 (`.aab` con el permiso BILLING) a la prueba cerrada. Play Console no deja crear
   productos hasta que una versión con la librería de pagos esté subida.
3. **Monetizar con Play → Productos → Productos únicos → Crear producto:**
   * ID del producto: **`plus`** (exacto; no se puede cambiar después).
   * Nombre: `¿A cómo? Plus` · Descripción: `Sin anuncios y temas de color extra.`
   * Opción de compra: **Comprar**, precio en MXN (sugerido $39–$49). Activar el producto.
4. **Pruebas sin cobro:** Configuración → Prueba de licencias → agregar los correos de prueba
   (incluido el tuyo). Esas cuentas ven "Compra de prueba" y no se les cobra.
5. Probar instalando desde el enlace de la prueba cerrada (no desde Android Studio): Ajustes → "Obtener Plus".
6. Al activar el cobro, agregar la línea de Plus a la descripción de la ficha.

Cómo funciona en la app: al abrir y al entrar a Ajustes consulta las compras; si encuentra `plus` pagado,
lo activa y lo confirma (acknowledge; si no, Google lo reembolsa a los 3 días). Si la consulta completa
ya no lo trae (reembolso), lo quita. Los pagos pendientes (efectivo en tienda) se activan al confirmarse.
