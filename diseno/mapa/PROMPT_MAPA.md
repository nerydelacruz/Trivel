# Prompt para la IA que programa la app

Copia y pega esto en la otra IA junto con la carpeta `Buses en el mapa`.

---

Estoy haciendo una app Android en Kotlin con Jetpack Compose y Google Maps (`maps-compose`). Muestra en el mapa los chicken buses de Guatemala en movimiento. Necesito que implementes los marcadores de los buses siguiendo **exactamente** `ESPECIFICACION_MAPA.md`, que viene en esta carpeta.

**Lo que tienes:**
- `imagenes/`: los íconos ya hechos, a 4x (1 dp = 4 px), en WebP con transparencia. Cópialos a `app/src/main/assets/mapa/` respetando las carpetas.
- `lineas.json`: nombre, colores y archivos de cada línea. Léelo al iniciar; no escribas los colores a mano en el código.
- `prototipo_mapa/index.html`: prototipo animado. El teléfono **5 · Cambia según el zoom** es la referencia de cómo debe verse y moverse, y el teléfono **D** muestra cómo se acomodan los nombres.
- `vista_previa_zoom.png` y `vista_previa_imagenes.png`: capturas de referencia.

**Lo que debe hacer:**
1. **Tres niveles según el zoom, con histéresis de 0.3:**
   - Lejos (`zoom < 13`): grupos con número y puntos de color.
   - Medio (`13 ≤ zoom < 16`): burbuja con la cara del bus y una flechita en 16 direcciones.
   - Cerca (`zoom ≥ 16`): carrito inclinado en 16 direcciones.
2. **Dirección:** elige la imagen con `indiceDireccion(rumbo, bearingCamara)` de la especificación. No gires los marcadores con `rotation` y usa `flat = false`. El ancla del carrito es (0.5, 0.574).
3. **Nombre en cada carrito, siempre visible:**
   - Es una etiqueta blanca con un punto del color de la línea y el nombre en 12 sp ExtraBold.
   - Nunca se oculta. Si choca con otra, se acomoda debajo del carrito o un poco más arriba o abajo, con la regla de la sección 4.
   - Dibuja carrito + etiqueta en un solo bitmap y guárdalo en caché.
4. **Agrupar en pantalla** en los niveles lejos (radio 70 dp) y medio (radio 40 dp). Tocar un grupo acerca la cámara a sus buses.
5. **Movimiento suave:** interpola la posición entre una actualización GPS y la siguiente. Calcula el rumbo con `SphericalUtil.computeHeading` y suavízalo por el camino corto. Reutiliza los mismos marcadores en vez de borrarlos y crearlos.
6. **Al tocar un carrito o una burbuja,** abre la card del bus con su modelo 3D, que ya existe en la app.
7. **Rendimiento:** cachea cada `BitmapDescriptor` y dibuja solo los buses visibles, con 20 % de margen.

**Cómo quiero que lo entregues:**
- Un `BusMarkerLayer` composable que reciba `List<BusEnVivo>` (id, clave de línea, lat, lng, rumbo, velocidad, timestamp), la posición del usuario y el bus seleccionado.
- Un `BusIconCache` que cree y guarde los bitmaps.
- Un `BusClusterer` con el agrupado en pantalla.
- Datos de prueba con 8 buses moviéndose por calles de la Ciudad de Guatemala, para poder verlo sin servidor.

El techo pintado de los carritos es un diseño solo para el mapa; no lo cambies. Si algo de la especificación no se puede hacer igual con Google Maps, dime qué y propón la alternativa más parecida antes de cambiarlo.
