# Entrega 2 — Expediente de verificación

[Repositorio público](https://github.com/LuisRan/NextHelp) · [Instrucciones para testers](../README.md#acceder-a-la-prueba-cerrada) · [Matriz de pruebas](pruebas.md)

## Parte 1. Scrum y PR integrados

**Tablero y sprint:** pendiente de incorporar la URL y la evidencia. La consulta de GitHub Projects para `LuisRan` no devolvió proyectos. La entrega pide el objetivo y las fechas del sprint, las tareas comprometidas, su resultado y movimiento entre Backlog, Por hacer, En progreso, En revisión y Terminado. Las tarjetas deben mostrar responsable, prioridad o estimación, estado y enlace al PR cuando corresponda. Deben incluir publicación inicial, pruebas con testers, correcciones y actualización.

| PR | Issue | Autor | Revisión | CI del PR | Merge en main (UTC) | Cambio y QA |
|---|---|---|---|---|---|---|
| [#2](https://github.com/LuisRan/NextHelp/pull/2) | [#1](https://github.com/LuisRan/NextHelp/issues/1) | LuisRan | Autorrevisión con Codex | Sin checks en GitHub | 2026-11-17 | MVP Android. [Reporte y capturas](qa/pr-2.md). |
| [#4](https://github.com/LuisRan/NextHelp/pull/4) | [#3](https://github.com/LuisRan/NextHelp/issues/3) | LuisRan | Autorrevisión con Codex | QA local y JUnit | 2026-11-17 | Granada con daño de área. [Reporte y capturas](qa/pr-4.md). |
| [#6](https://github.com/LuisRan/NextHelp/pull/6) | [#5](https://github.com/LuisRan/NextHelp/issues/5) | LuisRan | Autorrevisión con Codex | QA local y JUnit | 2026-11-17 | Cada proyectil conserva el aspecto del arma que lo disparó. [Reporte y captura](qa/pr-6.md). |

Los tres PR llevan descripciones en inglés con las cuatro secciones exigidas y cierran su issue mediante `Closes #n`. Los tres merges son posteriores al 9 de noviembre de 2026, fecha impresa en la rúbrica. La revisión independiente queda pendiente de acreditar. Los PR enlazados contienen el historial de revisión y merge; las capturas específicas para el expediente quedan pendientes.

El [PR #13](https://github.com/LuisRan/NextHelp/pull/13) agregó Android CI y tiene una [ejecución exitosa en main](https://github.com/LuisRan/NextHelp/actions/runs/45746791529). El [PR #12](https://github.com/LuisRan/NextHelp/pull/12) preparó la configuración de firma y los recursos de publicación.

## Parte 2. Lanzamiento inicial

El autor confirma que la versión inicial `0.1.0` de NextHelp ya está publicada en la prueba cerrada. Ya existen el enlace de invitación al grupo de validadores y el enlace de acceso restringido a sus miembros. Gradle declara el paquete `com.zeedatik.nexthelp` y `versionCode 1`. Queda pendiente adjuntar la evidencia de Play Console con la versión, el código, el estado y la fecha de publicación.

| Evidencia | Estado |
|---|---|
| Canal cerrado y versión inicial con fecha, estado y código visibles | Pendiente de adjuntar captura `play-cerrada-v1`. |
| Incorporación de tester | Invitación al grupo y enlace de acceso creados, según confirma el autor. Se pueden demostrar en clase con una cuenta autorizada o compartir con el docente. |
| Instalación por Play Store y tarea principal en el dispositivo | Pendiente de captura o video del flujo completo. |
| Pruebas de testers y al menos una observación | Pendiente de registrar en la matriz con dispositivo y versión. |

## Parte 3. Actualización posterior

Pendiente de acreditar el segundo lanzamiento. La evidencia debe vincular la mejora a una issue, un PR integrado, una tarjeta Scrum y el commit o la etiqueta usados para construir el AAB. Ese cambio debe describir el comportamiento anterior, el nuevo y el criterio de aceptación verificable.

En Play Console deben quedar visibles dos lanzamientos en el mismo canal cerrado. El segundo debe mantener `com.zeedatik.nexthelp`, subir el `versionCode`, cambiar el `versionName` e incluir notas con el cambio comprobable. La prueba en el dispositivo debe mostrar la instalación anterior, la actualización desde Play sin desinstalar y el resultado de la mejora con los datos previos conservados cuando aplique. Quedan pendientes el historial, las notas, la evidencia `play-actualizacion-v2` y el enlace al PR de la mejora distribuida.

## Parte 4. QA y entrega

- [Matriz de la Entrega 2](pruebas.md#entrega-2--validación-desde-google-play). Los resultados pendientes requieren una cuenta tester y ambas versiones distribuidas.
- Capturas o videos en `docs/evidencia/entrega-2/` o mediante enlaces accesibles al docente. Antes de compartir, oculta correos de testers y datos personales.
- Etiqueta `parcial-2` pendiente de publicar sobre el commit final integrado.
- Demostración de hasta diez minutos con tablero, tres PR, primera publicación, segunda publicación y actualización en el dispositivo.
