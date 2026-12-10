# Buses en el mapa: especificación

Cómo mostrar los buses en movimiento sobre Google Maps en la app (Kotlin + Jetpack Compose).
La lógica elegida es **"Cambia según el zoom"**: lo que se dibuja depende de qué tan cerca esté la cámara.

Prototipo animado de referencia: `prototipo_mapa/index.html` (ábrelo en un navegador y baja al teléfono **5 · Cambia según el zoom**).
Vista rápida: `vista_previa_zoom.png` (los tres niveles) y `vista_previa_imagenes.png` (carritos y burbujas).

---

## 1. Los tres niveles

| Nivel | Zoom de Google Maps | Qué se dibuja | Agrupar |
|---|---|---|---|
| **Lejos** · toda la ciudad | `zoom < 13` | Grupos con número. Un bus solo, sin grupo, es un **punto** de su color. | Sí, radio 70 dp |
| **Medio** · el barrio | `13 ≤ zoom < 16` | **Burbuja** con la cara del bus, aro de su color y flechita que indica hacia dónde va. | Sí, radio 40 dp |
| **Cerca** · la calle | `zoom ≥ 16` | **Carrito** inclinado (vista 3/4 desde arriba) con el techo pintado de su línea y **su nombre siempre visible**. | No |

- **Histéresis de 0.3:** se sube de nivel al pasar el umbral y se baja solo cuando el zoom cae 0.3 por debajo. Así los íconos no parpadean si el usuario se queda justo en el límite.
- **Cambio de nivel:** los íconos se cambian con un fundido corto (150–250 ms: opacidad y escala de 0.6 a 1).

---

## 2. Imágenes incluidas

Todas están en `imagenes/`, a **4x (1 dp = 4 px)**, en WebP con transparencia.

| Archivo | Tamaño | Tamaño en pantalla | Ancla (x, y) | Uso |
|---|---|---|---|---|
| `<linea>/carrito/carrito_00…15.webp` | 224×224 px | 56×56 dp | **(0.5, 0.574)** | Nivel cerca, una imagen por dirección |
| `<linea>/burbuja/burbuja_00…15.webp` | 288×288 px | 72×72 dp (círculo de 44 dp) | (0.5, 0.5) | Nivel medio, flechita en 16 direcciones |
| `<linea>/burbuja/burbuja_sin_rumbo.webp` | 288×288 px | 72×72 dp | (0.5, 0.5) | Nivel medio cuando no hay dirección (bus detenido sin historial) |
| `<linea>/punto.webp` | 80×80 px | 20×20 dp | (0.5, 0.5) | Nivel lejos, bus solo |
| `comunes/grupo_base.webp` | 240×240 px | 60×60 dp (círculo de 52 dp) | (0.5, 0.5) | Fondo del grupo; el número se dibuja encima en código |

Claves de línea: `veloz_patzunera`, `figueroa`, `la_esperanza`, `san_antonio`. Los colores y nombres están en `lineas.json`.

**Sobre el carrito:**
- Viene del modelo 3D de cada bus, con la cámara inclinada a 58° y en 16 direcciones cada 22.5°.
- El techo pintado es un diseño **solo para el mapa** (los buses reales no lo tienen). Sirve para distinguir cada línea desde arriba:
  - Veloz Patzunera: amarillo con flechas rojas.
  - Figueroa: rojo con círculos amarillos.
  - La Esperanza: verde azulado con franjas naranja.
  - San Antonio: mitad naranja y mitad blanco.
- El ancla 0.574 en vertical es el punto del suelo bajo el centro del bus. Con ese valor el carrito queda sobre la calle y no flotando.

---

## 3. Qué imagen usar según la dirección

```kotlin
// rumbo: grados desde el norte en sentido horario (0 = norte, 90 = este)
// bearingCamara: cameraPositionState.position.bearing
fun indiceDireccion(rumbo: Float, bearingCamara: Float): Int {
    val relativo = ((rumbo - bearingCamara) % 360f + 360f) % 360f
    return (Math.round(relativo / 22.5f) % 16)
}
```

- `carrito_00` mira hacia arriba de la pantalla (norte), `carrito_04` hacia la derecha (este), `carrito_08` hacia abajo y `carrito_12` hacia la izquierda.
- La burbuja usa el mismo índice para su flechita. La cara del bus nunca gira.
- **No uses `rotation` en el marcador del carrito ni de la burbuja.** Cada dirección es otra imagen, porque el carrito es una vista inclinada. Usa `flat = false`.
- Cuando el usuario gira el mapa, vuelve a calcular el índice con el nuevo `bearing`.

---

## 4. Nombre en cada carrito (siempre visible)

Cada carrito lleva **siempre** una etiqueta con el nombre de su línea. Nunca se oculta: es lo que le dice al usuario qué bus es cada uno.

**Diseño de la etiqueta:**

| Parte | Valor |
|---|---|
| Fondo | blanco `#FFFFFF`, esquinas de 12 dp |
| Relleno | 4 dp arriba y abajo, 8 dp a la izquierda, 10 dp a la derecha |
| Sombra | 0, 3 dp, desenfoque 8 dp, negro al 14 % |
| Punto | círculo de 8 dp con el `color` de la línea, a la izquierda del texto, separado 5 dp |
| Texto | nombre completo (`nombre` en `lineas.json`), 12 sp, ExtraBold (800), color `#1B1D22`, una línea |
| Posición normal | centrada sobre el carrito; el borde de abajo de la etiqueta queda **20 dp arriba** del ancla del bus |
| Posición alterna | centrada debajo del carrito; el borde de arriba queda **20 dp abajo** del ancla |

**Si dos etiquetas chocan, se acomodan pero no se ocultan.** Se recalcula cuando la cámara se detiene, cuando se mueven los buses (como máximo 5 veces por segundo) y cuando cambia el zoom:

1. Ordena los buses visibles por distancia al usuario. El bus seleccionado va siempre primero.
2. Para cada bus, prueba en este orden: arriba, abajo, arriba +26 dp, abajo +26 dp. Usa la primera posición que no choque con una etiqueta ya colocada ni se salga de la pantalla.
3. Si todas chocan, déjala arriba de todos modos. El que esté más cerca queda encima (mayor `zIndex`).

**Cómo hacerlo con Google Maps (recomendado):**
- Dibuja **carrito + etiqueta en un solo bitmap** y guárdalo en caché.
- Hay una versión por línea, dirección y posición de etiqueta (arriba o abajo): 4 × 16 × 2 = 128 bitmaps.
- Ajusta el ancla del bitmap combinado para que el punto del suelo del bus siga cayendo en su coordenada.
- Al cambiar la posición de la etiqueta solo se cambia el ícono del mismo marcador. El nombre nunca se separa de su carrito.

---

## 5. Agrupar (niveles lejos y medio)

- **Cómo agrupar:** en pantalla, de forma voraz, igual que el prototipo. Proyecta cada bus a píxeles con `Projection`. Un bus que cae a menos del radio (70 dp lejos, 40 dp medio) del centro de un grupo existente se une a él. Si no, empieza un grupo nuevo.
- **Un grupo de 2 o más** se dibuja con `grupo_base.webp` y su número en blanco, 14 sp ExtraBold, centrado.
- **Tamaño del círculo:** 44 dp hasta 9 buses, 52 dp de 10 a 99, 60 dp de 100 en adelante.
- **Tocar un grupo** acerca la cámara a sus buses: `LatLngBounds` con 48 dp de margen.
- **Al separarse:** los buses salen del grupo con el mismo fundido del punto 1.
- **Alternativa:** `Clustering` de `maps-compose-utils` con un render propio. Deja el radio en 40/70 dp y que no anime los cambios de posición en cada actualización.

---

## 6. Movimiento suave

- **Entre dos posiciones GPS:** interpola la posición durante el tiempo que tardan en llegar los datos. Por ejemplo, si llegan cada 5 s, el bus tarda 5 s en ir de A a B. Usa `Animatable` o `ValueAnimator` con interpolación lineal. Si tienes la línea de la ruta, avanza sobre ella en lugar de en línea recta.
- **Rumbo:** calcúlalo con dos posiciones seguidas (`SphericalUtil.computeHeading`). Suavízalo girando por el camino más corto (no de 350° a 10° dando toda la vuelta). Cambia la imagen solo cuando cambie el índice.
- **Bus detenido:** si va a menos de 1 km/h, conserva el último rumbo. Si nunca tuvo rumbo, en el nivel medio usa `burbuja_sin_rumbo`.
- **Movimiento del marcador:** actualiza `marker.position` del mismo marcador. No borres ni crees marcadores en cada actualización.

---

## 7. Orden, toque y rendimiento

- **Orden de dibujo (`zIndex`):** el que está más al sur va al frente (`zIndex = -latitud`). El bus seleccionado va siempre encima de todos.
- **Al tocar un carrito o una burbuja:** selecciona ese bus, centra la cámara y abre la card con el bus 3D que ya tiene la app.
- **Caché:**
  - Crea cada `BitmapDescriptor` una sola vez por combinación (línea, nivel, dirección, posición de etiqueta) y reutilízalo.
  - Total aproximado: 64 carritos, 128 carritos con nombre, 68 burbujas y 4 puntos.
- **Solo lo que se ve:**
  - Dibuja nada más los buses dentro de lo visible de la cámara, con 20 % de margen.
  - En el nivel lejos, solo grupos y puntos.
- **Accesibilidad:** cada marcador lleva `title` y `contentDescription`, por ejemplo: "Figueroa, va hacia el norte, llega en 4 minutos".

---

## 8. Colores por línea

| Línea | Color | Texto sobre el color | Flechita |
|---|---|---|---|
| Veloz Patzunera | `#F2C641` | `#1B1D22` | `#E0A800` |
| Figueroa | `#D21F1B` | `#FFFFFF` | `#D21F1B` |
| La Esperanza | `#00535A` | `#FFFFFF` | `#00535A` |
| San Antonio | `#EE8A2C` | `#FFFFFF` | `#EE8A2C` |

Para agregar una línea nueva se necesitan sus 16 carritos, 17 burbujas, su punto y una entrada en `lineas.json`. Si dos líneas tienen colores parecidos, el dibujo del techo y el nombre siempre visible las siguen separando.
