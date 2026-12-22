# Auditorías de rendimiento y de datos (21 dic 2026, v0.6.6)

## 3. Rendimiento y batería

Medido en el emulador "precios" (Android 17, x86_64, **gráficos por software**), con la variante
`revision` (igual que la de Play: R8 y optimizaciones).

| Qué | Resultado | Lectura |
|---|---|---|
| Arranque en frío | 2.4–3.1 s (2.0–2.5 s ya compilada con perfil) | Igual que Ajustes del sistema en el mismo emulador (1.9–2.9 s): no es lento. |
| Fluidez al desplazar Precios | 97 % de cuadros lentos, mediana 150 ms | No concluyente: Ajustes del sistema da 95 % y 85 ms (la GPU por software tarda ~5 s por cuadro). La app sale ~2× más lenta que Ajustes: **medir en un teléfono real**. |
| Memoria | 128 MB (PSS) con Precios abierto | Normal para Compose + AdMob. |
| Descarga desde Play | ~8 MB por teléfono (no 25 MB) | El AAB pesa 25 MB porque trae 4 arquitecturas (3.3–3.9 MB c/u, casi todo MapLibre) y 5.6 MB del mapa de R8, que no se descarga. |
| Datos de internet | gasolina 320 KB, central 20–27 KB, índice 12 KB, temporada 2 KB (con gzip) | La compresión funciona (gasolina sin comprimir: 1.26 MB). |

**Hallazgos**
1. **La revisión en segundo plano baja la gasolina dos veces al día, pero los datos cambian una vez al día**
   (`actualizar-gasolina.yml`: 07:00). Con avisos de gasolina activos: ~19 MB al mes de datos móviles, la
   mitad repetidos. GitHub manda `ETag`: con `If-None-Match` una descarga sin cambios responde 304 (casi
   0 KB). Lo mismo para la central (cambia una vez por semana y se baja en cada apertura y revisión).
2. Leer `gasolina.json` (1.26 MB, 13,834 estaciones) tarda unos segundos en el emulador; ya muestra
   "cargando". Si en teléfonos baratos se nota, partir el archivo por estado.
3. Pendiente en teléfono real: fluidez (Precios, Gasolina, mapa) con el "Perfil de GPU" de las opciones de
   desarrollador.

## 4. Datos y recolector

Escaneo de `data/` y revisión de `recolector/` y de los workflows; contraste en vivo con el SNIIM
(Toluca e Iztapalapa: jitomate 14–18 dic; mango en Aguascalientes; nopal y huevo en Iztapalapa).

**El jitomate a "hasta $106/kg" en Toluca es real**: el SNIIM da 60–72.92 del 14 al 16 dic (mediana 70.41,
igual a lo guardado); en el país va de 52 (Iztapalapa) a 90 (Cd. Juárez). Pero era semana incompleta (ver 2).

### Críticos
1. **Huevo: mezcla mayoreo y menudeo.** `sniim.py:166-176` no lee la columna "Presentación" (`c[2]`) y junta
   las dos filas antes de la mediana (Iztapalapa W47, huevo rojo: mayoreo 44 + menudeo 50 → 47 guardado).
   Luego la app aplica ×1.25. Arreglo: quedarse solo con `Mayoreo`; el menudeo sirve para calibrar el factor.
2. **La última semana siempre va incompleta.** El workflow corre los miércoles 09:00
   (`actualizar-precios.yml:5`): la semana nueva tiene 3 días (2,130 series con `dias=3`) y aun así alimenta
   "esta semana", el % semanal y "Barato esta semana". Arreglo: correr el sábado (y/o mostrar "parcial").
3. **Conversiones raras del SNIIM sin filtro.** Mango Tommy en Aguascalientes a $650/kg (precio por caja,
   probable); nopal grande en Iztapalapa a $0.40–2/kg (por pieza, probable; mediana nacional 25). 119 semanas
   > $300/kg, 60 < $1/kg, y 45 precios actuales a más de 3× o menos de 1/3 de la mediana nacional (betabel en
   León 180 vs 26; elote en Cuernavaca 49 vs 6.8). Arreglo: descartar o marcar valores > 4× o < 0.25× de la
   mediana nacional de la semana.

### Importantes
4. **Sin validación antes de publicar ni alertas.** El workflow hace `git add data/` y push sin revisar
   (`actualizar-precios.yml:35-43`). Si cambia el HTML, `parsear` devuelve `[]` en silencio
   (`sniim.py:108-109`); si un mercado falla 3 veces, `RuntimeError` (`sniim.py:95`) tira toda la corrida.
   Gasolina publica respuestas parciales sin mínimo de estaciones. Faltó la corrida del 25 nov y nadie se
   enteró. Arreglo: validar (≥ 35 mercados, ≥ 12,000 estaciones, caída < 20 %, frescura < 10 días), que un
   mercado que falla no tumbe a los demás, y abrir un issue automático si el job falla.
5. **Mercados viejos o vacíos en el índice**: Oxkutzcab (311) con última semana W18; Cd. Juárez (63) con 29
   productos; 7 centrales del catálogo sin datos.
6. **"Semana pasada" puede ser de hace meses**: `resumen()` compara contra la entrada anterior aunque sea
   vieja (mango indio en Guadalajara: W26 vs W49, +267 %). Arreglo: solo comparar si es de ≤ 2 semanas antes
   y que el promedio de 8 semanas use fechas, no posiciones.

### Menores
- Guayaba (mercado 160, W47–W48) con mín > máx, tal cual de la fuente.
- Tepic tiene dos mercados con valores idénticos (posible duplicado en el SNIIM).
- Gasolina sana: 13,834 estaciones, sin duplicados, todas en México; 2 con Premium < Magna.
- `temporada.json`: limón sin semilla con índice 2.09, revisar.

### Factor de menudeo
El propio SNIIM publica menudeo de huevo (Iztapalapa, nov: 1.14–1.26 × mayoreo): sirve para el ×1.25.
PROFECO ("Quién es Quién en los Precios") publica precios al público de frutas y verduras por ciudad; podría
calibrar el ×1.5 por producto (falta confirmar el formato de sus datos abiertos).
