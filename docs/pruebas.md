# Matriz de pruebas Android

## Entrega 1 — QA de los PR Android

Entorno de las verificaciones visuales: emulador Android 15 / API 35. Las pruebas JUnit se ejecutaron en la JVM del equipo de desarrollo. Los reportes enlazados indican el commit exacto, los comandos y los datos empleados.

| ID | Caso y pasos | Resultado esperado | Resultado observado y evidencia |
|---|---|---|---|
| AND-01 | En el clon del PR #2, ejecutar `./gradlew assembleDebug`. | Se genera el APK debug. | Build exitoso. [Log y reporte](qa/pr-2.md). |
| AND-02 | Abrir el Asistente, dejar la API sin configurar y enviar `riesgo`. | Aparece la respuesta de muestra con fuente. | Se mostró la respuesta sobre dependencia de un servicio externo y la fuente de muestra. [PR #2](qa/pr-2.md). |
| AND-03 | Desde Inicio, abrir Cacería nocturna y pulsar **INICIAR**. | Se muestran los controles y empieza la partida. | Se mostró la vista horizontal y apareció el mensaje «¡Avanza! Los enemigos ya vienen.». [PR #2](qa/pr-2.md). |
| AND-04 | Ejecutar la prueba JUnit de granada con dos enemigos y un jefe dentro del radio. | Daño de área, 2 HP menos para el jefe y 20 puntos. | La prueba pasó. [PR #4](qa/pr-4.md). |
| AND-05 | Ejecutar la prueba JUnit de disparo directo con un enemigo fuera del alcance. | El proyectil sigue en vuelo y no cambia el puntaje. | La prueba pasó. [PR #4](qa/pr-4.md). |
| AND-06 | Disparar un Rayo y cambiar a Granada antes del impacto. | El proyectil conserva su apariencia original. | El proyectil seguía siendo cian con Granada seleccionada. [PR #6](qa/pr-6.md). |

**Repetición desde un clon limpio:** el 29 de noviembre de 2026 se ejecutó `./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain` sobre `622ab54`, con macOS 26.6.2, SDK 36 y JDK 25.0.4. Se generó el APK y pasaron las dos pruebas de `ArcadeGameTest`. La [ejecución de GitHub Actions](https://github.com/LuisRan/NextHelp/actions/runs/45746791529) comprueba también las pruebas unitarias de ese commit.

## Alcance aún no verificado

Quedan pendientes la prueba con un backend real, el dictado del dispositivo y los resultados de testers externos. En el PR #2, la tarea `testDebugUnitTest` terminó `NO-SOURCE`. La granularidad de impactos se cubre con dos pruebas unitarias desde el PR #4.

## Cobertura pendiente de la Entrega 1

Para completar la matriz inicial, falta registrar resultados de entrada vacía o inválida, rotación o recreación, uso sin red y texto ampliado. En cada caso se debe anotar el dispositivo o API, los pasos, el resultado esperado y el observado. Los defectos reproducidos se registran como issues.

## Entrega 2 — Validación desde Google Play

Esta sección registra los casos de la distribución cerrada. La versión, el dispositivo/API y la evidencia de cada fila se completan al ejecutar el caso con una cuenta tester. El QA Android de arriba corresponde a compilaciones locales de los PR.

| ID | Versión | Dispositivo/API | Pasos | Resultado esperado | Observado y evidencia |
|---|---|---|---|---|---|
| PLAY-01 | Inicial | Pendiente | Unirse al grupo, abrir la ficha con la misma cuenta e instalar desde Google Play. | Play permite instalar y NextHelp abre. | Pendiente. |
| PLAY-02 | Inicial | Pendiente | Abrir Asistente, enviar `riesgo`, volver a Inicio y abrir una partida. | Aparece una respuesta de muestra y el arcade empieza al pulsar **INICIAR**. | Pendiente. |
| PLAY-03 | Inicial | Pendiente | En Asistente, vaciar el campo y pulsar **Responder**. | Aparece el aviso de entrada vacía y la lista de respuestas queda igual. | Pendiente. |
| PLAY-04 | Inicial → actualización | Pendiente | Registrar versión instalada, abrir Play Store y pulsar **Actualizar** sin desinstalar. Abrir la app y cotejar la versión. | Aumenta la versión y la app abre sin fallos críticos. | Pendiente. |
| PLAY-05 | Actualización | Pendiente | Repetir los pasos del criterio de aceptación de la issue vinculada al segundo lanzamiento. | Se reproduce el cambio descrito en las notas de versión. | Pendiente de definir el cambio y ejecutar. |
| PLAY-06 | Inicial → actualización | Pendiente | Conseguir un récord antes de actualizar y revisar el puntaje y el ciclo después de abrir la actualización. | Se conservan los récords locales. | Pendiente. |
