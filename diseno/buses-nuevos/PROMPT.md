# Prompt para implementar la card con bus 3D

Copia y pega esto en la otra IA junto con la carpeta completa del paquete.

---

Necesito que implementes en mi app Android (Kotlin + Jetpack Compose) una **card de ruta con un bus en 3D animado** que rota entre 4 buses. Te entrego todos los recursos listos; **no uses imágenes estáticas del bus**, porque la animación se hace en tiempo real con los modelos 3D.

**Recursos (en la carpeta adjunta):**
- `modelos/normal/*.glb`: los 4 buses (La Esperanza, Veloz Patzunera, San Antonio y Figueroa) en glTF 2.0 con compresión Draco. Cada uno trae sus colores reales y sus detalles pintados en texturas dentro del mismo archivo. Hay una versión liviana en `modelos/ligero/` para celulares de gama baja.
- `fondos/card_*.svg` y `fondos/colores.json`: el fondo vectorial de la card y los colores de cada bus.
- `texturas/sombra_bus.png` (sombra bajo el bus) y `texturas/halo_faro.png` (destello de faros).
- `ESPECIFICACION.md`: la especificación completa, con jerarquía de nodos, cámara, luz, recorrido, línea de tiempo con curvas y estelas. **Síguela al pie de la letra.**
- `referencia/prototipo_card.html`: el prototipo funcionando en three.js, que es el resultado esperado. Ábrelo en un navegador y úsalo como guía; sus valores son los mismos de la especificación. `referencia/capturas/` tiene cómo debe verse cada bus.

**Qué construir:**
1. Un composable `BusRouteCard` de 342 × 420 dp con radio 32, con estas capas:
   - el fondo SVG del bus actual (convertido a VectorDrawable o dibujado en un `Canvas` de Compose), con un fundido de color de 500 ms al cambiar de bus;
   - una vista 3D **transparente** con **SceneView** (basado en Filament) que carga el .glb;
   - un `Canvas` de Compose encima, para las 10 estelas;
   - la interfaz de la card: chips, botón con flecha, nombre del bus, título de la ruta y la fila inferior con íconos, duración y distancia.
2. La cámara (FOV vertical de 34°, posición y punto de mira) y el desplazamiento de proyección que indica la especificación, para que el bus quede abajo a la derecha como en las capturas.
3. La animación **procedural** de 6.0 s por bus: entrada en diagonal con frenada, reposo en movimiento (vibración, respiración, destello de faros y saltito), salida hacia la cámara con desvanecimiento y estelas, y luego el cambio al siguiente bus. Se controla moviendo los nodos `Carroceria`, `Rueda_*` y `Luz_freno_*` y el material `Faro`, cuadro por cuadro, con las curvas de Android indicadas.
4. La rotación de buses: La Esperanza → Veloz Patzunera → San Antonio → Figueroa → La Esperanza. Los textos de la card cambian con cada bus (por ahora con los datos de ejemplo de la especificación).

**Reglas de rendimiento:**
- Sin sombras en tiempo real: usa la textura de sombra.
- Usa el tone mapping **PBR Neutral** de Filament (no ACES ni Filmic), para que los colores de cada bus se vean iguales a los reales.
- Mantén cargado solo el bus visible y precarga el siguiente durante la fase de reposo.
- Pausa el render cuando la card no esté en pantalla y limita a 30 fps en reposo.
- Usa la versión `ligero` en celulares con menos de 4 GB de RAM.

**Criterios de aceptación:**
- Visualmente, la card coincide con `referencia/capturas/` y con el prototipo: encuadre, colores, tiempos y estelas.
- La animación corre fluida en un celular de gama media.
- Cambiar el color principal de un bus (material `Color_principal`) se puede hacer desde el código.
- Si algo de la especificación no se puede hacer exactamente igual con SceneView o Filament, avísame y propón la alternativa más cercana antes de cambiarla.
