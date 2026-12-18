# Bitácora de Trivel (todo lo conversado)

Última actualización: 2026-12-07

---

## 1. Reglas de trabajo con Claude

| Regla | Detalle |
|---|---|
| Respuestas | Cortas, visuales, en español |
| Diseño | Claude hace la UI con **DATOS DE PRUEBA** marcados |
| Lógica | Claude **NO toca** DTO, mappers ni lógica de datos. Deja ganchos `// LÓGICA:` |
| Ejecutar | Claude **NO instala ni abre** la app por terminal. El usuario usa ▶ Run en Android Studio. Claude solo compila (`./gradlew -q compileDebugKotlin`) |

---

## 2. Rutas y buses (datos de prueba)

### Tarjeta 1: Antigua Guatemala → Ciudad Guatemala (1 h 10 min, 45 km)
| Bus | Modelo / carpeta | Color mapa |
|---|---|---|
| Dorita | dorita | #1E6274 |
| Esmeralda | esmeralda | #23403F |
| **Orellana** (el bus azul) | azul_antigua | #1D4384 |
| Norma | norma | #16702E (verde, para no confundir con Figueroa) |

### Tarjeta 2: Chimaltenango → Ciudad Guatemala (1 h 15 min, 54 km)
| Bus | Carpeta | Color mapa |
|---|---|---|
| La Esperanza | la_esperanza | #00535A |
| Veloz Patzunera (texto oscuro en la tarjeta) | veloz_patzunera | #F2C641 |
| San Antonio | san_antonio | #EE8A2C |
| Figueroa | figueroa | #D21F1B |

Todos los buses son **"Ida y vuelta"**.

---

## 3. Pantalla de inicio (tarjetas 3D)

Archivos: `home/HomeScreen.kt`, `home/TarjetaBus.kt`, `home/DatosPrueba.kt`, `home/bus3d/*`

- Dos tarjetas 3D (SceneView 4.79 / Filament), **un solo motor 3D compartido** (`rememberEngine()` en HomeScreen).
- Buses 15 % más grandes: `ESCALA_BUS = 1.15f` (en `LineaTiempoBus.kt`).
- Encuadre: `CAMARA_SHIFT_X = 0.12`, `CAMARA_SHIFT_Y = -0.19`.
- Título con tamaño automático (22–34 sp, máx. 2 líneas).
- Botón negro **"Ver mapa"** (temporal) debajo de los chips → abre el mapa.

### Problemas resueltos
| Problema | Causa | Solución |
|---|---|---|
| Bus muy de frente / bajo | `ModelNode` pisaba la rotación | Pasar `rotation`/`scale` como parámetros de `ModelNode` |
| Ruedas de atrás aparecían adelante | Transformaciones de nodos hijos en cero | `it.transform = it.transform` en `buscar()` |
| Halos antes que el modelo | Dibujaba sin modelo | El Canvas no dibuja si el modelo no ha cargado |
| Modelos tardaban en aparecer | Cargaban todos a la vez | Motor compartido + carga escalonada + reloj que espera al modelo |

---

## 4. Pantalla de mapa

Archivos: `feature/mapa/ui/MapaScreen.kt`, `DatosPruebaMapa.kt`, `marcadores/IconosBuses.kt`, `marcadores/DisposicionMapa.kt`
Especificación: `diseno/mapa/ESPECIFICACION_MAPA.md`

- **Google Maps normal** con nombres de negocios visibles (para que cualquier persona sepa por dónde va el bus). Se quitó el estilo oscuro.
- Navegación simple: `core/navigation/AppNavegacion.kt` (Inicio ↔ Mapa, botón atrás regresa).
- 16 buses de prueba: 8 en Antigua, 8 en Chimaltenango.

### Niveles de zoom
| Nivel | Zoom | Se ve |
|---|---|---|
| Lejos | < 13 | Puntos de color / grupos (radio 70 dp) |
| Medio | 13 – 16 | Burbuja con flecha de dirección / grupos (radio 40 dp) |
| Cerca | ≥ 16 | "Carrito" inclinado + nombre siempre visible |

- Histéresis 0.3 (no parpadea al cambiar de nivel).
- 16 direcciones de imagen según rumbo del bus y giro del mapa.
- Los nombres nunca se ocultan: prueban arriba → abajo → arriba lejos → abajo lejos.
- Tocar un grupo hace zoom; tocar un bus lo centra (gancho `// LÓGICA:` para abrir la tarjeta 3D).

### Pendiente del mapa
- Movimiento suave con GPS real (depende de la lógica de datos del usuario).
- Probarlo en el celular (solo se compiló).
- Coordenadas de prueba son aproximadas.

---

## 5. Assets

```
app/src/main/assets/
├── models/modelos/{normal,ligero}/   ← .glb de los 8 buses
└── mapa/
    ├── lineas.json                   ← 8 líneas
    └── imagenes/<8 líneas + comunes>/ ← carrito, burbuja, punto, grupo
diseno/
├── buses-nuevos/   ← especificación y editables de los modelos
└── mapa/           ← ESPECIFICACION_MAPA.md, prototipo, vistas previas
```

---

## 6. Decisión de arquitectura: ¿una app o dos?

Usuarios: **pilotos** y **pasajeros**.

**Recomendación: dos apps en la Play Store, un solo proyecto.**

```
Play Store
├── 🚌 Trivel            → pasajeros   (com.nery.trivel)
└── 🧑‍✈️ Trivel Piloto   → pilotos     (com.nery.trivel.piloto)

Proyecto Trivel/
├── core/          ← compartido: mapa, buses 3D, colores, fuentes, servidor
├── trivel/
└── trivel-pilot/
```

Por qué dos:
- Permiso de ubicación en segundo plano solo en la app del piloto.
- Experiencia hecha a la medida de cada uno.
- Más seguridad: el pasajero no carga código de piloto.
- Apps más livianas.

Play Store:
- Una sola cuenta de desarrollador (25 USD, una vez).
- Cada app con su propio `applicationId`, página, ícono y revisión.
- La del piloto se revisa más (ubicación en segundo plano).
- Lo doble es el trabajo de tienda (fichas, políticas de privacidad, archivos), **no el código**.

**Estado (2026-12-07): HECHO `core/` + `trivel/`.** Compila. `trivel-pilot/` aún no existe.

```
core/            (librería, namespace com.nery.trivel.core)
├── core/ui/theme/Font.kt
├── home/TarjetaBus.kt, DatosPrueba.kt, bus3d/*
├── feature/mapa/**
├── res/values/font_certs.xml
└── assets/  (modelos .glb + mapa)
trivel/    (applicationId com.nery.trivel)
├── MainActivity.kt
├── navegacion/AppNavegacion.kt
└── home/HomeScreen.kt
```
- Los paquetes de Kotlin no se cambiaron (menos riesgo); solo `AppNavegacion` pasó a `com.nery.trivel.navegacion`.
- Respaldo previo: `~/Documents/Trivel-respaldo-2026-12-07.zip`.

---

## 7. Trivel Pilot — pantalla de inicio (2026-12-07)

- Módulo `trivel-pilot/` creado (`com.nery.trivel.piloto`, nombre "Trivel Piloto"). Compila.
- Pantalla `inicio/InicioPilotoScreen.kt`, basada en la referencia "AIride": fondo negro, logo **Tri**vel + "PILOTO" (al inicio en turquesa; ahora amarillo), 4 beneficios con ícono, botón "Comenzar »", "¿Ya tienes cuenta? Inicia sesión".
- **Espacio de imagen en blanco** a propósito (comentario `// IMAGEN:`).
- Textos y beneficios en `inicio/DatosPruebaInicio.kt`.
- Botones con ganchos `// LÓGICA:` en `MainActivity`.
- 2026-12-08: fondo agregado. `core/ui/bienvenida/FondoBienvenida.kt` (tono Claro/Oscuro): video `.mp4` una vez con Media3, luego queda `final_<tono>.png`; sin video si "Quitar animaciones" está activo. El piloto usa **Oscuro**. Degradado de ESPECIFICACION.md. Los textos aparecen de una vez (sin las apariciones escalonadas de la especificación).
- 2026-12-08: **color principal de Trivel = amarillo `#F2C641`** (botón, "Tri" del logo, enlace). Inicio del piloto pasado a los colores del tono oscuro.
- 2026-12-08: archivos de diseño movidos de `assets/` a `diseno/bienvenida/` (ESPECIFICACION.md, PROMPT.md, colores.json, prototipo/, modelo3d/editable/) para que no se metan en las apps.
- 2026-12-08: **Intro del piloto** `intro/IntroPilotoScreen.kt` (estilo Tesla): fondo oscuro, "TRIVEL" + "PILOT" en amarillo; letras se juntan, brillo cruza cada palabra, ~2.6 s y pasa con fundido al inicio (en `MainActivity`).

- 2026-12-08: inicio del piloto: textos aparecen con fundido **después** del video del bus (`FondoBienvenida(onTerminado=)`); se probó un carrusel de beneficios y luego **se quitaron los beneficios**.
- 2026-12-08: **Registro del piloto** `registro/RegistroPilotoScreen.kt` (solo diseño): barra de pasos a la izquierda (texto vertical, línea punteada) y panel a la derecha. Pasos (solo fotos, 2026-12-08): DPI (frente+atrás), Licencia (frente+atrás), Selfie, Tu bus (documento), ¡Todo listo!; se quitaron teléfono, campos de texto, empresa y ruta Textos en `registro/DatosPruebaRegistro.kt`. Una vista previa por paso. Se abre con "Comenzar" (`MainActivity`, enum `Pantalla`); atrás en el paso 1 regresa al inicio.
- 2026-12-08: fotos en el registro (solo diseño, `TarjetaFoto`): DPI frente+atrás (paso Tus datos), licencia frente+atrás (paso Licencia), selfie, y documento que vincula al piloto con el bus (paso Tu bus). Estado "tomada" de prueba en `FotosDePrueba`.
- 2026-12-08: **Verificación con ML Kit** (pedida por el usuario, sí es lógica): `registro/verificacion/` (`Foto`, `EstadoFoto`, `ValidadorCui`, `VerificadorDocumentos`), `RegistroPilotoViewModel`, `RegistroPiloto.kt` (cámaras). DPI/licencia/documento con el escáner de documentos de Google; selfie con la app de cámara (FileProvider `${applicationId}.fotos`). Revisa: texto del DPI + CUI válido + rostro; atrás del DPI con MRZ (IDGTM/<<<) o el mismo CUI; licencia con "LICENCIA" + rostro + mismo CUI que el DPI; licencia atrás solo revisión básica; selfie: 1 rostro, cerca, de frente, ojos abiertos. **Documento del bus: revisión manual.** "Continuar" se activa solo con las fotos del paso listas. Fotos solo en caché, no se suben.
- 2026-12-08: **Cámara propia (CameraX)** `registro/camara/CamaraFoto.kt`: la imagen solo se ve en un marco tamaño tarjeta (1.58:1, esquinas amarillas) para DPI y licencia, y en un círculo para la selfie (frontal). La foto sale recortada al marco (ViewPort). Permiso CAMERA. El documento del bus sigue con el escáner de Google. Se quitó el FileProvider.
- 2026-12-08: **Selfie con contorno en vivo**: `camara/GuiaRostro.kt` + `CamaraFoto` usa `LifecycleCameraController` y `MlKitAnalyzer` (camera-mlkit-vision). Contorno punteado de la cara (amarillo bien / rojo mal), mensajes de guía, **prueba de vida: girar la cabeza y volver al frente**, y la foto se toma **sola** tras ~0.9 s quieto (botón como respaldo en la última fase). Decisiones del usuario: captura sola, girar la cabeza, contorno punteado.
- 2026-12-08: paso Tu bus: lista sencilla de papeles que sirven (tarjeta de circulación, carta del dueño, contrato, registro DGT, carné de empresa). **Se quitó el escáner de Google**: el documento del bus usa la cámara propia con marco de hoja (vertical, 0.77). Dependencia del escáner eliminada.
- 2026-12-08: **¿Qué bus manejas?** `elegirbus/ElegirBusScreen.kt` (diseño, datos de prueba): panel oscuro a la izquierda con buscador y datos del bus elegido (BUS, RUTA, SALE) y "pico" que apunta al carrusel; franja amarilla a la derecha con carrusel vertical que se ajusta al centro, tarjetas con el **modelo 3D ligero** (`BusMiniatura3D`, un motor compartido, el del centro se mece). Buses = `busesDePrueba + busesChimaltenango` de core. Sin resultados o sin buses → imagen del bus amarillo (`final_oscuro.png`) + "Avisar el nombre del bus". Se abre al tocar "Entendido" al final del registro (`Pantalla.ElegirBus` en MainActivity).
- 2026-12-08: ElegirBus en 2 pasos: (1) pregunta en fondo negro "¿Cómo se llama el bus que manejas?" + buscador + botón Buscar (teclado se abre solo); (2) panel + carrusel **solo con los buses que coinciden** con lo buscado ("Buscaste … Cambiar"); si no coincide ninguno → bus amarillo + "Avisar el nombre del bus" / "Buscar otra vez".
- 2026-12-08: botón **"Omitir" TEMPORAL** arriba a la derecha del registro (`onOmitir`, conectado en `RegistroPiloto.kt`) que salta a ¿Qué bus manejas? para probar. **Quitar antes de publicar.**
- 2026-12-08: resultado de ElegirBus rehecho (referencia "Your Route is"): pantalla completa del **color del bus**, "Tu bus es / <nombre>", **bus 3D grande** que se sale a la derecha, "Sale de / Va a", botón cuadrado (color acento) para buscar otro + "Este es mi bus" oscuro + "No es mi bus". **Ya no hay pantalla de "no encontrado"**: si el nombre no está, es la misma pantalla en amarillo con el **bus de la bienvenida** (`busNoEncontrado`, `bus_bienvenida_ligero.glb`) y "Por confirmar". Varios parecidos → se desliza de lado (puntitos).
- 2026-12-08: ElegirBus: bus 3D completo (sin salirse de la pantalla). "Sale de" / "Va a" son **campos que abren un buscador de lugares de Guatemala** (`elegirbus/lugares/`, **Google Places SDK 6.1.0**, `setCountries("GT")`, misma llave `google_maps`; requiere activar **Places API (New)** en Google Cloud; cobra por sesión). Aplica a buses encontrados (arrancan con su ruta) y al amarillo (vacíos). "Este es mi bus" se activa con los dos lugares.
- 2026-12-08: el bus de "Tu bus es" usa **la pose de la bienvenida** (`elegirbus/BusPose3D.kt`): vista 3D a pantalla completa detrás de los textos, bus girado 90°, cámara FOV 34° mirando a (1.6, 1.1, 0.4) desde 17.2 m (ESPECIFICACION §5), con `SUBIR_BUS` para subirlo sobre los campos. Todos los modelos miden igual (3 × 6.65 m), así que sirve para cualquier bus. Se borró `BusMiniatura3D`.
- 2026-12-08: ElegirBus: campos "Sale de"/"Va a" siempre empiezan vacíos; si el bus no está, el botón es **"+ Agregar bus"** (`onAgregarBus`), que abre el **mapa** (`MapaScreen` de core, `Pantalla.Mapa` en MainActivity; atrás regresa a ElegirBus). "Este es mi bus" aún sin destino.
- 2026-12-08: **Mapa del piloto** (`trivel-pilot/.../mapa/MapaPilotoScreen.kt` + `DatosPruebaMapaPiloto.kt`), separado del mapa de pasajeros de core. Mapa con estilo oscuro, ruta amarilla, "mi bus" con halos amarillos y tarjeta negra abajo con tabs **Buses / Personas** (pastilla amarilla = elegido). Buses: pastillas con nombre; Personas: círculos amarillos con cuántas esperan. Datos de prueba en Antigua. "+ Agregar bus" abre este mapa.
- 2026-12-08: Mapa del piloto, tab **Buses**: usa los mismos íconos 3D y niveles de zoom del mapa de core (`IconosBuses`, `calcularDisposicion`: puntos → burbujas → carritos con nombre, grupos con número), con los buses de Antigua de `busesEnMapaPrueba`. Tab Personas sin cambios.
- 2026-12-09: se explicó (sin código) cómo enviar el GPS del piloto al backend: servicio en primer plano + FusedLocation cada 3–5 s + WebSocket + cola sin señal; backend guarda última posición y reparte a pasajeros. Estimado 2–3 semanas. Depende de decidir Ktor vs Spring.

## 8. GPS en vivo, backend y Play Store (2026-12-09 / 10)

### GPS del piloto → pasajeros (funcionando)
```
 Trivel Piloto ──▶ wss://trivelapi.nery.work/ws/piloto ──▶ trivel-bakend ──▶ /ws/pasajero ──▶ Trivel
 GPS cada 3 s        (JSON con busId, linea, lat, lng,      guarda la última    reparte a todos     carrito en el mapa
 (segundo plano)      rumbo, velocidad, hora)               de cada bus         (sin datos del piloto)
```
- GPS compartido en `core/.../core/gps/UbicacionGps.kt` (`UbicacionGps` con FusedLocation + `rememberMiUbicacion()` que pide el permiso).
- Dirección del servidor: `core/.../core/red/ServidorTrivel.kt` → `BuildConfig.SERVIDOR_WS`. Con ▶ Run (debug) es `ws://10.0.2.2:8080`; en la versión de Play (release) sale de `servidor_trivel=wss://...` en `local.properties`. Si falta, el empaquetado se detiene a propósito.
- **Piloto**: `servicio/ServicioUbicacion.kt` es un servicio en primer plano (tipo location) que sigue enviando con la pantalla bloqueada, con la notificación "Ruta en curso" y el botón "Terminar ruta". Envía con `inicio/EnvioUbicacion.kt` (OkHttp). Arranca al entrar al mapa y se detiene al salir (girar el celular no cuenta). No usa "ubicación todo el tiempo".
- **Mapa del piloto**: botones circulares arriba, ‹ regresar (vuelve a ElegirBus) y ⏻ apagar (punto amarillo = compartiendo). ⏻ abre la ventana `mapa/ApagarUbicacion.kt` (referencia EcoRide, en negro y amarillo, con un solo botón "Apagar geolocalización"). Apagado, ⏻ queda gris y al tocarlo se enciende sin preguntar. El tab Buses todavía usa **buses de prueba** (`busesMapaPiloto`).
- **Pasajeros** (`core/.../mapa/ui/MapaScreen.kt`): buses en vivo con `rememberBusesEnVivo()` (`BusesEnVivo.kt`). El punto azul, el círculo y la cámara usan el GPS real, y el botón "Mi ubicación" centra en el pasajero. Las líneas sin carrito propio (el piloto escribió otro nombre) salen con el carrito amarillo y su nombre (`lineaGenerica`, campo `LineaMapaPrueba.carpeta`).
- El piloto elige su bus en ElegirBus; `MainActivity` pasa `nombreBus` al mapa, y ese nombre se convierte en la clave de la línea ("Dorita" → "dorita").

### Backend `trivel-bakend` (Spring Boot 4.2, Java 21)
- Carpeta `~/Documents/trivel-bakend`, repo https://github.com/nerydelacruz/Trivel-backend. Sigue la estructura del curso platzi-play: `domain/{dto,repository,service}`, `persistence/UbicacionMemoriaRepository` (en memoria por ahora), `web/controller/UbicacionController` (GET `/buses`), `web/websocket/{PilotosHandler,PasajerosHandler,WebSocketConfig}`.
- Cuando el piloto se desconecta, el servidor manda `{"busId":…,"fuera":true}` y el bus desaparece.
- Publicado en **Azure App Service** con GitHub Actions (el workflow se cambió de Maven a Gradle). Dominio **https://trivelapi.nery.work**, con WebSockets probados de punta a punta.

### Play Store (beta)
- Firma: `firma/trivel-upload.jks` + `firma/keystore.properties` (**fuera de git; guardar copia**). Play App Signing activado.
- Paquetes: `com.nery.trivel` (Trivel) y `com.nery.trivel.piloto` (Trivel Piloto). No se pueden cambiar.
- Versiones: Trivel **0.0.3 (3)**, Trivel Piloto **0.0.3 (3)**. En cada subida se sube `versionCode` (+1).
- Empaquetar: `./gradlew :trivel:bundleRelease :trivel-pilot:bundleRelease` → `*/build/outputs/bundle/release/*.aab`. Gradle con 4 GB (con 2 GB daba OutOfMemory).
- Prueba interna con la lista de correos "Testers Trivel". Las advertencias de "desofuscación" y "símbolos nativos" se pueden ignorar.
- Para **producción** (aparecer en búsquedas), la cuenta personal necesita una **prueba cerrada con 12+ testers inscritos 14 días seguidos** (cuentan desde que se une el tester 12) y después solicitar el acceso.

### Pendientes / por decidir (2026-12-08)
- **Apariciones de textos** del inicio del piloto, una por una al final del video (sección 4 de `diseno/bienvenida/ESPECIFICACION.md`): no hechas, ofrecidas.
- ~~Backend~~ → decidido: **Spring Boot** aparte (`trivel-bakend`), ver sección 8.
- **Antes de testers / producción (2026-12-10):** agregar en Google Cloud el SHA-1 de *Integridad de la app* de cada app a la llave de Maps (si no, el mapa sale gris); política de privacidad; Seguridad de los datos; declaración de servicio en primer plano de ubicación (con video); ícono propio (hoy es el robot de Android); quitar el botón **"Omitir"** del registro.
- **Siguiente técnico:** que el mapa del piloto muestre los buses reales; token del piloto (para que nadie mande posiciones falsas); filtrar por ruta; guardar historial en PostgreSQL; movimiento suave de los carritos.
- **Peso de la app:** ~63 MB en debug, sobre todo por el código de Lucide y las librerías 3D. Se reduce activando la optimización (R8) en la versión para la tienda.
- Mapa: Claude explicó que `core/` tiene las **piezas** del mapa; cada app arma su propia pantalla. Hoy `MapaScreen` completo está en core; cuando exista el mapa del piloto, la parte de pasajero se pasa a `trivel/`.

### Cómo cambiar entre apps
En Android Studio, en el selector junto a ▶ Run: `trivel` (pasajeros) o `trivel-pilot` (pilotos). Las dos quedan instaladas a la vez en el celular porque tienen distinto `applicationId`.

## 9. Diseño piloto + paleta y mapa por región en pasajeros (2026-12-11)

### Trivel Piloto
- **Intro**: logo con "Tri" amarillo + "vel" blanco y "PILOTO" debajo (`intro/IntroPilotoScreen.kt`).
- **Bienvenida ("Comenzar")**: ya no usa video. Es 3D completo (`inicio/BusBienvenida3D.kt`): el bus entra manejando desde la izquierda y frena, el velo oscuro se aclara, parpadean los faros y se encienden los foquitos del visor. Luego queda en bucle con el motor vibrando, las ruedas girando y un vaivén suave. Lleva brillo (bloom), halos en los faros y luces laterales turquesa/naranja. Si el celular tiene las animaciones apagadas, se salta la entrada.
  - Rechazado: el bucle 2D sobre la imagen y la transición video→3D, porque el corte se veía brusco.
- **ElegirBus**: se quitaron los campos "Sale de / Va a", "No es mi bus" y el botón ‹. El bus 3D (`BusPose3D.kt`) tiene faros con halo, brillo y micas ámbar/rojas que laten.
- **Permisos** (`permisos/PermisosPilotoScreen.kt`, nueva): 1) ubicación precisa (obligatoria) y 2) notificaciones. El paso pendiente se anima para atraer el toque de personas mayores (pulso, onda y "👆 Toca aquí").
  - Decidido: NO pedir "ubicación siempre", porque el servicio en primer plano basta. Tampoco hay paso de batería por ahora.
  - Flujo: ElegirBus → Permisos (si faltan) → Mapa.
- **Mapa del piloto**: se quitó la línea amarilla de prueba. La tarjeta de abajo tiene borde amarillo, arranca **minimizada** (solo los tabs) y se maximiza con la flecha, arrastrando o tocando un tab.
  - Tab **Personas**: avatares apilados dentro del tab y la lista de conectados dentro de la misma tarjeta (tiempo conectado y metros, estilo oscuro con acentos amarillos). Datos de prueba en `pasajerosConectadosPrueba`.
  - Tab **Buses**: lista con la foto del carrito de cada línea.
  - Código: `mapa/ListaPersonas.kt`.

### Trivel (pasajeros)
- **Paleta central** `core/.../core/ui/theme/ColoresTrivel.kt` (amarillo #F2C641, negro, blanco y sus variantes, con reglas de contraste). Las **cards de buses NO se tocan**.
- **Inicio**: bloque amarillo arriba (perfil, campana, título, buscador y filtro). Se quitaron los chips y "Ver mapa": solo quedan las cards.
- **La flecha ↗ de cada card** abre el mapa de su región (`RegionMapa` en `DatosPruebaMapa.kt`): Antigua (Dorita, Esmeralda, Orellana, Norma) y Chimaltenango (Figueroa, Veloz Patzunera, La Esperanza, San Antonio).
- **Mapa por región** (`MapaScreen(region)` + `PanelBuses.kt`):
  - Botón ‹ arriba; el zoom y "mi ubicación" a la derecha.
  - Panel blanco abajo con dos modos:
    - Mosaico de líneas con foto: la elegida en amarillo. Filtra el mapa y encuadra esos buses.
    - Lista con chips, ordenada por distancia y con "A X min" estimado a 20 km/h. Tocar un bus hace zoom sobre él.
  - `PRUEBA_SI_NO_HAY_PILOTOS = true`: si no hay pilotos conectados en la región, se ven buses de prueba. **Ponerlo en false antes de producción.**

## 10. Login con Google en las dos apps (2026-12-16 / 17)

### Qué se hizo
- **Pedido:** "solo quiero que el login sea funcional para ingresar con Google". El backend **todavía no valida** la cuenta.
- **Código compartido** en `core/.../core/login/`, usado por las dos apps:
  - `Sesion.kt`: recuerda quién ingresó (SharedPreferences "sesion", no se copia a otro teléfono en el respaldo).
  - `LoginGoogle.kt`: ventana de Google con Credential Manager, sin Firebase.
  - Logo `ic_google.xml`.
  - El ID va en `local.properties`: `google_web_client_id=…apps.googleusercontent.com`.
- **Trivel (pasajeros):**
  - `trivel/.../login/LoginScreen.kt`: bus de bienvenida + botón blanco "Continuar con Google". Sin sesión no se entra.
  - El inicio muestra el **nombre real**; al tocar el círculo del perfil se ve el correo y "Cerrar sesión".
- **Trivel Piloto:**
  - "¿Ya tienes cuenta? **Inicia sesión**" abre Google → "¿Qué bus manejas?".
  - Con sesión guardada: Intro → "¿Qué bus manejas?" (se salta el inicio).
  - El ‹ de "¿Qué bus manejas?" pregunta "¿Cerrar sesión?".
  - **"Comenzar" (registro) sigue sin pedir Google.** Por decidir si el registro debe pedir la cuenta.

### Google Cloud (mismo proyecto que Maps, número 22077768890)
| Cliente | Tipo | Para qué |
|---|---|---|
| Trivel | Android | `com.nery.trivel` + SHA-1 de pruebas (▶ Run) |
| Trivel Sha-1 Play Store | Android | `com.nery.trivel` + SHA-1 de Play |
| Cliente Web | Aplicación web | Su ID va en `local.properties` (sirve para las dos apps) |
| **Falta:** Trivel Piloto (2) | Android | `com.nery.trivel.piloto` + SHA-1 de pruebas y SHA-1 de Play del piloto |

- SHA-1 de pruebas (Mac): `29:91:0C:26:9A:58:C8:88:6E:97:FA:3B:42:E1:88:CE:AA:A4:65:0B`.
- SHA-1 de Play: Play Console → *Protected with Play → Play Store protection → Manage Play app signing* → **clave de firma de la app** (no la de subida `EB:43…`). Cada app tiene el suyo.
- En el cliente Web, los "Orígenes de JavaScript" y las "URI de redireccionamiento" se dejan **vacíos**.
- `local.properties` es solo de la Mac: **no va en Azure ni en GitHub**. Cuando el backend valide el login, Azure necesitará el mismo ID Web (nunca el secreto).

### Error que pasó
- "No se completó el ingreso" = Google rechazó la app antes de mostrar las cuentas.
- Causa: en `local.properties` estaba el ID del cliente **Android**, no el **Web**. Se creó el cliente Web y se corrigió.
- Si vuelve a pasar: SHA-1 equivocado, cliente en otro proyecto, correo que no está en *Usuarios de prueba* (pantalla de consentimiento en "Prueba"), o falta esperar a que Google active el cliente.
- **Ver el error exacto:** Android Studio → Logcat → elegir el teléfono → filtro `tag:LoginGoogle`.

### Versiones para Play Store
- **Trivel 0.0.6 (código 6):** login con el ID Web correcto. La 0.0.4 y la 0.0.5 llevaban el ID Android (no sirven). El código 4 ya estaba usado en Play: un código queda usado desde que se sube el archivo, aunque no se publique.
- **Trivel Piloto 0.0.4 (código 4):** con "Inicia sesión". No va a funcionar en Play hasta crear el cliente Android del piloto con su SHA-1 de Play (no hace falta reempaquetar).
- **Acceso a la app** (Play Console): dar un **Gmail de prueba nuevo**, sin verificación en dos pasos (no la cuenta personal), más instrucciones en inglés. Se llena una sola vez; hace falta para prueba cerrada y producción.
- **Llave de Maps:** se cambió por una nueva (2026-12-16), en `local.properties` → `google_maps` (las dos apps la usan). La vieja **no se borra** hasta que los testers actualicen las dos apps. Si se restringe por app: los dos paquetes con su SHA-1 de pruebas y de Play, y permitir Maps SDK for Android + Places API (New).

### Pendiente
- Probar el login en un teléfono (las dos apps). Todavía no está confirmado.
- Crear los clientes Android del piloto.
- Backend: validar el `idToken` de Google y dar un token propio de Trivel.
- Decidir si "Comenzar" (registro del piloto) pide Google.
- Para producción: eliminar cuenta (Play lo exige), política de privacidad y Seguridad de los datos (ahora con nombre y correo).
- Lint del piloto: 2 errores que ya estaban antes (`remember` que devuelve Unit en `BusBienvenida3D.kt:127` y `BusPose3D.kt:92`).
