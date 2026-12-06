# NextHelp 0.2.0 — notas de la versión

**Paquete:** `com.zeedatik.nexthelp` · **versionCode:** 2 · **versionName:** 0.2.0 · **Canal:** prueba cerrada (alpha).

## Texto para Play Console («Notas de la versión», es-419, máximo 500 caracteres)

```
Novedades de la versión 0.2.0:
• Nuevo diseño con la identidad de Zeedatik y modo oscuro (Sistema, Claro u Oscuro).
• Arcade con arte pixel, música y efectos de sonido, combos, disparo automático y enemigos nuevos.
• El asistente valida la URL de la API, muestra errores claros y guarda tus últimas 20 respuestas en el dispositivo.
• Pausa del juego, que se activa sola al salir de la app.
```

## Cambios y su evidencia

| Cambio | Issue | PR | Cómo comprobarlo |
|---|---|---|---|
| Pausa del juego y pausa automática en segundo plano | #14, #22 | #18, #23 | Jugar, pulsar Pausa o ir a Inicio y volver: queda en pausa. |
| Salto desde el suelo y límite de proyectiles | #15 | #19 | Pulsar Disparo muy rápido: aparece «Recargando…». |
| Validación de la API y errores claros | #16 | #20 | Asistente → API → `api.ejemplo.com`: pide `http://` o `https://`. |
| Historial local del asistente | #17 | #21 | Preguntar, volver a Inicio y reabrir: la respuesta sigue ahí. |
| Identidad de marca | #25 | #26 | Fondo marfil, texto carbón y Inter. |
| Modo oscuro | #27 | #28 | Inicio → Apariencia → Oscuro; se conserva al reabrir. |
| Arte pixel del arcade | #29 | #30 | Jugar: escenarios, héroe y enemigos animados. |
| Jugabilidad frenética | #31 | #32 | Mantener Disparo; combos hasta x5. |
| Música y efectos | #33 | #34 | Jugar con el sonido encendido; botón «Sonido: sí/no». |

Capturas de antes y después de cada cambio: [docs/qa](qa/README.md).

## Verificación de la actualización (pendiente de registrar)
1. Con la versión 0.1.0 instalada desde Play, conseguir un récord y hacer una pregunta al asistente.
2. Actualizar desde Play sin desinstalar y abrir la app.
3. Comprobar que se conservan el récord y el historial, y que aparecen el diseño nuevo y el modo oscuro.

Registrar versión, dispositivo y capturas en la matriz de [pruebas](pruebas.md#entrega-2--validación-desde-google-play).
