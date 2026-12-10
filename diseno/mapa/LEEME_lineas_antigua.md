# Buses en el mapa: las 4 líneas que faltaban

Este paquete trae **Dorita, Esmeralda, Azul Antigua y Norma**. Complementa a `Buses en el mapa.zip` (Veloz Patzunera, Figueroa, La Esperanza y San Antonio).

## Cómo agregarlas

1. Copia las 4 carpetas de `imagenes/` dentro de `imagenes/` del paquete anterior (en la app: `app/src/main/assets/mapa/`).
2. Agrega las 4 entradas de `lineas.json` a la lista `lineas` del `lineas.json` anterior. Quedan 8 líneas.
3. No hay que cambiar código: la especificación (`ESPECIFICACION_MAPA.md` del paquete anterior) es la misma.

## Qué trae cada línea

Todas las imágenes van a 4x (1 dp = 4 px), en WebP con transparencia, con el mismo tamaño y ancla que las otras 4.

- `carrito/carrito_00…15.webp`: carrito inclinado con techo pintado, en 16 direcciones (00 = norte, cada 22.5° en sentido horario). Tamaño 224 px = 56 dp. Ancla (0.5, 0.574).
- `burbuja/burbuja_00…15.webp`: cara del bus con aro de color y flechita en 16 direcciones. Tamaño 288 px = 72 dp. También `burbuja_sin_rumbo.webp`.
- `punto.webp`: punto de color para el nivel lejos. Tamaño 80 px = 20 dp.

El nombre de cada carrito va siempre visible, como en las otras líneas: etiqueta blanca, punto del color de la línea y el nombre en 12 sp ExtraBold.

## Techo pintado (solo para el mapa)

| Línea | Color de la línea | Techo |
|---|---|---|
| Dorita | `#1E6274` | Verde petróleo con franjas diagonales beige |
| Esmeralda | `#23403F` | Verde oscuro con llamas rojas y amarillas |
| Azul Antigua | `#1D4384` | Azul con un rombo crema |
| Norma | `#16702E` | Verde fuerte con una franja roja a lo largo |

Norma usa su verde como color de línea para que no se confunda con Figueroa, que es rojo.
