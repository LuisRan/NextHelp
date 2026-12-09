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
| Canal cerrado y versión inicial con fecha, estado y código visibles | [Captura de Play Console](evidencia/entrega-2/play-cerrada-v1.png): canal alpha con la versión `0.1.0 - Prueba cerrada` y su fecha. |
| Incorporación de tester | Invitación al grupo y enlace de acceso creados, según confirma el autor. Se pueden demostrar en clase con una cuenta autorizada o compartir con el docente. |
| Instalación por Play Store y tarea principal en el dispositivo | **Parcial.** [Captura](evidencia/entrega-2/play-instalacion-instalada.jpg) de la app instalada desde la prueba cerrada en un teléfono Android con la cuenta tester. Falta captura o video de la tarea principal. |
| Pruebas de testers y al menos una observación | Observación OBS-01 registrada en la [matriz](pruebas.md#observaciones-de-testers) y en la [issue #38](https://github.com/LuisRan/NextHelp/issues/38). Faltan los resultados de las demás pruebas. |

## Parte 3. Actualización posterior

Segundo lanzamiento en el mismo canal cerrado (alpha):

| Requisito | Evidencia |
|---|---|
| Mejora vinculada a issue, PR y commit o etiqueta del AAB | Issue [#35](https://github.com/LuisRan/NextHelp/issues/35), PR [#36](https://github.com/LuisRan/NextHelp/pull/36) y etiqueta [`v0.2.0`](https://github.com/LuisRan/NextHelp/releases/tag/v0.2.0) sobre el commit `4b889ec`, desde la que se construyó el AAB. Las [notas de la versión](release-notes-0.2.0.md) enlazan cada cambio con su issue y su PR. |
| Mismo paquete, `versionCode` y `versionName` nuevos | `com.zeedatik.nexthelp`, `versionCode` 1 → 2 y `versionName` 0.1.0 → 0.2.0 en [`app/build.gradle.kts`](../app/build.gradle.kts). El AAB `0.2.0` se firmó con la misma clave de subida que el de la `0.1.0` (misma huella SHA-1). |
| Dos lanzamientos visibles en el canal | [Captura de Play Console](evidencia/entrega-2/play-cerrada-lanzamientos.png): la `0.2.0` (código 2) y la `0.1.0` en alpha. Al momento de la captura la `0.2.0` estaba en revisión; después se instaló en el teléfono. |
| Notas de la versión | Publicadas en la ficha: [captura en el dispositivo](evidencia/entrega-2/play-actualizacion-v2-novedades.jpg). |
| Actualización desde Play en un dispositivo físico | [Captura de la versión instalada](evidencia/entrega-2/play-actualizacion-v2-version.jpg): Ajustes del teléfono indica **Versión: 0.2.0**. |
| Comportamiento anterior, nuevo y criterio verificable | Capturas de antes y después de cada cambio en [QA](qa/README.md) y en los PR enlazados en las notas. |

**Pendiente:** tarjeta Scrum del cambio; captura de la `0.1.0` instalada antes de actualizar; captura de la app abierta tras actualizar y de la conservación del récord local (PLAY-06); y repetir los cambios en el teléfono (PLAY-05).

## Parte 4. QA y entrega

- [Matriz de la Entrega 2](pruebas.md#entrega-2--validación-desde-google-play). Los resultados pendientes requieren una cuenta tester y ambas versiones distribuidas.
- Capturas o videos en `docs/evidencia/entrega-2/` o mediante enlaces accesibles al docente. Antes de compartir, oculta correos de testers y datos personales.
- Etiqueta `parcial-2` pendiente de publicar sobre el commit final integrado.
- Demostración de hasta diez minutos con tablero, tres PR, primera publicación, segunda publicación y actualización en el dispositivo.
