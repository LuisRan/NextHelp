# Licencia y procedencia de recursos

El repositorio revisado carece de un archivo `LICENSE`. La licencia del código propio queda pendiente de confirmación por el autor.

| Componente | Procedencia y uso |
|---|---|
| Android Gradle Plugin y AndroidX (Activity, Core, Lifecycle, Compose y Material 3) | Dependencias declaradas en el [catálogo Gradle](../gradle/libs.versions.toml), resueltas desde los repositorios de [settings.gradle.kts](../settings.gradle.kts). Aportan compilación e interfaz nativa. |
| Kotlin y JUnit 4 | Complemento Compose para Kotlin y biblioteca de pruebas JUnit. Sus coordenadas y versiones también figuran en el catálogo. |
| Icono Android y gráfico de la ficha | [Icono del módulo Android](../app/src/main/res/drawable/ic_launcher.png) y [recursos de Google Play](../play-store-assets) incorporados al repositorio en el [PR #12](https://github.com/LuisRan/NextHelp/pull/12) y en [52a2dd9](https://github.com/LuisRan/NextHelp/commit/52a2dd9). La autoría y las condiciones de reutilización de los gráficos quedan pendientes de confirmación. |
| Capturas de NextHelp | Capturas de la interfaz del proyecto archivadas en [QA](qa/README.md) y en [los recursos de Play](../play-store-assets). |
| Arcade Android | Escena, personajes y efectos dibujados mediante Compose en [ArcadeGame.kt](../app/src/main/java/com/zeedatik/nexthelp/ArcadeGame.kt). |
| Tipografía Inter | [Inter variable](../app/src/main/res/font/inter_variable.ttf) del kit de marca de Zeedatik, convertida de `inter-variable-latin.woff2` a TTF sin modificar sus glifos. Licencia SIL Open Font License 1.1. |
| Identidad visual | Paleta, escala tipográfica y reglas del kit de marca de Zeedatik, aplicadas en [BrandTokens.kt](../app/src/main/java/com/zeedatik/nexthelp/BrandTokens.kt) y [BrandTheme.kt](../app/src/main/java/com/zeedatik/nexthelp/BrandTheme.kt). El logo de NextHelp se usa como icono de la app. |
