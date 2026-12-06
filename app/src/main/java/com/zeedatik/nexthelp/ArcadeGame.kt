package com.zeedatik.nexthelp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.random.Random

private val Night = Color(0xFF11182A)
private val Sky = Color(0xFF202D4B)
private val Building = Color(0xFF313F5A)
private val Ground = Color(0xFF413C48)
private val HeroBlue = Color(0xFF46B5E8)
private val HeroRed = Color(0xFFE95E62)
private val Monster = Color(0xFFB84F64)
private val Gold = Color(0xFFFFC857)
private val PixelCream = Color(0xFFFFE5B0)

internal data class PixelEnemy(val x: Float, val hp: Int = 1, val boss: Boolean = false, val type: Int = ENEMY_NORMAL)
internal data class PixelBullet(
    val x: Float,
    val y: Float,
    val speed: Float = .055f,
    val blastRadius: Float = 0f,
    val weapon: Int = 0
)
internal data class ArcadeState(
    val running: Boolean = false,
    val finished: Boolean = false,
    val playerX: Float = .16f,
    val jump: Float = 0f,
    val enemies: List<PixelEnemy> = emptyList(),
    val bullets: List<PixelBullet> = emptyList(),
    val elapsed: Float = 0f,
    val spawnClock: Float = 0f,
    val level: Int = 1,
    val cycle: Int = 1,
    val score: Int = 0,
    val lives: Int = 3,
    val weapon: Int = 0,
    val bossSpawned: Boolean = false,
    val riddle: Boolean = false,
    val paused: Boolean = false,
    val distance: Float = 0f,
    val shotFlash: Int = 0,
    val explosions: List<Explosion> = emptyList(),
    val combo: Int = 1,
    val comboTimer: Float = 0f,
    val invuln: Int = 0,
    val hurt: Int = 0,
    val shake: Int = 0,
    val message: String = "Pulsa INICIAR para entrar a la ciudad."
)

@Composable
internal fun ArcadeScreen(state: ArcadeState, onState: (ArcadeState) -> Unit, onBack: () -> Unit, onGameOver: (Int, Int) -> Unit) {
    val latestState by rememberUpdatedState(state)
    val latestOnState by rememberUpdatedState(onState)
    val context = LocalContext.current
    // En segundo plano Compose no recompone, así que `latestState` queda desactualizado y el bucle de abajo
    // sobrescribiría la pausa con un paso de la partida vieja. Esta bandera detiene el bucle de inmediato.
    val inBackground = remember { AtomicBoolean(false) }
    DisposableEffect(context) {
        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    inBackground.set(true)
                    latestOnState(pauseIfRunning(latestState))
                }
                Lifecycle.Event.ON_RESUME -> inBackground.set(false)
                else -> Unit
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    // Audio: efectos por evento y un tema de música por escenario; se silencia desde la cabecera y se recuerda.
    val soundPrefs = remember { context.getSharedPreferences("nexthelp_prefs", android.content.Context.MODE_PRIVATE) }
    var soundOn by remember { mutableStateOf(soundPrefs.getBoolean("sound_on", true)) }
    val audio = remember { GameAudio() }
    DisposableEffect(audio) { onDispose { audio.release() } }
    LaunchedEffect(soundOn) { audio.setMuted(!soundOn) }
    val musicTheme = if (state.running && !state.paused && !state.finished && !state.riddle) musicThemeFor(state) else -1
    LaunchedEffect(musicTheme) { audio.setMusic(musicTheme) }
    var previousState by remember { mutableStateOf(state) }
    LaunchedEffect(state) {
        soundEvents(previousState, state).forEach { audio.play(it) }
        previousState = state
    }
    LaunchedEffect(state.score, state.cycle) { onGameOver(state.score, state.cycle) }
    LaunchedEffect(state.running, state.finished, state.riddle) {
        while (state.running && !state.finished && !state.riddle) {
            delay(50)
            if (inBackground.get()) break
            onState(stepArcade(latestState))
        }
    }

    val brand = Brand.colors
    Column(Modifier.fillMaxSize().background(brand.ground).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BrandButton("Volver", onClick = onBack, kind = ButtonKind.Quiet, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Cacería nocturna", style = BrandType.title, color = brand.ink)
                Text("Ciclo ${state.cycle} · ${stageName(state.level)} · ${weaponName(state.weapon)}", style = BrandType.label, color = brand.inkSoft)
            }
            BrandButton(if (soundOn) "Sonido: sí" else "Sonido: no", onClick = {
                soundOn = !soundOn
                soundPrefs.edit().putBoolean("sound_on", soundOn).apply()
            }, kind = ButtonKind.Quiet, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
            Spacer(Modifier.width(8.dp))
            BrandButton(if (state.paused) "Seguir" else "Pausa", onClick = { onState(togglePause(state)) }, kind = ButtonKind.Quiet, enabled = state.running || state.paused, minHeight = 44.dp, contentPadding = PaddingValues(horizontal = 16.dp))
            Spacer(Modifier.width(12.dp))
            Text("Puntos ${state.score} · ${if (state.combo > 1) "Combo x${state.combo} · " else ""}Vidas ${state.lives.coerceAtLeast(0)}", style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = brand.ink)
        }

        Box(Modifier.fillMaxWidth().weight(1f).border(2.dp, brand.ink)) {
            Canvas(Modifier.fillMaxSize().clipToBounds()) { drawArcadeScene(state) }

            Column(Modifier.align(Alignment.TopCenter).padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.message, style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                if (!state.running && !state.finished && !state.paused) {
                    BrandButton("Iniciar", kind = ButtonKind.OnField, onClick = { onState(state.copy(running = true, message = "¡Avanza! Los enemigos ya vienen.")) })
                }
                if (state.finished) {
                    BrandButton("Reintentar", kind = ButtonKind.OnField, onClick = {
                        onGameOver(state.score, state.cycle)
                        onState(ArcadeState(running = true, message = "Nueva partida. ¡Buena suerte!"))
                    })
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Nivel ${state.level} de 3", style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = brand.ink)
            Text("Más enemigos cada ciclo", style = BrandType.label, color = brand.inkSoft)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            GameButton("Izq.", Modifier.weight(1f), enabled = state.running) { onState(state.copy(playerX = (state.playerX - .055f).coerceAtLeast(.04f))) }
            GameButton("Der.", Modifier.weight(1f), enabled = state.running) { onState(state.copy(playerX = (state.playerX + .055f).coerceAtMost(.52f))) }
            GameButton("Salto", Modifier.weight(1.2f), enabled = state.running) { onState(startJump(state)) }
            GameButton(weaponName(state.weapon), Modifier.weight(1.15f), enabled = state.running) { onState(state.copy(weapon = (state.weapon + 1) % 4, message = "Arma: ${weaponName((state.weapon + 1) % 4)}")) }
            GameButton("Disparo", Modifier.weight(1.35f), enabled = state.running, primary = true, repeatMs = fireIntervalMs(state.weapon)) { latestOnState(fire(latestState)) }
        }
        Text("Toca varias veces para avanzar. Cambia de arma con el botón central.", style = BrandType.label, color = brand.inkSoft, modifier = Modifier.align(Alignment.CenterHorizontally))
    }

    if (state.riddle) {
        val lose = { onState(state.copy(riddle = false, running = false, finished = true, message = "Respuesta incorrecta. Fin de la partida.")) }
        AlertDialog(
            onDismissRequest = { },
            shape = RectangleShape,
            containerColor = brand.ground,
            title = { Text("El guardián de la salida", style = BrandType.title, color = brand.ink) },
            text = { Text("Tengo calles pero no autos, ríos pero no agua y fronteras pero no guardias. ¿Qué soy?", style = BrandType.body, color = brand.ink) },
            confirmButton = {
                BrandButton("Un mapa", onClick = {
                    onState(ArcadeState(running = true, score = state.score + 100, cycle = state.cycle + 1, message = "¡Correcto! Comienza un nuevo ciclo."))
                })
            },
            dismissButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrandButton("Un reloj", kind = ButtonKind.Quiet, onClick = { lose() })
                    BrandButton("Una llave", kind = ButtonKind.Quiet, onClick = { lose() })
                }
            }
        )
    }
}

@Composable
private fun GameButton(label: String, modifier: Modifier, enabled: Boolean, primary: Boolean = false, repeatMs: Long? = null, onClick: () -> Unit) {
    BrandButton(
        label, onClick = onClick, modifier = modifier,
        kind = if (primary) ButtonKind.Primary else ButtonKind.Quiet,
        enabled = enabled, minHeight = 56.dp, contentPadding = PaddingValues(horizontal = 4.dp), repeatEveryMs = repeatMs,
    )
}

private fun stepArcade(old: ArcadeState): ArcadeState {
    val dt = .05f
    var elapsed = old.elapsed + dt
    var level = old.level
    var message = old.message
    val stageLength = 13f
    if (elapsed >= stageLength && level < 3) {
        elapsed -= stageLength
        level += 1
        message = when (level) { 2 -> "Distrito industrial · más rápido"; else -> "Estación abandonada · aguanta" }
    }

    val hadBoss = old.enemies.any { it.boss }
    val enemies = old.enemies.map { enemy ->
        if (enemy.boss) enemy.copy(x = (enemy.x - .0022f).coerceAtLeast(.69f))
        else enemy.copy(x = enemy.x - enemySpeed(enemy.type, old.cycle))
    }
    val bullets = advanceBullets(old.bullets)
    val shots = resolveShots(enemies, bullets, old.score)
    val remainingBullets = shots.bullets
    var lives = old.lives
    var hit = false
    val remainingEnemies = mutableListOf<PixelEnemy>()
    shots.enemies.forEach { enemy ->
        val touching = !enemy.boss && enemy.x < old.playerX + .065f && enemy.x > old.playerX - .02f && old.jump < .07f
        if (touching && old.invuln == 0) { lives -= 1; hit = true }
        else if (enemy.x > -.1f || enemy.boss) remainingEnemies.add(enemy)
    }
    val combo = applyCombo(old.combo, old.comboTimer, shots.kills.size, shots.score - old.score, dt)
    val score = shots.score + combo.bonus
    if (lives <= 0) return old.copy(running = false, finished = true, lives = 0, score = score, message = "Te alcanzaron. Puntaje: $score")

    var spawnClock = old.spawnClock + dt
    val bossExists = remainingEnemies.any { it.boss }
    var bossSpawned = old.bossSpawned
    if (level == 3 && elapsed >= stageLength && !bossSpawned) {
        remainingEnemies.add(PixelEnemy(1.03f, hp = 8 + (old.cycle - 1) * 2, boss = true))
        message = "¡JEFE! Apunta y cambia de arma."
        elapsed = stageLength
        spawnClock = 0f
        bossSpawned = true
    } else if (!(level == 3 && elapsed >= stageLength) && spawnClock > spawnInterval(old.cycle)) {
        val type = pickEnemyType(Random.nextFloat(), level, old.cycle)
        remainingEnemies.add(PixelEnemy(1.04f, hp = enemyHp(type, old.cycle, Random.nextFloat()), type = type))
        spawnClock = 0f
    }

    if (level == 3 && elapsed >= stageLength && hadBoss && !bossExists) {
        return old.copy(running = false, riddle = true, score = score, level = level, message = "El jefe cayó. Resuelve el acertijo para salir.")
    }

    val jump = (old.jump - .018f).coerceAtLeast(0f)
    val explosions = advanceExplosions(old.explosions) + shots.kills.map { Explosion(it.x, big = it.boss) }
    val comboNow = if (hit) 1 else combo.combo
    val comboTimer = if (hit) 0f else combo.timer
    return old.copy(
        combo = comboNow, comboTimer = comboTimer,
        invuln = if (hit) INVULN_TICKS else (old.invuln - 1).coerceAtLeast(0),
        hurt = if (hit) 4 else (old.hurt - 1).coerceAtLeast(0),
        shake = nextShake(old.shake, shots.kills, hit),
        distance = old.distance + dt, shotFlash = (old.shotFlash - 1).coerceAtLeast(0), explosions = explosions, enemies = remainingEnemies, bullets = remainingBullets, elapsed = elapsed, spawnClock = spawnClock, level = level, score = score, lives = lives, jump = jump, bossSpawned = bossSpawned, message = message)
}

internal data class ShotResolution(val enemies: List<PixelEnemy>, val bullets: List<PixelBullet>, val score: Int, val kills: List<PixelEnemy> = emptyList())

internal fun resolveShots(inputEnemies: List<PixelEnemy>, inputBullets: List<PixelBullet>, initialScore: Int): ShotResolution {
    val enemies = inputEnemies.toMutableList()
    val remainingBullets = mutableListOf<PixelBullet>()
    val kills = mutableListOf<PixelEnemy>()
    var score = initialScore
    inputBullets.forEach { bullet ->
        val target = enemies.indexOfFirst { abs(it.x - bullet.x) < if (it.boss) .12f else .07f }
        if (target < 0) {
            remainingBullets.add(bullet)
        } else if (bullet.blastRadius > 0f) {
            val impactX = enemies[target].x
            val affected = enemies.filter { abs(it.x - impactX) <= bullet.blastRadius }
            affected.forEach { enemy ->
                val index = enemies.indexOf(enemy)
                if (index >= 0 && enemy.hp > 2) enemies[index] = enemy.copy(hp = enemy.hp - 2)
                else if (index >= 0) { enemies.removeAt(index); kills.add(enemy); score += if (enemy.boss) 100 else 10 }
            }
        } else {
            val enemy = enemies[target]
            if (enemy.hp > 1) enemies[target] = enemy.copy(hp = enemy.hp - 1)
            else { enemies.removeAt(target); kills.add(enemy); score += if (enemy.boss) 100 else 10 }
        }
    }
    return ShotResolution(enemies, remainingBullets, score, kills)
}

private fun stageName(level: Int) = when (level) { 1 -> "Centro"; 2 -> "Fábrica"; else -> "Estación / Jefe" }
private fun weaponName(weapon: Int) = when (weapon) { 1 -> "Escopeta"; 2 -> "Rayo"; 3 -> "Granada"; else -> "Pistola" }
