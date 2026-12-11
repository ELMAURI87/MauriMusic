# MauriMusic — cómo se solucionó la compilación en GitHub (2026-12-11)

Versión compilada: **0.5.10-mauri.3** (versionCode 29), logo hexagonal y pantalla de inicio nuevos.
Repo: `ELMAURI87/MauriMusic`, rama `maurimusic-custom`, workflow `.github/workflows/build.yml` («Build debug APK»).
Ejecución que funcionó: run 48883071086, commit `97b85f7`, artefacto `app` con `MauriMusic.apk` (93.973.512 bytes, MD5 `ce80d3c139ddafc94c634d49f1951a30`, firma v2 verificada, paquete `com.mauridev.maurimusic.debug`).

## Causas de los fallos (ninguna era del logo ni de la pantalla de inicio)

1. **Token de GitHub sin escritura.** El token fine-grained leía el repo pero devolvía
   `403 Resource not accessible by personal access token` al subir. Solución: en el token,
   Repository access = solo `MauriMusic` y en **Repository permissions** (no Account):
   **Contents: Read and write** y **Actions: Read and write**, regenerar y pegar el nuevo
   solo en el enlace seguro. Ojo: cambiar archivos de `.github/workflows/` exige además el
   permiso **Workflows: Read and write**; sin él, subir un workflow da 403 al crear el tree.
2. **`Malformed root json` en `processFossDebugGoogleServices`** (run 48880493803).
   El workflow decodifica el secreto `GOOGLE_SERVICES` sobre `app/google-services.json`;
   como el secreto está vacío/no válido, el archivo quedaba vacío y el plugin de Google
   Services (activo porque `assembleDebug` cuenta como build «full») fallaba.
   Solución aplicada: se añadió al repo un `app/google-services.json` de relleno válido
   (proyecto `maurimusic-placeholder`, paquetes `com.mauridev.maurimusic` y
   `com.mauridev.maurimusic.debug`). Si algún día se configura el secreto real en base64,
   el paso de decodificación lo **añade** al final del archivo: conviene entonces borrar el
   de relleno o cambiar el `>>` por `>` en el workflow (requiere permiso Workflows).
   Nota: con el JSON de relleno, Firebase Analytics/Crashlytics no reportan a un proyecto real.
3. **`Failed to read key debug from store ... Tag number over 30 is not supported`**
   en `packageFullDebug` (run 48881085899, el del correo a Mauricio, commit `573a112`).
   El secreto `KEYSTORE` tampoco es un keystore válido y el workflow forzaba firmar el
   debug con `app/music-debug.jks` mediante variables de entorno en `app/build.gradle.kts`.
   Solución aplicada: se quitó el bloque `signingConfigs.debug` que leía esas variables;
   ahora se firma con el keystore debug estándar que genera Android. Consecuencia: esta APK
   debug tiene otra firma que builds anteriores con keystore propio; si ya había una debug
   instalada con otra firma, hay que desinstalarla antes. No afecta a una futura release.
4. **Fallo transitorio de resolución de plugins** (run 48882701379): Hilt no se encontró en
   los repositorios. Se relanzó el mismo commit sin cambios y compiló.

Los avisos de Node 20 / setup-java v4 obsoletos son solo advertencias, no la causa.

## Cómo compilar la próxima vez

1. Subir los cambios a la rama `maurimusic-custom` (push con un token con Contents write,
   o desde la web de GitHub). El push por API con token no disparó el workflow en esta
   ocasión; lanzarlo a mano: Actions → «Build debug APK» → Run workflow → rama
   `maurimusic-custom`, o por API `POST /actions/workflows/<id>/dispatches` con
   `{"ref":"maurimusic-custom"}` (necesita Actions write).
2. Esperar el run (unos 9 minutos: `assembleDebug lintFullDebug testFullDebugUnitTest`).
3. Descargar el artefacto `app` y verificar la APK (badging, firma, MD5) antes de entregar.
4. Recordar: es build **debug** (paquete `com.mauridev.maurimusic.debug`, etiqueta
   «MauriMusic Debug»), se instala junto a la versión normal sin pisarla.

## Cierre inmediato al abrir v0.5.10-mauri.3 (2026-12-11) y arreglo en mauri.4

Mauricio instaló la APK debug mauri.3 y se cerraba de inmediato al abrirla.
No se pudo reproducir aquí (sin teléfono ni logcat), así que se corrigió la
causa más probable introducida por nuestros cambios de compilación: la APK
entregada es la variante **full**, que incluye Firebase
(Analytics/Crashlytics/Perf/RemoteConfig) y se inicializa sola al arrancar
(`FirebaseInitProvider`) con el `google-services.json` **de relleno**
(proyecto `maurimusic-placeholder`, app id y API key inventados). Esa
inicialización con un proyecto no real es el sospechoso principal de un
cierre antes de pintar la primera pantalla; el splash (JPEG 1200×1200 en
`drawable-nodpi`) y el tema azul noche se revisaron y no presentan causa.

Arreglo en **0.5.10-mauri.4** (versionCode 30), mínimo y reversible:
- `app/src/full/AndroidManifest.xml` (solo variante full; en el manifiesto
  principal el lint falla con MissingClass en la variante foss): meta-data que desactivan la recogida de
  Analytics/Crashlytics/Performance y `tools:node="remove"` sobre
  `FirebaseInitProvider` y `AppMeasurementInitProvider`, para que Firebase
  no se auto-inicialice con el proyecto de relleno.
- `app/src/full/.../utils/Utils.kt`: `reportException` envuelto en
  `runCatching`, para que Crashlytics sin inicializar nunca tumbe la app.
- Si algún día se configura el secreto real `GOOGLE_SERVICES`, quitar el
  bloque del manifiesto para reactivar Firebase.

Si mauri.4 siguiera cerrando, pedir a Mauricio captura del mensaje de
cierre y si llega a verse la pantalla de inicio (logo) antes de cerrarse;
con eso se acota si el fallo es antes o después de la primera pantalla.

## mauri.5: splash no visible y búsqueda sin resultados

- Splash: la capa Compose dependía de `rememberSaveable` (podía restaurarse ya oculta) y solo existía tras componer la UI principal. Ahora el fondo de ventana (`@drawable/splash_window`, imagen completa sobre azul noche) se ve desde el primer instante, y la capa Compose usa `remember`, `zIndex(10f)` y 2,5 s con fundido.
- Búsqueda: los clientes InnerTube eran de oct/nov 2024 (WEB_REMIX 1.20241015). Actualizados WEB_REMIX 1.20260213.01.00, WEB 2.20260213.00.00, ANDROID 21.03.38 e IOS 21.03.1. Locale con respaldo gl=ES/hl=es si el sistema no da país/idioma. Los errores de búsqueda ya no son silenciosos: se muestra «No se pudo buscar: …» con botón Reintentar, y un resumen vacío ya no provoca NPE.
- Si aun así no encuentra: iniciar sesión en Ajustes de la app y revisar país de contenido en Ajustes > Contenido; YouTube puede exigir sesión/PO token según región/IP.
- Diseño 3D mauri.5: tema azul noche forzado en Theme.kt (superficies azules con volumen por contenedores, primario cian, secundario dorado, terciario esmeralda, esquinas redondeadas grandes), créditos «Creado por Mauricio Flores» en Acerca de. El primer intento falló en AAPT por color literal en layer-list; se usa shape rectangle con solid.

## mauri.6: búsqueda rota por Firebase Performance (2026-12-11)

Mauricio buscó «tego» en mauri.5 y la app mostró «No se pudo buscar:
com.google.firebase.perf.config.RemoteConfigManager». Causa raíz: el plugin
`com.google.firebase.firebase-perf` instrumenta el bytecode de OkHttp; cada
petición de red (búsqueda InnerTube) llamaba a Firebase Performance, que sin
Firebase inicializado (auto-inicio desactivado en mauri.4 y
google-services.json de relleno) lanzaba el error y tumbaba la búsqueda.

Arreglo en **0.5.10-mauri.6** (versionCode 32), eliminación completa y reversible:
- `app/build.gradle.kts`: ya no se aplican los plugins google-services,
  crashlytics ni firebase-perf, y se quitaron las dependencias
  `fullImplementation` de Firebase (bom, analytics, crashlytics, config, perf).
  ML Kit y OpenCC se quedan.
- `build.gradle.kts` raíz: fuera los classpath de esos plugins.
- `app/src/full/.../utils/Utils.kt`: `reportException` solo imprime en local.
- Borrados `app/src/full/AndroidManifest.xml` (ya no hay providers que quitar)
  y `app/google-services.json` de relleno (el workflow lo recrea desde el
  secreto, pero sin plugin se ignora).
- Resultado: ninguna clase `com.google.firebase` entra en la APK, así que
  búsqueda y reproducción no pueden romperse por Firebase.
- Para reactivar Firebase algún día: restaurar plugins y dependencias,
  poner el secreto real `GOOGLE_SERVICES` y quitar este arreglo.

- Nota mauri.6: al quitar Firebase, `TranslationHelper` (ML Kit) perdió la dependencia transitiva `kotlinx-coroutines-play-services` (`kotlinx.coroutines.tasks.await`); se añadió explícita en `fullImplementation`.

## mauri.7: reproducción NPE y firma debug estable (2026-12-12)

Mauricio buscó en mauri.6, encontró «Punto Y Aparte» de Tego Calderón, pero al
reproducir salía «ERROR_CODE_IO_UNSPECIFIED: Source error: Unexpected
NullPointerException» en 0:00.

Causa: `YouTube.player()` aceptaba la primera respuesta con estado OK aunque
sus formatos de audio no trajeran URL (formatos SABR / con PO token llevan
`url == null`). Después `MusicService` hacía `format.url!!` (y
`contentLength!!`) y ExoPlayer mostraba el NPE como error de fuente.
Comprobado contra la API real el 2026-12-12: VISIONOS e IOS devuelven URLs
directas; ANDROID_MUSIC pide login; otros clientes pueden dar OK sin URL.

Arreglo en **0.5.10-mauri.7** (versionCode 33):
- `YouTube.player()`: solo se acepta una respuesta OK con al menos un formato
  de audio con URL directa; los formatos sin URL se descartan de la respuesta.
  Orden de clientes: VISIONOS, ANDROID_VR (nuevo, 1.61.48), IOS,
  ANDROID_MUSIC (con login si hay cookie), ANDROID, y TVHTML5+Piped de reserva.
  Si ningún cliente da stream, se devuelve la última respuesta para mostrar
  su motivo, sin NPE.
- VISIONOS actualizado a la identidad que hoy devuelve URLs directas sin PO
  token: User-Agent Safari y osVersion 26.5.23O471. `Context` gana
  `androidSdkVersion` para ANDROID_VR.
- `MusicService`: nunca elige un formato sin URL (ni por itag guardado),
  `contentLength` y codecs sin `!!`, y error claro «sin stream» si no hay URL.

### Firma: cada compilación firmaba distinto; ahora estable

Huellas SHA-256 del certificado de las APK entregadas (todas «Android Debug»
generadas al vuelo en GitHub, cada una distinta, por eso Android no dejaba
instalar encima sin desinstalar):

- mauri.3: `f90dcc394f7acbf47938d2a2629f7211cf04de606498161c8a56d727959bdf37`
- mauri.4: `95d39dd7e67053a5e377887a46d5f721c22ec57ab941960bea6dcb3403ac60d8`
- mauri.5: `c7895ad8d9d30ea635cb407f0f28f7cd9c625e916b41702810a0734e5859e166`
- mauri.6: `c4aa0e9921da38dffc16f2ffdf4a86e52e99039f50e06527b86ac2191439a281`

Desde mauri.7 hay keystore debug propio del proyecto:
`app/maurimusic-debug.jks` (alias `maurimusic-debug`, contraseña
`maurimusic-debug`, CN=MauriMusic Debug, O=Mauricio Flores, C=ES, RSA 2048,
10.000 días), configurado en `signingConfigs.debug` de `app/build.gradle.kts`.
Es firma **debug**, no una clave de producción; no usarla para publicar.
Huella SHA-256 estable:
`951dc8599f6178e11ccb5458b95008fbeb0321d7a6c355af76dc03629f068dd8`

Consecuencia: mauri.7 **no** se instala encima de mauri.6 (firma distinta):
hay que desinstalar la MauriMusic Debug anterior **una sola vez** e instalar
mauri.7. Desde mauri.7 en adelante todas comparten firma y se instalan encima
sin desinstalar, conservando datos y ajustes. No borrar ni regenerar
`app/maurimusic-debug.jks`: si se pierde, vuelve el problema.

## mauri.8: diseño 3D contrastado y apartado Vídeos (2026-12-12)

Mauricio confirmó que mauri.7 ya funciona («Excelente») y pidió diseño
profesional 3D muy estético con colores contrastados, y un apartado para
buscar y reproducir vídeos usando la misma información de búsqueda.

- Diseño: paleta azul noche/cian luminoso/dorado/esmeralda del logo con
  contraste alto (texto blanco sobre superficies azules, texto oscuro sobre
  cian/dorado) en `Theme.kt`; componentes reutilizables `Mauri3DCard` y
  `Mauri3DButton` (degradado, brillo, borde cian, sombra con volumen) en
  `ui/component/Mauri3D.kt`; barra inferior con superficie azul elevada y
  mini reproductor con degradado, borde cian, sombra y esquinas redondeadas.
- Vídeos: nueva pestaña «Vídeos» en la navegación principal
  (`Screens.Videos`, ruta `videos`, pantalla `VideosScreen.kt`). Busca con
  `YouTube.search(query, FILTER_VIDEO)` (el filtro Vídeos que ya existía en
  InnerTube) y muestra miniatura, título, canal/artista y duración en
  tarjetas 3D. Al tocar un vídeo se reproduce dentro de la app con ExoPlayer
  y `SurfaceView`, controles play/pausa, barra de progreso, cerrar y pantalla
  completa (apaisado). La música se pausa al empezar el vídeo.
- Streams de vídeo: nuevo `YouTube.videoPlayer()` en InnerTube, misma ruta de
  clientes que mauri.7 (VISIONOS, ANDROID_VR, IOS, ANDROID_MUSIC, ANDROID),
  aceptando solo respuestas OK con URL directa: formato muxed audio+vídeo
  (hasta 720p) o vídeo+audio adaptativos unidos con `MergingMediaSource`.
  Sin URLs nulas, sin NPE y sin Firebase.
- Versión 0.5.10-mauri.8, versionCode 34. Firma debug estable de mauri.7 sin
  cambios (`app/maurimusic-debug.jks`): se instala encima de mauri.7.
