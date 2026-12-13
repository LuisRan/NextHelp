# NextHelp para Android

Proyecto de Desarrollo de aplicaciones móviles nativas, ESCOM-IPN. Ruta de idea propia. NextHelp ofrece un asistente para preguntas de reuniones y un minijuego arcade lateral. La demo del asistente y el juego pueden usarse sin Internet.

**Autor registrado:** [Luis Rangel](https://github.com/LuisRan). El proyecto se documenta como trabajo individual porque el autor reporta que no se le asignó equipo.

- [Entrega 1: idea, arquitectura, ejecución y PR](#entrega-1)
- [Entrega 2: prueba cerrada e instrucciones para testers](#entrega-2)
- [Expediente de la Entrega 2](docs/entrega-2.md)

## Entrega 1

### Idea y alcance

Durante una reunión, buscar un dato o recordar un acuerdo puede interrumpir la conversación. NextHelp permite escribir una pregunta breve desde el teléfono y recibir una respuesta en la misma pantalla. La versión Android incluye respuestas de demostración, dictado mediante el reconocedor del dispositivo, conexión opcional a una API y un arcade con récords locales. El historial de sesiones, los perfiles documentales y la transcripción continua quedan para una versión posterior.

La [ficha de idea](docs/idea.md) incluye el usuario, la hipótesis, los bosquejos, el recorrido y los criterios de aceptación. El [port móvil](docs/PORT_MOVIL.md) recoge el plan de adaptación. El [README histórico](https://github.com/LuisRan/NextHelp/blob/a501dea756d4e98e5b6a817b95c9e4630a4e1abe/README.md) conserva la arquitectura y los pasos de la aplicación original de macOS.

### Estructura y arquitectura

| Ruta | Responsabilidad |
|---|---|
| [app/src/main](app/src/main) | Cliente Android. El manifiesto declara `MainActivity` como actividad de inicio, el permiso de Internet y el icono. |
| [app/src/test](app/src/test) | Pruebas JUnit de resolución de impactos del arcade. |
| [app/build.gradle.kts](app/build.gradle.kts) | Configuración del módulo, SDK, paquete, versiones, firma y dependencias. |
| [settings.gradle.kts](settings.gradle.kts), [build.gradle.kts](build.gradle.kts) y [gradle/](gradle) | Configuración raíz, catálogo de versiones y Gradle Wrapper. |
| [docs/](docs) y [play-store-assets/](play-store-assets) | Documentación, evidencia de QA y recursos de la ficha de Play. |
| [MeetingAssistant/](MeetingAssistant) y [rag_service/](rag_service) | Aplicación original SwiftUI y servicio local de macOS. Android se compila con el módulo `app` y su integración remota se describe en el [contrato móvil](docs/mobile-api.yaml). |

```mermaid
flowchart LR
    M[MainActivity] --> H[Inicio Compose]
    H --> A[AssistantScreen]
    H --> G[ArcadeScreen]
    A --> D[demoAnswer en el dispositivo]
    A --> V[Reconocedor de voz del dispositivo]
    A -->|API opcional por HTTP| R[Servidor configurado por el usuario]
    G --> L[Estado y lógica del arcade]
    L -->|Récords| P[SharedPreferences]
```

En el dispositivo, [MainActivity.kt](app/src/main/java/com/zeedatik/nexthelp/MainActivity.kt) orquesta la navegación, la interfaz Compose y las preferencias. [ArcadeGame.kt](app/src/main/java/com/zeedatik/nexthelp/ArcadeGame.kt) contiene el estado del juego, el motor de la partida y el renderizado. AndroidX Activity Compose integra la actividad con Compose, Material 3 aporta los componentes visuales, las corrutinas ejecutan las peticiones fuera del hilo de interfaz y JUnit verifica la lógica del arcade. El modo API requiere un servidor compatible con `POST /v1/assistant/answer`. El dictado depende del servicio de voz configurado en Android.

El [archivo .gitignore](.gitignore) excluye configuración local del SDK y del IDE, cachés, compilaciones, APK y AAB generados, archivos de firma y datos privados. Las versiones de dependencias y sus fuentes se registran en [docs/licencias.md](docs/licencias.md).

[Android CI](.github/workflows/android-ci.yml) ejecuta `:app:testDebugUnitTest` con JDK 25 en Ubuntu en cada push de rama y PR, y permite ejecución manual. Guarda en caché las dependencias de Gradle y reintenta las descargas de Gradle (también respeta el límite HTTP 429) y repite la compilación hasta 3 veces; un fallo real de pruebas falla los 3 intentos. [Ejecución exitosa en main](https://github.com/LuisRan/NextHelp/actions/runs/45746791529).

### Recorrido del código: responder una pregunta

1. `MainActivity.onCreate()` monta `NextHelpApp()`. En el inicio, la acción **Asistente** cambia la página a `Page.Assistant` y abre `AssistantScreen()`.
2. Al pulsar **Responder**, `AssistantScreen()` valida la entrada. El siguiente fragmento es de [MainActivity.kt](app/src/main/java/com/zeedatik/nexthelp/MainActivity.kt).

   ```kotlin
   val prompt = question.trim()
   if (prompt.isBlank()) { status = "Escribe o dicta una pregunta para continuar."; return@Button }
   busy = true
   status = "Preparando respuesta…"
   scope.launch {
       val result = if (apiBase.isBlank()) demoAnswer(prompt) else withContext(Dispatchers.IO) { callAssistantApi(apiBase, bearer, prompt) }
       lines.add(0, result.first)
       status = result.second
       question = ""
       busy = false
   }
   ```

3. `demoAnswer()` construye una respuesta de muestra. Con un servidor configurado, `callAssistantApi()` hace el POST y transforma la respuesta o el error en una `ChatLine`. Al agregarla a `lines`, la lista Compose muestra la pregunta, la respuesta y su fuente.

Para cambiar la validación o presentación se edita `AssistantScreen()`. Para cambiar los ejemplos se edita `demoAnswer()`. Los cambios de integración remota corresponden a `callAssistantApi()` y al contrato móvil.

### Ejecutar desde un clon limpio

**Entorno de referencia:** macOS 26.6.2, Android Studio 2026.2, JDK 25.0.4 del IDE, Gradle Wrapper 9.3.1, Android Gradle Plugin 9.1.1, Kotlin 2.4.20 y SDK de compilación 36. Android 8.0 (API 26) es el mínimo de ejecución. La evidencia previa de ejecución usa un emulador Android 15 (API 35).

1. Instala Android Studio y, en **SDK Manager**, instala Android SDK Platform 36, las herramientas de compilación del SDK y **Android SDK Platform-Tools**. En **Device Manager**, crea un emulador con una imagen Android 15 (API 35), o conecta un dispositivo API 26 o posterior con depuración USB habilitada.
2. Clona el repositorio.

   ```bash
   git clone https://github.com/LuisRan/NextHelp.git
   cd NextHelp
   ```

3. Abre la raíz del clon en Android Studio. En los ajustes de Gradle, selecciona el JDK integrado del IDE (JDK 25 en el entorno de referencia) y sincroniza el proyecto.
4. Selecciona la configuración **app**, inicia el emulador o selecciona el dispositivo y pulsa **Run**.
5. Abre **Asistente**, escribe `riesgo` y pulsa **Responder**. Debe aparecer una tarjeta con **Fuente: Respuesta de muestra**. Desde Inicio, también puedes abrir **Cacería nocturna** y pulsar **INICIAR**.

Para compilar y ejecutar las pruebas unitarias desde terminal, configura `JAVA_HOME` con la ruta del JDK y `ANDROID_HOME` con la ruta del SDK si el IDE todavía no creó `local.properties`. Usa `gradlew.bat` en Windows.

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

El APK debug se genera en `app/build/outputs/apk/debug/app-debug.apk`. La demo arranca con la configuración predeterminada. En **Asistente → API** puedes configurar un servidor compatible y, si lo requiere, un token de sesión.

**Verificación del clon limpio.** El commit `622ab54` compiló el APK debug y ejecutó dos pruebas unitarias sin fallos en el entorno de referencia.

**Incidencias registradas.** En esta revisión, la terminal devolvió `Unable to locate a Java Runtime`. La ejecución se reintentó con el JDK incluido en Android Studio. El QA histórico del MVP registró advertencias en las barras del sistema y `NO-SOURCE` en la tarea de pruebas; el build debug terminó correctamente y las primeras pruebas JUnit llegaron en el PR #4. [Registro del MVP](docs/qa/pr-2.md).

### Evidencia y control de cambios

- [Captura de ejecución de Luis Rangel](docs/evidencia/entrega-1/rangel-luis-entrega1.png), [matriz de pruebas](docs/pruebas.md) e [índice de QA](docs/qa/README.md). La captura muestra la app en ejecución. Falta una toma que también muestre el IDE, la identidad de Git o el usuario del equipo, como pide la rúbrica.
- [Issue #1](https://github.com/LuisRan/NextHelp/issues/1) y [PR #2](https://github.com/LuisRan/NextHelp/pull/2), MVP Android. [Issue #3](https://github.com/LuisRan/NextHelp/issues/3) y [PR #4](https://github.com/LuisRan/NextHelp/pull/4), granada con daño de área y pruebas.
- [Etiqueta parcial-1](https://github.com/LuisRan/NextHelp/releases/tag/parcial-1) sobre `72ac420`. Los PR históricos tienen QA local y autorrevisión retrospectiva. Android CI se agregó en el [PR #13](https://github.com/LuisRan/NextHelp/pull/13), después de esos merges. La rúbrica de la Entrega 1 indica el 5 de octubre de 2026 como fecha límite y estos PR se fusionaron el 17 de noviembre de 2026 (UTC).

## Entrega 2

### Acceder a la prueba cerrada

Según confirma el autor, NextHelp `0.1.0` ya está publicada en la prueba cerrada de Google Play. El grupo de validadores ya tiene un enlace de invitación y sus miembros cuentan con un enlace de acceso a la app.

1. Abre la invitación al grupo de validadores y únete con la cuenta de Google que usas en Play Store.
2. Con esa misma cuenta, abre el enlace de participación o acceso compartido por el autor. Acepta participar si Google Play muestra esa opción.
3. Abre la ficha disponible para tu cuenta e instala **NextHelp** desde Play Store.
4. Prueba la pregunta `riesgo` en modo demo y abre una partida de **Cacería nocturna**. Registra el dispositivo, la versión instalada y lo que observaste.

**Acceso restringido.** Los enlaces se comparten con los validadores o se demuestran en clase. La ficha de Play y el enlace del grupo se entregan al docente por el medio acordado.

| Versión | Paquete | Cambios y estado |
|---|---|---|
| `0.1.0` (`versionCode 1`) | `com.zeedatik.nexthelp` | Versión inicial publicada según el autor. Incluye el asistente demo y el arcade. El código de versión proviene de Gradle. Queda pendiente adjuntar la captura de Play Console. |
| Actualización | `com.zeedatik.nexthelp` | Pendiente de acreditar. La rúbrica exige una mejora verificable, un `versionCode` mayor, un `versionName` actualizado y un segundo lanzamiento en el mismo canal cerrado. |

Cuando la segunda versión esté disponible, abre la ficha con la cuenta tester, pulsa **Actualizar** con la versión inicial todavía instalada y verifica la versión, la mejora y la conservación de los récords locales. El [expediente de la entrega](docs/entrega-2.md) enlaza PR, issues, CI y la matriz de QA, y registra la evidencia de Play pendiente.

## Uso de IA

Claude (Anthropic) se utilizó para analizar y documentar la aplicación original de macOS. Codex (OpenAI) asistió en el desarrollo Android, QA, autorrevisión, diagramas y actualización de la documentación de las entregas.
