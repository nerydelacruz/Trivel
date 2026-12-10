# Card con bus 3D: especificación técnica

Esta es la referencia para implementar en la app la card de ruta con el bus en 3D. El bus entra, se queda en movimiento, sale y luego entra el siguiente bus, y el fondo de la card cambia al color de cada uno.

La fuente de verdad es `referencia/prototipo_card.html`. Ábrelo en un navegador de escritorio para ver la animación real, que está hecha con three.js. Las imágenes de `referencia/capturas/` muestran cómo debe verse.

---

## 1. Contenido del paquete

| Carpeta | Qué hay |
|---|---|
| `modelos/normal/` | Los 4 buses en .glb con compresión **Draco** (unos 0.5 MB y 120 mil triángulos cada uno). Son los que usa la app. |
| `modelos/ligero/` | Las mismas 4 versiones con menos detalle en curvas (unos 0.3 MB y 33 mil triángulos), para celulares de gama baja. Tienen la misma jerarquía, los mismos materiales y las mismas animaciones. |
| `modelos/editable/` | Las versiones sin comprimir, para abrirlas en Blender. No van en la app. |
| `fondos/card_*.svg` | El fondo de la card de cada bus, en vector (342 × 420, radio 32). |
| `fondos/colores.json` | Los colores de cada bus: principal, claro, oscuro, acento, estelas, texto y botón. |
| `texturas/sombra_bus.png` | La sombra suave que va bajo el bus (se usa en lugar de sombras en tiempo real). |
| `texturas/halo_faro.png` | El halo del destello de los faros. |
| `referencia/prototipo_card.html` | El prototipo de la card animada. |
| `referencia/prototipo_transiciones.html` | El prototipo de la portada y de las transiciones a pantalla completa. Es opcional. |
| `referencia/visor_buses.html` | Un visor para revisar los 4 modelos y sus 11 animaciones. |
| `referencia/generador_modelos_toybus.js` | El código que genera los modelos, por si hay que rehacerlos o crear un bus nuevo. |

## 2. Modelos

- **Formato:** glTF 2.0 binario (.glb). Unidades en metros, **Y hacia arriba**, **frente hacia +Z**. El origen está en el suelo, entre los dos ejes.
- **Extensiones:** `KHR_draco_mesh_compression`, `KHR_materials_clearcoat`, `KHR_materials_emissive_strength` y, solo en Esmeralda, `KHR_texture_transform`. Filament (y por lo tanto SceneView) soporta Draco, clearcoat y texture_transform. Si `emissive_strength` no se soporta, las luces encendidas solo se ven menos intensas.
- **Tamaño:** unos 6.3 m de largo, 2.6 m de ancho con ruedas y 3.6 m de alto con la parrilla del techo.

### Jerarquía (los nombres son exactos y se repiten en los 4 buses)

```
Dorita | Esmeralda | Azul_Antigua | Norma      ← nodo raíz
└─ Orientacion                                 ← giro interno de -90°; no tocar
   ├─ Carroceria                               ← todo lo que va sobre la suspensión
   │   ├─ Carroceria_<material>…               ← mallas fijas, unidas por material
   │   ├─ Puerta_hoja_tras / Puerta_hoja_del   ← hojas de la puerta, con bisagra
   │   └─ Luz_dir_izq_del, Luz_dir_izq_tras, Luz_dir_der_del, Luz_dir_der_tras,
   │      Luz_freno_izq, Luz_freno_der         ← luces «encendidas» (escala 0.001 = apagada, 1 = encendida)
   └─ Ruedas
       ├─ Chasis
       ├─ Direccion_DI / Direccion_DD          ← giro de dirección (eje Y local)
       │   └─ Rueda_DI / Rueda_DD              ← giro de rodado (eje Z local)
       └─ Rueda_TI / Rueda_TD                  ← giro de rodado (eje Z local)
```

- **Rodar:** rotar `Rueda_*` en su **eje Z local**, con un ángulo de `-(distancia recorrida en metros) / 0.625` radianes (0.625 m es el radio de la rueda).
- **Inclinar la carrocería:** rotar `Carroceria` en su **eje Z local**. Un valor positivo sube la nariz y uno negativo la baja.
- **Rebote y salto:** sumar a la posición Y base de `Carroceria` y escalarla (Y, y X/Z por igual).

### Materiales que cambian de color

| Material | Uso |
|---|---|
| `Color_principal` | Parte baja, cofre, defensa y franjas. Es el color de la marca del bus. |
| `Color_secundario` | Parte de arriba (en Norma va también en el cofre). |
| `Color_acento` | Detalles (llamas, franjas amarillas, defensa de Norma). |
| `Color_techo` | El techo. |
| `Faro` | Lentes de los faros. Para el destello se sube su `emissive`. |

### Animaciones incluidas (clips glTF, opcionales para la card)

`Rodar` (1 s, bucle), `Reposo` (0.48 s, bucle), `Rebote` (0.7 s), `Abrir_puerta` (0.7 s), `Cerrar_puerta` (0.7 s), `Frenar` (1.1 s), `Doblar_izq` (1.6 s), `Doblar_der` (1.6 s), `Direccional_izq` (0.8 s, bucle), `Direccional_der` (0.8 s, bucle) e `Intermitentes` (0.8 s, bucle).

La animación de la card **es procedural**: se calcula cuadro por cuadro (sección 5). Los clips sirven para otras pantallas.

## 3. Capas de la card (de atrás hacia adelante)

1. **Fondo:** `fondos/card_<bus>.svg`. Mide 342 × 420 dp con radio 32 y, si la card es de otro tamaño, se escala. Los colores salen de `colores.json`. Cuando cambia el bus, los colores pasan de uno a otro con un **fundido de color de 500 ms**.
2. **Vista 3D transparente:** ocupa toda la card. Muestra el bus y la sombra `sombra_bus.png` en un plano de 3.4 × 7.4 m bajo el bus.
3. **Estelas:** 10 líneas en 2D encima de la vista 3D (sección 6).
4. **Interfaz:**
   - Arriba: los chips «Cada 15 min» y «Solo ida» (blanco al 20 %, alto 40, radio 20) y el botón blanco con la flecha (52 × 52).
   - Debajo: un ícono de ubicación con el nombre del bus y el título de la ruta en 34 sp, negrita y blanco, en dos líneas.
   - Abajo: la píldora con tres íconos, el círculo con el reloj y el texto de duración y distancia.

## 4. Cámara y luz

- **Cámara:** perspectiva con **FOV vertical de 34°** y la relación de aspecto de la card.
  - Posición: **(5, 2.1, 12.5)** en metros.
  - Mira hacia **(0.706, 1.4, -3.540)**.
  - La proyección va **desplazada** para que el bus quede abajo a la derecha: en three.js es `setViewOffset(W, H, -0.12·W, -0.19·H, W, H)`. En Filament se usa `Camera.setShift`, con unos 0.24 en horizontal y 0.38 en vertical, ajustando el signo hasta que el encuadre coincida con `referencia/capturas/card_dorita-3.png`.
- **Luz:**
  - Una iluminación ambiental de estudio neutra (IBL).
  - Una luz direccional suave desde arriba a la izquierda (dirección hacia (6, -14, -4)).
  - Tone mapping ACES/Filmic.
  - **Sin sombras en tiempo real.**

## 5. Recorrido y línea de tiempo (6.0 s por bus)

El bus avanza por una diagonal fija:

```
PF = (18, 0, -65)      PN = (-0.5, 0, 3.5)
DIR = normalizar(PN − PF) = (-0.26073, 0, 0.96541)
YAW = atan2(DIR.x, DIR.z) = -15.12°  (rotación Y del nodo raíz)
PLEN = 70.954 m        R0 = 7.5 m (pose de reposo)
posición(rem) = PN − DIR · rem       (rem = metros que faltan para llegar a PN)
```

Curvas, que son las estándar de Android:
- `LinearOutSlowIn = cubic-bezier(0, 0, 0.2, 1)`
- `FastOutLinearIn = cubic-bezier(0.4, 0, 1, 1)`
- `FastOutSlowIn = cubic-bezier(0.4, 0, 0.2, 1)`

| Tiempo | Qué pasa |
|---|---|
| **0 – 1.5 s · Entrada** | `rem = R0 + 18 · (1 − LinearOutSlowIn(t/1.5))`: el bus entra por la derecha y se detiene. La vista 3D pasa de opacidad 0 a 1 entre 0 y 0.3 s. Frenada: la nariz baja 2.5° entre 1.1 y 1.6 s (`-2.5 · sin(π · progreso)`), con luces de freno encendidas de 1.0 a 1.6 s. Las estelas aparecen con opacidad `min(1, v · 2.5)` y largo `40 + 220 · v` px, donde `v = 1 − LinearOutSlowIn`. Los textos aparecen entre 0.1 y 0.45 s. |
| **1.5 – 4.9 s · Reposo en movimiento** | `rem = R0`. Vibración del motor `0.004 · sin(55 · tiempo)` m en Y, «respiración» `0.006 · sin(2.2 · tiempo)` m y una inclinación de `0.4° · sin(2.2 · tiempo)`. **Destello doble de faros** a 0.7–0.85 s y a 0.98–1.15 s de esta fase: halo de 1.3 m (`halo_faro.png`) en cada faro, en la posición local (±0.9, 1.0, 2.95) del nodo raíz (en Norma la altura es 1.1), y `emissive` de `Faro` +2.5. **Saltito** a 1.9–2.6 s de esta fase: en los momentos 0, 0.17, 0.43, 0.69 y 1, la escala Y es 1, 0.86, 1.10, 0.96, 1; la escala X/Z es 1, 1.06, 0.96, 1.02, 1; y la altura es 0, 0, 0.20, 0.01, 0 m. Entre esos valores se suaviza con smoothstep. |
| **4.9 – 5.9 s · Salida** | `rem = R0 − 12.5 · FastOutLinearIn((t − 5.0)/0.9)`: acelera hacia la cámara. Arranque: la nariz sube 2.5° entre 4.9 y 5.2 s y la vibración aumenta. La vista 3D se desvanece de 1 a 0 entre 5.45 y 5.9 s (`FastOutSlowIn`). Estelas: aparecen entre 4.95 y 5.35 s, se alargan hasta 340 px y se recogen entre 5.45 y 5.95 s. Los textos se desvanecen entre 5.55 y 5.9 s. |
| **5.9 – 6.0 s · Cambio** | Se cambia el modelo por el siguiente bus (Dorita → Esmeralda → Azul Antigua → Norma → Dorita), se aplican sus colores al fondo con el fundido de 500 ms y se cambian los textos. Luego vuelve a empezar la entrada. |

- **Ruedas:** giran según la distancia recorrida (sección 2). En reposo quedan quietas.
- **Sombra:** sigue la posición del bus y gira con YAW.

## 6. Estelas (líneas de viento)

- **Puntos de origen:** 10 puntos alrededor de la parte trasera del bus, en coordenadas locales del nodo raíz `(x·0.95, y, -3.6)`, con estos valores (x, y, curva, retraso):
  `(1.5,0.35,+1,0) (1.55,1.25,−1,0.15) (1.5,2.2,+1,0.05) (1.3,3.05,−1,0.2) (0.5,3.45,+1,0.1) (−0.5,3.45,−1,0.25) (−1.3,3.05,+1,0.05) (−1.5,2.2,−1,0.18) (−1.55,1.25,+1,0.08) (−1.5,0.35,−1,0.22)`
- **Dirección:** cada línea va desde su punto, ya proyectado a la pantalla, hacia el punto de fuga `V`, que es la proyección del punto local `(0, 1.6, -60)`.
- **Forma:** curva cuadrática con un desvío lateral de `curva · largo · 0.12` y punta redondeada. Grosor de 3.2 px en las líneas pares y 2 px en las impares.
- **Color:** degradado del color a transparente hacia el punto de fuga. Las pares son blancas y las impares usan `estela_b` de `colores.json`. La opacidad es `0.9 · alfa`.
- **Recogida:** con `p = clamp(recogida · 1.3 − retraso)`, la línea se acorta desde el bus hacia atrás y su opacidad se multiplica por `(1 − 0.6 · p)`.

## 7. Rendimiento

- Usar la versión **normal** por defecto y la **ligera** en celulares con menos de 4 GB de RAM o una GPU antigua.
- Mantener cargado solo el bus que se ve y precargar el siguiente durante la fase de reposo.
- Pausar el render cuando la card sale de la pantalla y limitar a 30 fps durante el reposo.
- No usar sombras en tiempo real (la sombra es la textura).
- Respaldo para celulares muy débiles: mostrar una imagen fija del bus en la misma pose (se puede sacar de `referencia/capturas/`).

## 8. Datos de ejemplo de cada bus

| Bus | Ruta (ejemplo) | Frecuencia | Duración / distancia |
|---|---|---|---|
| Dorita | Antigua → Guatemala | Cada 15 min | 1 h 10 min / 45 km |
| Esmeralda | Guatemala → Chimaltenango | Cada 20 min | 1 h 20 min / 54 km |
| Azul Antigua | Antigua → Ciudad Vieja | Cada 10 min | 15 min / 6 km |
| Norma | Antigua → San Lucas | Cada 12 min | 25 min / 11 km |

Las rutas, tiempos y distancias son de ejemplo y deben reemplazarse por los datos reales de la app.
