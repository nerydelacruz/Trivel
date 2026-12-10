# Pantalla de bienvenida: el bus despierta

Es la pantalla que se ve al abrir la app. Un chicken bus amarillo aparece en un estudio en penumbra y "despierta" en unos 3.5 segundos, como en la presentación de un carro: se encienden los faros, luego las lucecitas de colores de la visera, una luz lo recorre y al final aparecen los textos y el botón.

Hay dos tonos con la misma animación: **claro** (fondo crema amarillo) y **oscuro** (fondo gris carbón). Usa el que decidas para la app, o los dos según el tema del teléfono.

Prototipo de referencia: `prototipo/index.html`. Ábrelo en un navegador con internet; los botones Claro y Oscuro cambian el tono.

---

## 1. Qué trae el paquete

| Carpeta / archivo | Qué es |
|---|---|
| `video/bienvenida_claro.mp4`, `video/bienvenida_oscuro.mp4` | La animación del bus, **sin textos ni botón**: 720×1560, 24 fps, 3.6 s, H.264, sin sonido |
| `imagenes/final_claro.png`, `imagenes/final_oscuro.png` | El último cuadro de cada video (720×1560) para dejarlo fijo al terminar |
| `imagenes/fondo_claro.png`, `imagenes/fondo_oscuro.png` | El estudio vacío, sin el bus (720×1560), por si el bus se dibuja en 3D en tiempo real |
| `modelo3d/normal/bus_bienvenida.glb` | El bus en 3D (470 KB), con las mismas 11 animaciones de los otros buses |
| `modelo3d/ligero/bus_bienvenida_ligero.glb` | Versión liviana (225 KB) para teléfonos sencillos |
| `modelo3d/editable/bus_bienvenida.glb` | Sin comprimir, para editarlo en Blender |
| `colores.json` | Colores del bus y de los dos tonos de la pantalla |
| `prototipo/` | La pantalla animada en HTML, como referencia |

---

## 2. Cómo armarla (recomendado: video + textos nativos)

1. **Fondo de toda la pantalla:** el color `fondoFinal` del modo, para que no haya un salto si el video tarda en cargar.
2. **Video encima, a pantalla completa** (`ContentScale.Crop`, anclado arriba al centro). Con Media3/ExoPlayer: una sola vez, sin sonido, sin controles, sin bucle.
3. **Al terminar el video:** se queda el último cuadro. Si el reproductor no lo mantiene, muestra `final_<modo>.png` en el mismo lugar.
4. **Encima van el degradado, los textos y el botón,** hechos en Compose y con las apariciones de la sección 4.
5. **Si el teléfono tiene "Quitar animaciones" activado:** muestra directo `final_<modo>.png` con todo visible, sin video.

El video ya tiene la luz, el reflejo en el piso y el brillo de las luces. Así se ve igual en todos los teléfonos y pesa poco.

---

## 3. Línea de tiempo de la animación

| Tiempo | Paso | Qué pasa |
|---|---|---|
| 0.00–0.35 s | 1. Estudio en penumbra | Solo una luz de contorno detrás del bus deja ver su silueta |
| 0.35–0.80 s | 2. Se encienden los faros | Parpadeo: prende 0.35, apaga 0.41, prende 0.48, apaga 0.53, prende fijo 0.60 |
| 0.85–1.40 s | 3. Lucecitas de la visera | Las 21 lucecitas se prenden una tras otra de izquierda a derecha, 22 ms entre cada una |
| 1.40–2.20 s | 4. Barrido de luz | Una luz pasa por encima del bus de atrás hacia adelante y revela la pintura |
| 2.00–2.70 s | 5. Luces de color a los lados | Contorno turquesa `#18C6D1` y naranja `#FF7A2F`, muy suaves, reflejados en el piso |
| 2.40–3.30 s | 6. Ya vivo | Sube la luz general, el fondo se aclara y la cámara termina de acercarse |
| 2.20–3.40 s | Textos | Aparecen el degradado, los textos y el botón (sección 4) |

Toda la animación usa curvas suaves (smoothstep). La cámara se acerca durante los 3.4 s con salida suave (ease-out cúbico).

---

## 4. Textos, botón y apariciones

**Medidas** (en dp/sp, para una pantalla de 390 dp de ancho):

| Elemento | Medidas |
|---|---|
| Margen lateral | 31 dp |
| Título | "Tu camioneta, / a tiempo." · Poppins ExtraBold (800) · 44 sp · interlineado 1.02 · a 78 dp del borde de arriba |
| Subtítulo | "Buses en vivo, rutas / y llegadas al minuto." · Poppins Regular · 16 sp · 10 dp debajo del título |
| Puntos de colores | 8 círculos de 9.4 dp, separados 5.5 dp, 13 dp debajo del subtítulo, con `puntosDeLineas` de `colores.json` |
| Funciones | 3 filas a partir de 511 dp desde arriba, separadas 14 dp · círculo de 43 dp con ícono de 19.5 dp · título Poppins SemiBold 16.4 sp · descripción Poppins Regular 12.9 sp |
| Botón "Comenzar" | 58.5 dp de alto, esquinas de 31 dp, a 62 dp del borde de abajo · Poppins Bold 18.7 sp · 3 flechitas que se iluminan una tras otra en bucle de 1.2 s |
| Enlace | "¿Ya tienes cuenta? **Inicia sesión**" · 14 sp · centrado · a 27 dp del borde de abajo |

**Colores por modo:** están en `colores.json` (`modos.claro` y `modos.oscuro`). En claro el botón es negro con flechas amarillas; en oscuro, amarillo con texto negro.

**Degradado para que se lean los textos:** va de arriba hacia abajo, con el color `degradadoTexto` del modo:

| Posición | Opacidad |
|---|---|
| 0 % | 75 % (oscuro) / 80 % (claro) |
| 24 % | 0 % |
| 52 % | 0 % |
| 66 % | 78 % (oscuro) / 82 % (claro) |
| 100 % | 95 % (oscuro) / 96 % (claro) |

El degradado aparece entre los 2.2 y los 3.0 s.

**Apariciones:** cada elemento sube 10 dp y pasa de opacidad 0 a 1 en 0.45 s.

| Elemento | Empieza a aparecer |
|---|---|
| Título, subtítulo y puntos | 2.55 s |
| Función 1 | 2.80 s |
| Función 2 | 2.92 s |
| Función 3 | 3.04 s |
| Botón | 3.20 s |
| Enlace | 3.32 s |

Los textos son de ejemplo; cámbialos por los definitivos y conserva los tiempos.

---

## 5. Opción en 3D en tiempo real (si no quieres video)

Usa `fondo_<modo>.png` como fondo y dibuja `bus_bienvenida.glb` encima con SceneView/Filament, con fondo transparente.

**Cámara y bus:**
- Bus girado 90° en Y, con el frente hacia +X.
- Cámara con campo de visión vertical de 34°. Mira al punto (1.4, 0.95, 0.4) desde 19.5 m en la dirección (0.72, 0.06, -0.69) normalizada, y se acerca hasta mirar a (1.6, 1.1, 0.4) desde 17.2 m.
- El bus queda en 3/4 de frente, cortado por la derecha.

**Mapeo de tonos:** `ToneMapper.PBRNeutral`; si no está disponible, `Linear`.

**Luces que se animan desde código:**
- **Faros:** material `Faro`, emisivo `#FFF3D6`. Su intensidad va de 0.2 a 2.4 siguiendo el parpadeo de la sección 3, más un spot pequeño por faro apuntando al piso.
- **Lucecitas:** materiales `Foquito_00` a `Foquito_20`, cada uno con su color. Pasan de emisivo 0.25 a 1.1, en orden de 00 a 20, una cada 22 ms desde 0.85 s.
- **Repaso:** cada 5 s, una ola recorre las lucecitas (sube hasta 2.3 y regresa), para que la pantalla no se sienta congelada.

**Luz general:**
- Ambiente: en claro sube de 0.12 a 1.0; en oscuro, de 0.03 a 0.26.
- Luz principal: arriba al frente, 1.5 (oscuro) / 2.0 (claro), desde 1.7 s.
- Contorno detrás: azulado, de 0.15 a 1.05.

**Motor en marcha:** después de 0.6 s el cuerpo del bus sube y baja 6 mm (ciclo de 0.24 s). También sirve la animación `Reposo` del GLB.

Sin reflejo en el piso ni brillo (bloom), esta opción se ve más simple que el video. Por eso el video es la recomendada.

---

## 6. El bus

- **Carrocería:** amarillo `#F2C230` brillante, como de pintura nueva (clearcoat).
- **Detalles en negro `#1B1D22`:** ceja sobre el parabrisas, franja de las ventanas, canastera y defensa.
- **Parte baja y rines:** gris muy oscuro `#2C2F35`.
- **Cromo:** solo en la parrilla y los marcos de las ventanas.
- **Lucecitas:** 21 en la visera, en 8 colores que se repiten.
- **Sin rótulos ni letreros:** es el bus "insignia" de la app y no es de ninguna línea.
- **Animaciones del GLB:** las mismas 11 de los otros buses (Rodar, Reposo, Rebote, Abrir_puerta, Cerrar_puerta, Frenar, Doblar_izq, Doblar_der, y las de luces). Sirven si el bus se usa en otra parte de la app.
