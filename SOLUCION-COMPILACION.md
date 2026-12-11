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
