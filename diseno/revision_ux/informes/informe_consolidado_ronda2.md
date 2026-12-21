# Informe consolidado — Ronda 2 (v0.6.0)

Revisores Goldfish nuevos (Gemini vía `agy`, modo plan, sin memoria de la ronda 1): UI visual, UX y flujos,
accesibilidad, usabilidad. Informes: `ronda2_*.md`. Elephant: Claude (contexto completo).

**Resultado: ronda NO limpia** — 1 Blocker y ~40 Major/Nit (muchos repetidos entre revisores). Las correcciones van
en v0.6.1 (versionCode 12).

## CORREGIR (hecho en v0.6.1)

| # | Hallazgo (revisores) | Cambio |
|---|---|---|
| B1 | Detalle sin producto mostraba una copia muerta de la lista, sin "Volver" (UX Blocker, Usab.) | Pantalla propia: "Cargando precios…" o "Sin precio en tu central" con Volver y "Cambiar de central" |
| 1 | Lecturas duplicadas en TalkBack: tarjeta de mercado, Barato esta semana, Está caro, pestaña Mandado ("1 productos"), colores, cantidad (A11y) | `clearAndSetSemantics` con acción de clic propia; insignia oculta y singular correcto |
| 2 | Contraste de "¿Cómo se calcula?" y "Cambiar" en temas Plus claros (~2.6:1) y contenedores pastel en Plus oscuro (A11y, UI) | Paletas regeneradas con contenedores de tono fijo (claro 90/10, oscuro 30/90); botones en `on*Container` |
| 3 | Precio de mayoreo y píldora de cambio se enciman con letra grande (A11y, UI) | `FlowRow`; "Compartir / Guardar lista" también |
| 4 | Barras de temporada de ~24 dp y sin recorrido para TalkBack (A11y) | Botones "Mes anterior / siguiente" de 48 dp + región viva; descripción corta |
| 5 | Franja mín–máx de la gráfica ~1.2:1; gris "normal" del mapa igual al fondo "sin datos" (A11y, UI) | Bordes punteados en la franja; gris más oscuro y "sin datos" en blanco con contorno (mapa y leyenda) |
| 6 | Acciones sin nombre del elemento: estrella y "Ir" de gasolina, "Borrar", "Usar" (A11y) | "Favorita: <estación>", "Cómo llegar a <estación>, abre la app de mapas", "Borrar precio de…", "Usar la lista…" |
| 7 | Símbolos leídos literalmente: ⚠, ✓, ~, ≈, "pza" (A11y, UI) | Texto o icono vectorial; lectura "alrededor de", "1 pieza" |
| 8 | Cambios silenciosos para TalkBack: estado/central del mapa, resumen de la gráfica, errores y carga de gasolina (A11y) | `liveRegion` y "Cargando precios de gasolina…" |
| 9 | Colores Plus bloqueados anunciados como opción de radio (A11y) | Son botones ("ver Plus"); las opciones reales siguen como radio |
| 10 | Agregar desde la lista sin "Deshacer"; la palomita no quitaba (Usab., UX) | Snackbar con Deshacer; tocar la palomita lo quita (también con Deshacer). Quitar desde Detalle también con Deshacer |
| 11 | Chiles etiquetados "Verduras" pero el filtro Verduras no los muestra (UX, Usab.) | La fila dice "Chiles" |
| 12 | Precio justo "$11" arriba y "$10.71" abajo; pagar $11 salía amarillo (Usab.) | El semáforo usa el mismo tope redondeado; el texto de abajo también redondea |
| 13 | Se podía guardar un precio sospechoso ("1850" por "18.50") (Usab.) | Máximo 4 enteros y "Guardar" desactivado si el número parece erróneo |
| 14 | "Se mantuvo: de $7.14 a $7.14" sobre una gráfica que se triplicó (Usab.) | "Terminó igual que empezó: $7.14/kg, aunque llegó a $21.43" |
| 15 | Detalle: "Avisarme cuando baje" sin botón para activar notificaciones ni revisión al volver (UX, Usab.) | Botón "Activar notificaciones" y revisión en ON_RESUME |
| 16 | Gasolina: error con datos guardados sin "Reintentar"; "Atrás" en el mapa sacaba de la pestaña; "La Diésel"; "más por litro" sin referencia (UX, Usab.) | Reintentar; Atrás cierra tarjeta y vuelve a la lista; "El diésel más barato"; "más que la más barata" |
| 17 | Pila con pantallas repetidas (detalle → mis precios → detalle…) (UX) | Si la pantalla ya está en la pila, se regresa a ella |
| 18 | "Todos los productos" muestra mayoreo sin decirlo; "-36 %" y "-50 %" sin referencia (Usab., UX) | Línea bajo el encabezado: "Precio de mayoreo por kilo y cambio contra la semana pasada…" (ver DECIDIR 1) |
| 19 | Fecha repetida "del mié 16 dic · revisado el mié 16 dic"; "vs." (Usab., UI) | Solo si la revisión fue otro día; "contra" en lugar de "vs." |
| 20 | Mis precios: precio diminuto (labelSmall), "Borrar" más llamativo, "Buen precio" a 43 % bajo mayoreo, fecha ISO (UI, Usab.) | Precio titleMedium; papelera con nombre; "Muy barato"; fecha corta |
| 21 | Carruseles de portada distintos entre sí (fondo negro en oscuro, alturas, anchos) (UI) | Mismo fondo de insignia, `minLines = 2`, 160–200 dp |
| 22 | Anuncio pegado a la barra inferior, etiqueta desalineada (UI) | Divisor abajo y etiqueta a 16 dp |
| 23 | Avisos de Ajustes: texto rojo de error en el primer uso (UX) | Texto neutro con botón "Activar notificaciones" |
| 24 | "Más datos" sin rol de botón; subtítulo prometía secciones que no hay (A11y, UX) | `Role.Button`; subtítulo según lo disponible; listas del mapa en `selectableGroup` y "Ver todos" con estado |
| 25 | Swap "Está caro, mejor cambia" sin /kg ni destino claro (UI, Usab., UX) | /kg y flecha; TalkBack dice "ver <alternativa>" |
| 26 | "(Android 12+)" y el subdominio técnico de la CNE en Ajustes (Usab.) | Se omite si no aplica; descripción en palabras |

## REBATIR

* **Precios sin etiqueta en el mapa de gasolina** (A11y, UX): la capa de precios existe (fuente "Noto Sans Bold", que sí
  está en OpenFreeMap). En el emulador con GPU por software tampoco se dibujan las calles del mapa base: es el
  renderizador del emulador, no la app. **Pendiente verificar en un teléfono real.**
* **Fecha ISO en Mis precios**: ya corregida antes de esta ronda (las capturas eran previas al cambio).

## DECIDIR (cambian el producto; las presento al usuario)

1. **Qué precio muestra la lista** (Usab. D10 + UX B4, independientes): hoy la cifra grande de cada fila es mayoreo y
   en Detalle es "hasta $X" (menudeo). Opciones: (a) mostrar "hasta $X/kg" en la lista y mayoreo pequeño; (b) dejar
   mayoreo con la etiqueta (hecho en 18).
2. **Buscador fijo arriba** (Usab. D7 + UX B1): al bajar desaparecen buscador y filtros. Opciones: fijarlos bajo la
   barra superior, o un icono de búsqueda en la barra.
3. **Cabecera de Gasolina muy alta** (UI, Usab.): 5 filas de controles; en lista se ve 1.5 gasolineras. Compactar
   (orden como chip junto al encabezado, línea CNE más corta) y/o quitar el anuncio en la vista de mapa.
4. **Tarjeta principal de Detalle** (Usab. D8): 5 montos y 2 fechas; mover "Rango" y "Promedio de 8 semanas" a
   "Más datos".
5. **"Compartir tabla" sin destinatario** (Usab., UX): enviar al correo de la app con explicación, o convertirlo en
   resumen legible para compartir con la familia.
6. **Captura por ½ kg / ¼ kg** y cantidad inicial de 250 g para ajo y chiles (Usab., UX).
7. **Bienvenida en el primer uso** (UX): logo y una frase antes de elegir central; "Usar mi ubicación" a todo lo ancho.

### Decisiones del usuario (hechas en d76907a, v0.6.2)

1. Lista: (a) "hasta $X/kg" como cifra principal y "mayoreo $Y ▼%" pequeño debajo; también en Barato esta semana,
   De temporada y También te sirve.
2. Buscador y filtros fijos arriba de la lista.
3. Gasolina compactada (ubicación como icono en la barra, una línea de contexto, orden junto a "Cerca de aquí") y sin
   anuncio en la vista de mapa.
4. Rango y promedio pasan a "Mayoreo esta semana" dentro de "Más datos".
5. "Enviar tabla" al correo de la app (ciencia.koala@gmail.com) con explicación de para qué sirve.
6. Chips "Por kilo / Por ½ kg / Por ¼ kg" con "Equivale a $X/kg"; ajo y chiles empiezan en 250 g.
7. Bienvenida en el primer uso con logo, frase y "Usar mi ubicación" a todo lo ancho.
