# Prompt para la IA que programa la app

Copia y pega esto en la otra IA junto con la carpeta del paquete.

---

Estoy haciendo una app Android en Kotlin con Jetpack Compose sobre los chicken buses de Guatemala. Necesito la **pantalla de bienvenida**. Impleméntala siguiendo **exactamente** `ESPECIFICACION.md`, que viene en esta carpeta.

**Lo que tienes:**
- **`video/`:** la animación del bus en dos tonos, claro y oscuro (720×1560, 3.6 s, sin textos).
- **`imagenes/`:** el último cuadro de cada video y el fondo del estudio sin bus.
- **`colores.json`:** los colores de cada tono. Léelo o pásalo a un objeto de tema; no escribas los colores sueltos en el código.
- **`modelo3d/`:** el bus en GLB, por si después lo usamos en 3D.
- **`prototipo/index.html`:** la referencia de cómo se ve y en qué momento aparece cada cosa.

**Lo que debe hacer:**
1. **Fondo:** `fondoFinal` del tono.
2. **Video:** encima, a pantalla completa (`ContentScale.Crop`, anclado arriba), reproducido una vez con Media3/ExoPlayer, sin sonido, sin controles y sin bucle. Al terminar se queda el último cuadro; si el reproductor no lo mantiene, muestra `final_<tono>.png`.
3. **Textos y botón:** encima del video, hechos en Compose. Van el degradado, el título, el subtítulo, los 8 puntos de colores, las 3 funciones con ícono, el botón "Comenzar" con las flechitas animadas y el enlace "¿Ya tienes cuenta? Inicia sesión". Usa las medidas, colores y tiempos de aparición de la sección 4; los tiempos se cuentan desde que arranca el video.
4. **Fuente:** Poppins (Google Fonts), pesos 400, 600, 700 y 800.
5. **Tono:** el claro por defecto, con una opción para cambiar al oscuro desde el tema.
6. **Accesibilidad:** si el sistema tiene las animaciones desactivadas, muestra `final_<tono>.png` con todo visible desde el inicio. El botón debe medir al menos 48 dp de alto y tener su descripción para lectores de pantalla.
7. **Navegación:** "Comenzar" lleva al registro o al mapa; "Inicia sesión" lleva al inicio de sesión. Déjalos como callbacks.

**Lo que quiero que entregues:**
- `WelcomeScreen(tono: TonoBienvenida, onComenzar: () -> Unit, onIniciarSesion: () -> Unit)`.
- Un `WelcomeVideo` que maneje la reproducción y el último cuadro.
- Los colores de `colores.json` como tema.
- Un `@Preview` de cada tono con todo visible.

No cambies el video ni la animación. Si algo de la especificación no se puede hacer igual en Compose, dime qué y propón lo más parecido antes de cambiarlo.
