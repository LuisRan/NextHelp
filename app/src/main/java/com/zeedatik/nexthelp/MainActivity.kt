package com.zeedatik.nexthelp

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent { NextHelpApp() }
    }
}

private enum class Page { Home, Assistant, Game }

@Composable
private fun NextHelpApp() {
    var page by remember { mutableStateOf(Page.Home) }
    var game by remember { mutableStateOf(ArcadeState()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? Activity
    val prefs = context.getSharedPreferences("nexthelp_arcade", Activity.MODE_PRIVATE)
    DisposableEffect(page, activity) {
        activity?.requestedOrientation = if (page == Page.Game) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
    val themePrefs = remember { context.getSharedPreferences("nexthelp_prefs", Activity.MODE_PRIVATE) }
    var themeMode by remember { mutableStateOf(ThemeMode.fromName(themePrefs.getString("theme_mode", null))) }
    val darkTheme = resolveDark(themeMode, isSystemInDarkTheme())
    // Iconos de las barras del sistema legibles en ambos temas.
    SideEffect {
        (activity as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = if (darkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = if (darkTheme) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
    }
    var bestScore by remember { mutableStateOf(prefs.getInt("best_score", 0)) }
    var bestCycle by remember { mutableStateOf(prefs.getInt("best_cycle", 1)) }
    BackHandler(page != Page.Home) { page = Page.Home }

    NextHelpTheme(darkTheme) {
        Surface(Modifier.fillMaxSize(), color = Brand.colors.ground) {
            Box(Modifier.fillMaxSize().systemBarsPadding()) {
                when (page) {
                    Page.Home -> HomeScreen(
                        bestScore = bestScore,
                        bestCycle = bestCycle,
                        openAssistant = { page = Page.Assistant },
                        openGame = { game = ArcadeState(); page = Page.Game },
                        themeMode = themeMode,
                        onThemeMode = { mode ->
                            themeMode = mode
                            themePrefs.edit().putString("theme_mode", mode.name).apply()
                        }
                    )
                    Page.Assistant -> AssistantScreen(onBack = { page = Page.Home })
                    Page.Game -> ArcadeScreen(
                        state = game,
                        onState = { game = it },
                        onBack = { page = Page.Home },
                        onGameOver = { score, cycle ->
                            if (score > bestScore) bestScore = score
                            if (cycle > bestCycle) bestCycle = cycle
                            prefs.edit().putInt("best_score", bestScore).putInt("best_cycle", bestCycle).apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(bestScore: Int, bestCycle: Int, openAssistant: () -> Unit, openGame: () -> Unit, themeMode: ThemeMode, onThemeMode: (ThemeMode) -> Unit) {
    val uriHandler = LocalUriHandler.current
    val c = Brand.colors
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NextHelpMark(size = 28.dp)
            Text("NextHelp", style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
        }
        Spacer(Modifier.height(24.dp))
        Text("Tu compañero de misión.", style = BrandType.display, color = c.ink)
        Text("Asistencia para tus reuniones y un arcade para el descanso.", style = BrandType.body, color = c.inkSoft)

        Spacer(Modifier.height(40.dp))
        Text("Prepárate para responder", style = BrandType.title, color = c.ink)
        Text("Dicta o escribe una pregunta. Prueba respuestas de ejemplo o conecta tu API.", style = BrandType.body, color = c.inkSoft)
        BrandButton("Abrir asistente", onClick = openAssistant)

        Spacer(Modifier.height(40.dp))
        // Único campo oscuro de la pantalla.
        Column(Modifier.fillMaxWidth().background(c.field).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Cacería nocturna", style = BrandType.title, color = c.onField)
            Text("Un protagonista, tres escenarios, armas, saltos y acertijos.", style = BrandType.body, color = c.onFieldSoft)
            Text("Récord $bestScore · Ciclo $bestCycle", style = BrandType.label, color = c.onField)
            BrandButton("Jugar ahora", onClick = openGame, kind = ButtonKind.OnField)
        }

        Spacer(Modifier.height(24.dp))
        Text("Apariencia", style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
        // Como el selector de idioma del kit: la opción actual va rellena y las demás subrayadas.
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(ThemeMode.System to "Sistema", ThemeMode.Light to "Claro", ThemeMode.Dark to "Oscuro").forEach { (mode, name) ->
                if (mode == themeMode) BrandButton(name, onClick = { onThemeMode(mode) }, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
                else BrandLink(name, onClick = { onThemeMode(mode) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("La demo escrita y el juego funcionan sin conexión. El dictado depende del servicio de voz del dispositivo.", style = BrandType.label, color = c.inkSoft)
        BrandLink("Aviso de privacidad", onClick = { uriHandler.openUri("https://github.com/LuisRan/NextHelp/blob/main/docs/legal/PRIVACY.android.es.md") })
    }
}

@Composable
private fun AssistantScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val c = Brand.colors
    val scope = rememberCoroutineScope()
    val historyPrefs = remember { context.getSharedPreferences("nexthelp_assistant", Activity.MODE_PRIVATE) }
    val lines = remember { mutableStateListOf<ChatLine>().apply { addAll(loadHistory(historyPrefs)) } }
    var confirmClear by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }
    var apiBase by remember { mutableStateOf("") }
    var bearer by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Demo local. Al dictar, el sistema de voz del dispositivo recibe el audio.") }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            question = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty().take(MAX_QUESTION_LENGTH)
        }
    }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BrandLink("Volver", onBack)
            Spacer(Modifier.weight(1f))
            if (lines.isNotEmpty()) {
                BrandButton("Borrar", onClick = { confirmClear = true }, kind = ButtonKind.Quiet, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
                Spacer(Modifier.width(8.dp))
            }
            BrandButton("API", onClick = { showSettings = !showSettings }, kind = ButtonKind.Quiet, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
        }
        Spacer(Modifier.height(8.dp))
        if (showSettings) {
            BrandField(apiBase, { apiBase = it }, "URL base de API (opcional)", Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
            BrandField(bearer, { bearer = it }, "Token de sesión (no se guarda)", Modifier.fillMaxWidth(), singleLine = true)
            Text("La API debe implementar POST /v1/assistant/answer. El token solo vive en memoria mientras esta pantalla está abierta.", style = BrandType.label, color = c.inkSoft, modifier = Modifier.padding(top = 8.dp))
            Text("Al pulsar Responder, tu pregunta y el token opcional se envían al servidor que configures.", style = BrandType.label, color = c.inkSoft, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(8.dp))
        }
        Text("Pregunta sobre tu reunión", style = BrandType.headline, color = c.ink)
        Text(status, style = BrandType.label, color = c.inkSoft, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(lines) { line ->
                Column(Modifier.fillMaxWidth().background(c.groundRaised).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tú · ${line.question}", style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
                    Text(line.answer, style = BrandType.body, color = c.ink)
                    Text("Fuente: ${line.source}", style = BrandType.label, color = c.inkSoft)
                }
            }
            if (lines.isEmpty()) item {
                Text("Prueba con una pregunta como: “¿Qué sigue en el plan del proyecto?”", style = BrandType.body, color = c.inkSoft, modifier = Modifier.padding(top = 8.dp))
            }
        }
        BrandField(
            question,
            { question = it.take(MAX_QUESTION_LENGTH) },
            "Escribe una pregunta…",
            Modifier.fillMaxWidth(),
            supporting = "${question.length}/$MAX_QUESTION_LENGTH"
        )
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BrandButton("Dictar", kind = ButtonKind.Quiet, onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicta tu pregunta")
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                }
                runCatching { speechLauncher.launch(intent) }.onFailure { status = "No hay reconocimiento de voz disponible en este dispositivo." }
            })
            BrandButton(if (busy) "Pensando…" else "Responder", enabled = !busy, onClick = {
                val prompt = question.trim()
                if (prompt.isBlank()) { status = "Escribe o dicta una pregunta para continuar."; return@BrandButton }
                busy = true
                status = "Preparando respuesta…"
                scope.launch {
                    val result = if (apiBase.isBlank()) demoAnswer(prompt) else withContext(Dispatchers.IO) { callAssistantApi(apiBase, bearer, prompt) }
                    val updated = addToHistory(lines.toList(), result.first)
                    lines.clear()
                    lines.addAll(updated)
                    saveHistory(historyPrefs, updated)
                    status = result.second
                    question = ""
                    busy = false
                }
            })
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            shape = RectangleShape,
            containerColor = c.ground,
            title = { Text("Borrar historial", style = BrandType.title, color = c.ink) },
            text = { Text("Se eliminarán las ${lines.size} respuestas guardadas en este dispositivo.", style = BrandType.body, color = c.ink) },
            confirmButton = {
                BrandButton("Borrar", onClick = {
                    lines.clear()
                    clearHistory(historyPrefs)
                    status = "Historial borrado."
                    confirmClear = false
                })
            },
            dismissButton = { BrandButton("Cancelar", kind = ButtonKind.Quiet, onClick = { confirmClear = false }) }
        )
    }
}

/** Campo de texto de la marca: esquinas rectas, contorno carbón, etiqueta y contador en Inter. */
@Composable
private fun BrandField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    supporting: String? = null,
) {
    val c = Brand.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        shape = RectangleShape,
        textStyle = BrandType.body.copy(color = c.ink),
        label = { Text(label, style = BrandType.label) },
        supportingText = supporting?.let { { Text(it, style = BrandType.label, color = c.inkSoft) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.ink,
            unfocusedBorderColor = c.inkSoft,
            focusedLabelColor = c.ink,
            unfocusedLabelColor = c.inkSoft,
            cursorColor = c.ink,
            focusedTextColor = c.ink,
            unfocusedTextColor = c.ink,
        ),
    )
}

private fun demoAnswer(question: String): Pair<ChatLine, String> {
    val answer = when {
        question.contains("plan", ignoreCase = true) -> "Primero confirmemos el alcance, después dividimos el trabajo en tareas pequeñas y cerramos con una revisión del resultado."
        question.contains("riesgo", ignoreCase = true) -> "El riesgo principal es depender de un servicio externo. Conviene verificar la conexión y tener una respuesta de error clara antes de continuar."
        else -> "Buena pregunta. Aclara el objetivo, verifica el dato con tu equipo y propone el siguiente paso concreto. Esta es una respuesta de demostración; conecta una API para obtener respuestas del modelo."
    }
    return ChatLine(question, answer, "Respuesta de muestra") to "Modo demostración: pregunta procesada localmente."
}

private fun callAssistantApi(base: String, token: String, question: String): Pair<ChatLine, String> {
    val endpoint = when (val result = buildEndpoint(base)) {
        is EndpointResult.Invalid -> return ChatLine(question, result.reason, "URL no válida") to "Revisa la URL de la API."
        is EndpointResult.Valid -> result.url
    }
    return try {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (token.isNotBlank()) setRequestProperty("Authorization", "Bearer $token")
        }
        val payload = JSONObject().apply {
            put("sessionId", UUID.nameUUIDFromBytes("nexthelp-demo-session".toByteArray()).toString())
            put("question", question)
            put("mode", "fast")
        }
        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        connection.disconnect()
        if (code !in 200..299) {
            return ChatLine(question, friendlyHttpError(code), "Error HTTP $code") to "La API respondió con error."
        }
        val response = JSONObject(body)
        val sources = response.optJSONArray("sources") ?: JSONArray()
        val source = if (sources.length() > 0) sources.optJSONObject(0)?.optString("title", "Documento") ?: "Documento" else "Sin fuentes"
        ChatLine(question, response.optString("answer", "La API no devolvió una respuesta."), source) to "Respuesta recibida de la API."
    } catch (failure: Exception) {
        ChatLine(question, "${friendlyNetworkError(failure.message)} Puedes seguir usando el modo demo.", "Error de conexión") to "La API no respondió. Revisa la URL y el token."
    }
}
