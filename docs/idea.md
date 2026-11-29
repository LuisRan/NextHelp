# Ficha de idea de NextHelp para Android

| Campo | Descripción |
|---|---|
| Ruta y motivo | Idea propia. Implementar una experiencia móvil nativa a partir de una necesidad identificada en reuniones, con una demo que se pueda ejecutar en cualquier instalación compatible. |
| Usuario y contexto | Estudiante o profesional que participa en una reunión y tiene a mano un teléfono Android para consultar una pregunta breve. |
| Problema | Buscar un dato durante una reunión puede tomar más tiempo del que permite la conversación. |
| Alternativa actual | Consultar apuntes, buscar en documentos o abrir otra aplicación para escribir la consulta. |
| Tarea principal | Abrir el Asistente, escribir una pregunta y consultar la respuesta y su fuente en la misma pantalla. |
| Criterio de éxito de la demo | La pregunta de prueba devuelve una tarjeta con una respuesta y la etiqueta de fuente. |
| Primera versión | Asistente con demo local, dictado del dispositivo, API opcional y minijuego de partidas cortas con récords locales. |
| Funciones aplazadas | Transcripción continua, perfiles documentales, historial de sesiones y ventana flotante. |
| Hipótesis pendiente | Consultar desde el móvil permite encontrar una respuesta útil con menos interrupciones. Hipótesis sin validar con usuarios objetivo. El [QA del 17 de noviembre de 2026](qa/pr-2.md) comprueba el recorrido técnico con un emulador API 35. |

## Historia y aceptación

Como participante de una reunión, quiero escribir una pregunta breve y consultar su respuesta en el teléfono para poder retomar la conversación.

- **Ruta principal.** Dado que el Asistente está abierto con la configuración inicial, cuando escribo `riesgo` y pulso **Responder**, entonces aparece una tarjeta que muestra la pregunta, la respuesta demo y **Fuente: Respuesta de muestra**.
- **Entrada inválida.** Dado que el campo está vacío, cuando pulso **Responder**, entonces aparece **Escribe o dicta una pregunta para continuar** y la lista de respuestas no cambia.
- **Error de conexión.** Dado que la API configurada es inaccesible, cuando envío una pregunta válida, entonces aparece una tarjeta con **Error de conexión** y **Responder** vuelve a habilitarse.

## Bosquejos

```text
INICIO                         ASISTENTE
┌──────────────────────┐       ┌───────────────────────────────────┐
│ NextHelp             │       │ ‹ Asistente                 API   │
│                      │       │ Pregunta sobre tu reunión        │
│ Asistente  [Abrir]   │       │ [1] Ejemplo si la lista es vacía   │
│                      │       │ [2] Respuesta y fuente            │
│ Minijuego  [Jugar]   │       │ [3] Aviso de entrada inválida     │
│ Mejor puntaje / ciclo│       │ [4] Tarjeta de error de conexión  │
└──────────────────────┘       │ [Escribe una pregunta…]          │
                               │ [Dictar] [Responder / Pensando…]  │
                               └───────────────────────────────────┘

CACERÍA NOCTURNA · HORIZONTAL
┌────────────────────────────────────────────────┐
│ Ciclo · escenario · arma      Vida · Puntuación │
│                 Escenario                      │
│ Protagonista        Obstáculos       Enemigos  │
│ [Izquierda] [Derecha]   [Saltar] [Disparar]     │
│                                 [Cambiar arma] │
└────────────────────────────────────────────────┘
```

*Figura 1. Bosquejo de las pantallas, elaborado con Codex a partir de la interfaz Android. En el Asistente, «Pensando…» identifica la carga y las marcas indican lista vacía, resultado, entrada inválida y error.*

[Captura de la pantalla de juego en el emulador API 35 por Luis Rangel](qa/pr2-game-start-api35.png).

## Recorrido del usuario

```mermaid
flowchart TD
    A[Abrir NextHelp] --> B[Abrir Asistente]
    B --> C[Ver lista vacía y ejemplo]
    C --> D[Escribir pregunta y pulsar Responder]
    D --> E{¿La entrada contiene texto?}
    E -->|No| F[Mostrar aviso y volver al campo]
    F --> D
    E -->|Sí| G[Mostrar estado Pensando]
    G --> H{¿Hay API configurada?}
    H -->|No| I[Mostrar demo y fuente]
    H -->|Sí| J[Consultar servidor]
    J -->|Respuesta| K[Mostrar respuesta y fuente]
    J -->|Fallo| L[Mostrar error y habilitar reintento]
    L --> D
```

*Figura 2. Recorrido del Asistente, elaborado con Codex a partir de MainActivity.kt.*
