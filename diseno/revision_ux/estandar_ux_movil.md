# Estándar de revisión: UI, UX, accesibilidad y usabilidad de una app Android

Cada revisor evalúa la app contra los criterios de su área. Un criterio incumplido es un hallazgo.

## A. Interfaz visual (Material 3)
* A1. Jerarquía visual clara: lo más importante de cada pantalla se ve primero (tamaño, peso, color, posición).
* A2. Consistencia: mismos componentes y estilos para lo mismo en todas las pantallas (botones, tarjetas, iconos,
  colores de estado, tipografía, espaciados).
* A3. Componentes de Material 3 usados como se espera (barras, botones, chips, interruptores, iconos de 24 dp).
* A4. Densidad adecuada a pantallas de 5.5–6.7": sin texto truncado o partido que afecte la comprensión.
* A5. Modo oscuro coherente y legible.
* A6. Los anuncios no se confunden con el contenido ni tapan controles.

## B. UX y arquitectura de información
* B1. Las tareas principales se completan en pocos pasos y son fáciles de encontrar (consultar un precio, saber si
  me cobran de más, armar el mandado, encontrar gasolina barata).
* B2. Navegación predecible; se sabe dónde se está y cómo volver.
* B3. Primer uso (onboarding) claro; estados vacíos, de carga, sin conexión y de error útiles.
* B4. La información se presenta en el orden en que se necesita; lo secundario no estorba a lo principal.
* B5. Funciones avanzadas (mapas, temporada, avisos) descubribles sin estorbar a quien no las usa.

## C. Accesibilidad (WCAG 2.2 AA y Android)
* C1. Contraste: texto ≥ 4.5:1 (≥ 3:1 si es grande); componentes y gráficos con información ≥ 3:1.
* C2. Tamaño de toque ≥ 48×48 dp para todo control.
* C3. Lectores de pantalla (TalkBack): todo control tiene nombre y rol comprensibles en español (no "emoji" o
  símbolos leídos literalmente); imágenes decorativas ocultas; orden de lectura lógico; encabezados marcados.
* C4. Escalado de texto del sistema hasta 200 % sin cortar contenido ni romper el diseño.
* C5. El color nunca es el único medio para transmitir información (semáforo, ▲▼, mapas, leyendas).
* C6. Gestos complejos (arrastrar en la gráfica, pellizcar el mapa) tienen alternativa simple.
* C7. Cambios de estado y resultados se anuncian (por ejemplo, el resultado del semáforo).

## D. Usabilidad (heurísticas de Nielsen, en contexto)
* D1. Visibilidad del estado del sistema (fecha de los datos, carga, sin conexión).
* D2. Lenguaje del mundo real de las personas usuarias (español de México, sin tecnicismos: "mediana", "quintil",
  "SNIIM" sin explicar).
* D3. Control y libertad (deshacer, confirmar acciones destructivas).
* D4. Consistencia y estándares de Android.
* D5. Prevención de errores (entradas numéricas, decimales, unidades).
* D6. Reconocer antes que recordar.
* D7. Eficiencia para uso frecuente y en el mercado (una mano, poco tiempo, sol, mala señal).
* D8. Diseño estético y minimalista: nada de información que compita sin necesidad.
* D9. Ayuda a reconocer y recuperarse de errores.
* D10. Ayuda y explicaciones cuando hacen falta (qué significa "precio de mayoreo", "referencia de menudeo").

## Severidad
* **Blocker**: impide completar una tarea principal o excluye a un grupo de personas (por ejemplo, TalkBack no
  puede usar una función clave).
* **Major**: dificulta notablemente una tarea, causa errores frecuentes o incumple un criterio AA.
* **Nit**: mejora menor de pulido.
