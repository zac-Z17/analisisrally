# Centinel: app Android nativa

Es la versión Android del prototipo web (`../prototipo-web/index.html`), hecha con **Kotlin y Jetpack Compose**. Tiene las mismas pantallas, textos y colores, y usa el mismo protocolo de mensajes. Por eso **la app y la página web se entienden entre sí**: por ejemplo, un Centinela con la app puede avisarle a un Receptor que usa la página.

## Descargar la versión de prueba

Escanea el QR con el celular o abre el enlace. Es **permanente**: siempre descarga la última versión publicada.

<img src="qr_descarga.png" width="180" alt="QR para descargar Centinel">

**Enlace:** https://github.com/zac-Z17/analisisrally/releases/latest/download/Centinel-prueba.apk

Versiones anteriores: [centinel-android-v0.2.0](https://github.com/zac-Z17/analisisrally/releases/tag/centinel-android-v0.2.0) y [sentinel-android-v0.1.0](https://github.com/zac-Z17/analisisrally/releases/tag/sentinel-android-v0.1.0).

### Llave de firma de Centinel (desde la 0.3.0)

Desde la versión 0.3.0 la app se firma con la llave propia **`centinel-firma.jks`** (alias `centinel`). La tiene el equipo y **no se sube al repositorio**: `.gitignore` ignora los archivos `*.jks`. Todas las versiones nuevas deben firmarse con ella; si no, Android no las instala encima y hay que desinstalar y volver a vincular.

Firmar un APK ya compilado (desde la carpeta de `build-tools` del SDK de Android):

```bash
apksigner sign --ks centinel-firma.jks --ks-key-alias centinel --out Centinel-prueba.apk app/build/outputs/apk/debug/app-debug.apk
```

La contraseña la pide al firmar. Guárdenla junto a la llave, en un lugar privado (no en el repo ni en grupos públicos).

### Publicar una versión nueva (para que el QR la descargue)

Háganlo **siempre desde la misma computadora**. Android solo acepta la actualización si el APK está firmado con la misma llave que la versión instalada, y la llave de depuración es distinta en cada computadora. Si cambia la llave, hay que desinstalar la app y volver a vincular los equipos.

1. Suban `versionCode` y `versionName` en `app/build.gradle.kts`.
2. Compilen, y **fírmenlo con `centinel-firma.jks`** (ver arriba) con el nombre fijo `Centinel-prueba.apk`:
   - Windows: `gradlew.bat assembleDebug`, luego `copy app\build\outputs\apk\debug\app-debug.apk Centinel-prueba.apk`
   - Mac o Linux: `./gradlew assembleDebug`, luego `cp app/build/outputs/apk/debug/app-debug.apk Centinel-prueba.apk`
3. Publíquenla como **versión normal, no preliminar**, para que el enlace permanente la encuentre:
   ```bash
   gh release create centinel-android-v0.3.0 Centinel-prueba.apk --title "Centinel Android 0.3.0" --notes "Colores del logo: negro, azul y amarillo." --latest
   ```
   También se puede hacer en GitHub → Releases → *Draft a new release*: suban el archivo, **no marquen «Set as a pre-release»** y dejen marcado «Set as the latest release».
4. En cada celular: escaneen el QR, descarguen e instalen **encima** de la app que ya tienen. Se conservan el hogar y los equipos vinculados.

**Al instalarla:**
1. Abre el archivo descargado y permite «instalar apps de este origen».
2. Si Play Protect avisa que la app es desconocida, toca «Instalar de todas formas».
3. Al abrirla, acepta las notificaciones y toca «No optimizar la batería».

**Nombre y logo:** desde la versión 0.2.0 la app se llama **Centinel** y usa el logo de la «C» en hexágono. El nombre interno del paquete sigue siendo `ni.uni.nanobots.sentinel`: así la versión nueva se instala encima de la anterior sin perder el hogar vinculado (si se compila en la misma computadora, con la misma llave de depuración).

## Qué resuelve frente al prototipo web

| Límite del prototipo web | En la app |
|---|---|
| El Centinela debía tener la pantalla encendida y la página abierta | Un **servicio en primer plano** con `PARTIAL_WAKE_LOCK` lee los sensores **con la pantalla apagada** |
| Los receptores debían tener la página abierta | El mismo servicio escucha las alertas **con la app cerrada** y abre la pantalla roja **sobre la pantalla de bloqueo** |
| Sin temperatura | Lee la temperatura de la batería y avisa si pasa del máximo configurado («Avisar si pasa de 45 °C») |
| La sirena no sonaba con el celular en silencio | La sirena suena por el canal de **alarma**, que no se silencia con el timbre |
| Al reiniciar el celular había que volver a abrir la página | Vuelve a arrancar sola al encender el celular |

**Sin cámara ni micrófono:** el QR se lee con *Google Code Scanner*, que no pide permiso de cámara.

## Cómo compilar

**Requisitos:**
- JDK 17 o superior;
- Android SDK 35;
- Android Studio, o solo las herramientas de línea de comandos.

```bash
cd sentinel/android
./gradlew assembleDebug        # APK en app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # 37 pruebas: detector, calibración, horario, protocolo, vinculación, red
```

**Para instalarla en un celular con depuración USB:**

```bash
./gradlew installDebug
```

- `local.properties` (con la ruta del SDK) no se sube al repositorio. Android Studio lo crea solo.
- La versión de prueba (*debug*) acepta un servidor de mensajes por `http`, para usar el relay local de `prototipo-web/pruebas`. La versión final (*release*) solo acepta `https`.

## Arquitectura

Es una arquitectura limpia por capas. El dominio no depende de Android: es Kotlin puro y se prueba sin celular.

```
ni.uni.nanobots.sentinel
├─ domain/                    ← reglas del negocio (sin Android)
│  ├─ modelo/                 Config, Equipo, Alerta, Mensaje (protocolo), EstadoApp
│  ├─ reglas/                 Detector, Calibrador, Horario, Umbrales: funciones puras con pruebas
│  ├─ puertos/                interfaces: Mensajeria, AlmacenEstado, Efectos, FuenteSensores, Reloj
│  └─ hogar/                  RepositorioEstado (única fuente de verdad), Coordinador (protocolo),
│                             Vinculador (código de 6 números), Vigilante (sensores → detector → alerta)
├─ data/                      ← implementaciones de los puertos
│  ├─ json/                   codificadores con validación de todo lo que llega por la red (= limpiarCfg)
│  ├─ red/NtfyMensajeria      POST + flujo JSON de ntfy, con reconexión automática
│  ├─ local/AlmacenDataStore  DataStore
│  └─ sensores/               acelerómetro lineal (o con gravedad filtrada) + giroscopio
├─ servicio/                  ServicioHogar (primer plano), sirena (AudioTrack), vibración,
│                             notificaciones, arranque al encender el celular
├─ di/Contenedor              inyección de dependencias manual (una instancia de cada cosa)
└─ ui/                        Compose + ViewModels (flujo de datos en una sola dirección)
   ├─ tema/                   paleta, tipografías (Sora, Inter, JetBrains Mono) e íconos Lucide
   ├─ comp/                   componentes: Tarjeta, Boton, Chip, Interruptor, Anillo, QR…
   ├─ inicio/                 bienvenida, crear hogar y unirse
   ├─ receptor/               5 pestañas (Inicio, Equipos, Horario, Vecinos, Alertas) y paneles
   ├─ sentinela/              pantalla negra, gráfica en vivo, calibración de 3 pasos, ajustes con PIN
   ├─ vecino/                 pantalla del vecino de confianza
   └─ alarma/                 ¡INTENTO DE ENTRADA! a pantalla completa
```

**Cómo viaja una alerta:**

1. `FuenteSensoresAndroid` entrega las lecturas.
2. `Vigilante` se las pasa al `Detector`.
3. `Coordinador.emitirEvento()` la envía por `Mensajeria` (ntfy).
4. En el receptor, `Coordinador.alMensaje()` recibe el mensaje y llama a `Efectos.mostrarAlarma()`.
5. Se ven la notificación a pantalla completa y `AlarmaActivity`, y suena la sirena.

**Decisiones:**
- **El protocolo y el algoritmo son copias exactas del prototipo.** Están en `sentinel/README.md`, sección 4. Las pruebas `CodecTest` y `DetectorTest` lo comprueban.
- **Inyección manual en vez de Hilt:** el proyecto es pequeño, así compila más rápido y es más fácil de leer.
- **Un solo `EstadoApp` en un `StateFlow`:** las pantallas, el servicio y la red ven siempre lo mismo.
- **Mensajes validados a mano con `JsonObject` (sin reflexión):** si un campo viene mal, se usa el valor por defecto, igual que `limpiarCfg()`.

## Pruebas

| Prueba | Qué comprueba |
|---|---|
| `DetectorTest` | Apertura, golpe muy fuerte, forcejeo (3 golpes en 4 s), espera de 20 s, vibración leve, modo prueba |
| `CalibradorTest` | Los 3 pasos y sus límites (`clamp`) |
| `HorarioTest` | La noche pertenece al día en que empieza, la pausa, los modos manuales y el próximo inicio |
| `CodecTest` | Lee mensajes del prototipo web, hace la ida y vuelta de todos los tipos y rechaza la basura |
| `CoordinadorTest` | Alarma sin repetidos, vecinos pausados, gana la configuración más nueva, se ignoran las órdenes viejas, «¿Qué fue?» y **vincular un Centinela y recibir su alerta de punta a punta** |
| `NtfyMensajeriaTest` | El POST y la lectura del flujo de ntfy, contra un servidor falso |

## Pendiente

- **Probar en celulares reales viejos:** algunos fabricantes (Xiaomi, Huawei, Tecno) cierran los servicios aunque estén en primer plano. Hay que pedir «no optimizar batería» (la app ya lo pide) y, en algunos, activar el «inicio automático».
- **Wifi local sin internet** (`NsdManager` + socket): no está hecho; hoy todo pasa por ntfy.
- **Notificaciones push con FCM:** serían mejores que una conexión abierta para los receptores, pero requieren un servidor propio.
- **APK de versión final (*release*):** hace falta una llave de firma, que **no se sube al repositorio**.

## Licencias de terceros

- **Íconos:** Lucide (ISC).
- **Tipografías:** Sora, Inter y JetBrains Mono (SIL Open Font License 1.1), incluidas en `app/src/main/res/font/`.
