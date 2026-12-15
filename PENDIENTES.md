# Pendientes / ideas

> ⏸ **PAUSADO por Kuoz (24-nov):** nada del launcher se toca por ahora, salvo lo que pida explícitamente (2-dic: pidió carpetas con apps al crear + widgets → v0.21).

## App
1. Widgets: v0.21 trae la pantalla de widgets; pendiente decidir si los de carpeta se ven dentro de la carpeta (hoy van en su propia pantalla).
2. Avisos bajo el nombre de la app (NotificationListener), como Niagara.
3. **Inglés:** textos según el idioma del teléfono (hoy solo español).
4. **Contador de aperturas** con el efecto del calendario (pospuesto).
5. Pausa: límite diario propio por app (hoy compara contra el promedio).
6. Pausa: frases en inglés junto con el resto de la app.
7. **IA opcional con llave propia** (apagada de fábrica; nunca en el camino de abrir una app). Primero:
   ponerle TIPO a las apps que caen en «otra» y buscar por intención («pedir comida»), mandando solo los
   nombres de las apps. Las frases de la pausa con IA esperan a poder correr en el teléfono: Gemini Nano
   vía ML Kit GenAI hoy solo sirve a apps de terceros del Pixel 9 en adelante, exige Gradle y la app en
   primer plano.
8. ~~Pausa con Shizuku (`pm suspend`)~~ — descartado 24-nov (Kuoz).

## Hecho
- v0.22: **widget «Favoritas de Flow»** para ponerlo en cualquier otro launcher: una columna vertical (redimensionable) con tus favoritas dibujadas igual que en Flow (renglones ladeados, sombra, cuadro de ícono, colores del skin). Tocar una app la abre directo; si tiene pausa, es de otro perfil o es una carpeta, pasa por Flow. Se pone al día cada vez que sales de Flow. **Sin probar en el teléfono.**
- v0.21.4: la lista completa lleva una cabecera con la letra sobre cada grupo (W, Y, Z…) y un respiro entre grupos, como Niagara; también en el grupo filtrado mientras el dedo está en la ola, así al soltar nada se mueve. **Sin probar en el teléfono.**
- v0.21.3: la ola A–Z sigue al dedo en arco, como Niagara (cada letra se acerca al dedo según su cercanía vertical), con círculo con la letra pegado al dedo; 19 dp entre letras y centrada al 60 % de la altura (medido en capturas de Niagara). En la lista por letras los renglones se corren 30 dp a la derecha y 50 dp hacia abajo para quedar más cerca del pulgar. **Sin probar en el teléfono.**
- v0.21.2: la ola A–Z más compacta (14.5 dp entre letras, letras de 12 dp, más pegada al borde y más abajo para el pulgar) y con un clic de vibración nítido por cada letra. Al soltar el dedo, las apps de la letra se quedan exactamente donde se veían y aparecen las demás alrededor (aunque sea una letra del final). **Sin probar en el teléfono.**
- v0.21.1: la ola A–Z es más compacta (17 dp entre letras) y, mientras el dedo está en ella, la lista muestra solo las apps de la letra tocada; al soltar vuelve la lista completa parada en esa letra. **Sin probar en el teléfono.**
- v0.21: al crear una carpeta, después del nombre sale la lista completa para marcar qué apps lleva (○ / ✓, botón CREAR). Pantalla de widgets a la izquierda del inicio (deslizar → desde el inicio; deslizar ← o «atrás» regresa): «+ WIDGET» abre un selector con los widgets instalados, ✕ quita uno. Cada carpeta tiene su propia pantalla de widgets (deslizar → estando en la carpeta, o Opciones › CARPETAS › carpeta › WIDGETS). **Sin probar en el teléfono.**
- v0.20.4: mantener presionada una app → «ⓘ INFO DE LA APP» abre la info de Android (desinstalar, permisos). Pedido de Kuoz 24-nov para su hermana. **Sin probar en el teléfono.**
- v0.20.3: el ícono lleva una F (de Flow) en lugar de la P de cuando la app se llamaba distinto.
- v0.20.1: en Opciones › PAUSA las apps con pausa van en un desplegable (un renglón que se abre),
  no una por renglón; el aviso de permiso del blanco y negro ya cabe.
- v0.20: blanco y negro al abrir una app con pausa (corrección de color de Android en escala de grises);
  el color vuelve al regresar al inicio y se respeta la corrección de color que ya se tuviera. Requiere
  dar un permiso una vez por shell (Shizuku + aShell, o adb); Opciones › PAUSA › BLANCO Y NEGRO copia
  los comandos.
- v0.19: en la pausa, una nube nueva dice hace cuánto se abrió la app la última vez, con burla si fue
  hace nada («¿Otra vez? La abrió hace 2 min») y decepción si llevaba horas o días sin abrirla. La
  hora ya solo sale de madrugada (12:00 a 5:59 a.m.).
- v0.18: Opciones › APPS EN EL LISTADO › ELEGIR abre la lista completa con todas las apps, ocultas
  incluidas (tenues). ✓ = sale en el listado, ⊘ = oculta; tocar una la cambia sin abrirla. Se desliza y
  la ola salta por letra como siempre. LISTO (o atrás) regresa a Opciones. Las ocultas tampoco salen en
  la búsqueda ni en favoritas.
- v0.17: las nubes con datos ya no suenan a reporte: las hace alguien que observa. Lo bueno sale con
  decepción («Qué mal… hoy iba 35 % mejor que ayer», «Llevaba 4 días bajo su promedio… ¿y ahora?») y lo
  malo con burla («40 % más que ayer… ¿y todavía quiere más?»). Varias variantes que se turnan.
- v0.16: la pausa dura 6, 10 (de fábrica) o 15 s, o **crece** (6 s las primeras 4 veces del día, 10 s
  hasta la 9ª, 15 s después). Cada app tiene un **tipo** (redes, mensajería, juegos, video, trabajo,
  compras, noticias u otra; se detecta solo o se elige en mantener › TIPO) y la última nube es una frase
  de ese tipo, sin repetir la anterior. «Esta vez no» con sol de rayos, 22 estrellas y destellos. Si
  Android bloquea el permiso de uso, Flow lleva a Info de la app para liberarlo.
- v0.15: **pausa antes de abrir** (mantener una app › ◷ PAUSA ANTES DE ABRIR; lista en Opciones › PAUSA).
  Al abrirla salen durante 5 s, sin poder saltarse, nubes de pensamiento en tercera persona: veces que
  se abrió hoy, tiempo de hoy, % contra ayer, comparación con el promedio de los 7 días anteriores, la
  hora y «¿A qué irá?». Luego MEJOR NO (no cuenta como apertura; cierra con «Esta vez no») o ABRIR.
  El tiempo y el promedio piden el acceso «Uso de apps» de Android; los datos no salen del teléfono.
- v0.14: Opciones › ABRIR AL SOLTAR (apagada por defecto): el dedo baja en un nombre, el cursor lo
  sigue y al levantar se abre esa app. En la lista completa, arrastrar sobre los nombres elige en vez
  de desplazar; con el dedo en la orilla la lista avanza sola. Soltar fuera o en la app de salida no abre.
- v0.13: Opciones › AL ABRIR UNA APP: «franja completa» (el efecto entero; la app se pide cuando la
  franja cubre la pantalla, como hasta v0.11) o «al instante» (se pide ya y la franja corre encima).
- v0.12: tocar una app la pide al instante (antes esperaba 0.4 s a que terminara la franja). Opciones
  muestra la RAM que usa el launcher y cuántas veces se redibuja por segundo en reposo. Suelta la trama
  del fondo cuando Android pide memoria; con íconos apagados ya no se cargan. «Tu fondo» pasa a llamarse
  «Color del sistema»: sigue la paleta de Android, y con wallpapers animados que no reportan colores
  (Wallpaper Engine) Android no la cambia.
- v0.11: ⚙ bajo la columna para Opciones (adiós al texto de ayuda de abajo); deslizar ↓ busca desde
  cualquier parte (en la lista completa, jalando estando hasta arriba); deslizar ↑ muestra las más
  usadas (se cuentan las aperturas desde el launcher, sin permisos extra). Menos trabajo al cambiar
  de wallpaper: los avisos de paquetes se juntan en una sola recarga y los íconos ya dibujados se
  reutilizan.
- v0.10: skin **Sakura** (rosa) y skin **Tu fondo**, que usa la paleta de Material You que Android
  saca del wallpaper (sirve también con fondos animados). Se recalcula al volver al inicio.
- v0.9: la ola ya no encasilla en una letra. Lleva a donde empieza esa letra dentro de una sola
  lista con todas las apps, que se desliza con el dedo y sigue de largo con inercia.

## Darlo a conocer
1. Capturas y un video corto en el README.
2. GitHub Releases → instalable con Obtainium y candidato a IzzyOnDroid.
3. Publicar en Reddit (r/androidapps, r/androidthemes, r/fossdroid) y XDA, leyendo sus reglas.
4. Play Store cuando haya respuesta: $25 USD, 12 testers por 14 días, formato AAB,
   targetSdk actual y política de privacidad. Sin enlaces de donativo dentro de la app.
