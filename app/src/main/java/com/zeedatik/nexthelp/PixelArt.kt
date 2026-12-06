package com.zeedatik.nexthelp

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.floor
import kotlin.math.roundToInt

/** Convierte los sprites de [SpriteData] en bitmaps una sola vez y los reutiliza. */
internal object Sprites {
    private val cache = HashMap<String, ImageBitmap>()

    fun get(name: String): ImageBitmap = cache.getOrPut(name) {
        val rows = SpriteData.sprites.getValue(name)
        val bitmap = Bitmap.createBitmap(rows.maxOf { it.length }, rows.size, Bitmap.Config.ARGB_8888)
        rows.forEachIndexed { y, row ->
            row.forEachIndexed { x, ch -> SpriteData.palette[ch]?.let { bitmap.setPixel(x, y, it) } }
        }
        bitmap.asImageBitmap()
    }
}

/** Colores de un escenario: cielo en bandas, dos capas de edificios, ventanas y suelo. */
private class StageTheme(
    val sky: List<Long>,
    val far: Long,
    val near: Long,
    val windowOn: Long,
    val windowOff: Long,
    val road: Long,
    val curb: Long,
    val curbLight: Long,
    val line: Long,
)

private val Stage1 = StageTheme(
    sky = listOf(0xFF0D1128, 0xFF121936, 0xFF182244, 0xFF1F2C52, 0xFF283861, 0xFF33466F),
    far = 0xFF1D2850, near = 0xFF2A3A63, windowOn = 0xFFF6CF4F, windowOff = 0xFF1B2547,
    road = 0xFF3B3A47, curb = 0xFF5F5E6E, curbLight = 0xFF8A889A, line = 0xFFD8D2B8,
)
private val Stage2 = StageTheme(
    sky = listOf(0xFF1C1030, 0xFF2E1A42, 0xFF47244F, 0xFF6A3250, 0xFF9A4A4C, 0xFFC7704A),
    far = 0xFF3A1F3D, near = 0xFF55304A, windowOn = 0xFFF28C2C, windowOff = 0xFF33192F,
    road = 0xFF3D2F3A, curb = 0xFF6A4A52, curbLight = 0xFF9A727A, line = 0xFFE0C9A0,
)
private val Stage3 = StageTheme(
    sky = listOf(0xFF081C24, 0xFF0D2A33, 0xFF123A44, 0xFF184A54, 0xFF205C66, 0xFF2C7078),
    far = 0xFF14363F, near = 0xFF1D4D57, windowOn = 0xFF66D1C9, windowOff = 0xFF0F2D35,
    road = 0xFF2A3B40, curb = 0xFF4D666C, curbLight = 0xFF7C9AA0, line = 0xFFC9E0DA,
)

private fun themeFor(level: Int) = when (level) { 2 -> Stage2; 3 -> Stage3; else -> Stage1 }

/** Alto lógico de la escena: cada «píxel virtual» mide `alto real / 96`. */
private const val VH = 96
private const val GROUND_Y = 76f
private const val FEET_Y = 88f

/** Los personajes se dibujan 1.5 veces más grandes que su sprite; el jefe, 1.4. */
private const val CHAR_SCALE = 1.5f
private const val BOSS_SCALE = 1.4f

private fun hash(i: Int): Int {
    var h = i * 374761393 + 668265263
    h = (h xor (h ushr 13)) * 1274126177
    return (h xor (h ushr 16)) and 0x7FFFFFFF
}

/**
 * Dibuja el escenario, los personajes y los efectos de la partida con arte pixel.
 * Las coordenadas del estado (0..1) se convierten a píxeles virtuales de una cuadrícula de 96 de alto.
 */
internal fun DrawScope.drawArcadeScene(state: ArcadeState) {
    // Durante el cambio de orientación el lienzo puede medir 0 en algún cuadro; dividir entre ese tamaño produce NaN y cierra la app.
    if (size.width <= 0f || size.height <= 0f) return
    val (shakeX, shakeY) = shakeOffset(state.shake, state.distance)
    val unit = size.height / VH
    translate(left = shakeX * unit, top = shakeY * unit) { drawSceneContents(state) }
    if (state.hurt > 0) drawRect(Color(0x44D8453C))
}

private fun DrawScope.drawSceneContents(state: ArcadeState) {
    val px = size.height / VH
    val vw = size.width / px
    val theme = themeFor(state.level)
    val distance = state.distance

    fun rect(x: Float, y: Float, w: Float, h: Float, color: Long) {
        val x0 = (x * px).roundToInt()
        val y0 = (y * px).roundToInt()
        val x1 = ((x + w) * px).roundToInt()
        val y1 = ((y + h) * px).roundToInt()
        if (x1 > x0 && y1 > y0) drawRect(Color(color), Offset(x0.toFloat(), y0.toFloat()), Size((x1 - x0).toFloat(), (y1 - y0).toFloat()))
    }

    fun sprite(name: String, x: Float, bottom: Float, scale: Float = 1f) {
        val img = Sprites.get(name)
        val w = img.width * scale
        val h = img.height * scale
        val x0 = (x * px).roundToInt()
        val y0 = ((bottom - h) * px).roundToInt()
        val x1 = ((x + w) * px).roundToInt()
        val y1 = (bottom * px).roundToInt()
        drawImage(img, dstOffset = IntOffset(x0, y0), dstSize = IntSize(x1 - x0, y1 - y0), filterQuality = FilterQuality.None)
    }

    // Cielo en bandas.
    val band = GROUND_Y / theme.sky.size
    theme.sky.forEachIndexed { i, c -> rect(0f, i * band, vw, band + 1f, c) }

    // Estrellas que titilan y luna en el primer escenario.
    for (i in 0 until 26) {
        val sx = (hash(i * 7) % 1000) / 1000f * vw
        val sy = (hash(i * 13 + 1) % 1000) / 1000f * 34f
        val twinkle = (floor(distance * 2f + i).toInt() % 3 == 0)
        rect(sx, sy, if (twinkle) 2f else 1f, if (twinkle) 2f else 1f, 0xFFFFF4C2)
    }
    if (state.level == 1) {
        val mx = vw * 0.8f
        listOf(6 to 4, 10 to 3, 12 to 2, 14 to 1, 14 to 0, 14 to -1, 12 to -2, 10 to -3, 6 to -4).forEachIndexed { row, (w, off) ->
            rect(mx - w / 2f, 8f + row * 2f, w.toFloat(), 2f, 0xFFF3E9C6)
            if (off == 0) rect(mx - 2f, 8f + row * 2f, 3f, 2f, 0xFFD9CFA6)
        }
    }

    // Edificios lejanos y cercanos con paralaje; las ventanas encendidas se reparten por azar fijo.
    fun skyline(cell: Float, scroll: Float, baseH: Int, varH: Int, wBase: Int, color: Long, windows: Boolean, seed: Int) {
        var k = floor(scroll / cell).toInt()
        while (k * cell - scroll < vw) {
            val h1 = hash(k * 31 + seed)
            val h2 = hash(k * 17 + seed + 5)
            val bw = (wBase + h1 % 12).toFloat()
            val bh = (baseH + h2 % varH).toFloat()
            val bx = k * cell - scroll + (h1 % 6)
            rect(bx, GROUND_Y - bh, bw, bh, color)
            rect(bx, GROUND_Y - bh, bw, 1f, 0x33FFFFFF)
            if (h1 % 3 == 0) rect(bx + 2f, GROUND_Y - bh - 4f, 2f, 4f, color)
            if (windows) {
                val rows = (bh / 8f).toInt() - 1
                val cols = ((bw - 4f) / 6f).toInt()
                for (wy in 0 until rows) for (wx in 0 until cols) {
                    val lit = hash(k * 131 + wy * 7 + wx * 3 + seed) % 5 < 2
                    rect(bx + 3f + wx * 6f, GROUND_Y - bh + 4f + wy * 8f, 3f, 4f, if (lit) theme.windowOn else theme.windowOff)
                }
            }
            if (state.level == 2 && windows && h1 % 4 == 0) {
                val cx = bx + bw - 6f
                rect(cx, GROUND_Y - bh - 12f, 4f, 12f, theme.far)
                val drift = (distance * 6f) % 10f
                rect(cx - drift * 0.4f, GROUND_Y - bh - 16f - drift, 5f, 3f, 0x99CFC2C8)
                rect(cx - 3f - drift * 0.6f, GROUND_Y - bh - 22f - drift, 6f, 3f, 0x66CFC2C8)
            }
            k++
        }
    }
    skyline(34f, distance * vw * 0.06f, 20, 18, 14, theme.far, windows = false, seed = 3)
    skyline(40f, distance * vw * 0.16f, 30, 26, 18, theme.near, windows = true, seed = 11)

    // Acera, calzada y rayas que avanzan a la velocidad de la carrera.
    val groundScroll = distance * vw * 0.35f
    rect(0f, GROUND_Y, vw, 4f, theme.curb)
    rect(0f, GROUND_Y, vw, 1f, theme.curbLight)
    rect(0f, GROUND_Y + 4f, vw, VH - GROUND_Y - 4f, theme.road)
    var tile = floor(groundScroll / 16f).toInt()
    while (tile * 16f - groundScroll < vw) {
        rect(tile * 16f - groundScroll, GROUND_Y + 1f, 1f, 3f, 0x33000000)
        tile++
    }
    var dash = floor(groundScroll / 30f).toInt()
    while (dash * 30f - groundScroll < vw) {
        rect(dash * 30f - groundScroll, GROUND_Y + 14f, 14f, 2f, theme.line)
        dash++
    }

    // Postes y cajas en primer plano.
    var prop = floor(groundScroll / 90f).toInt()
    while (prop * 90f - groundScroll < vw) {
        val px0 = prop * 90f - groundScroll
        val h = hash(prop * 5 + 2)
        when (h % 3) {
            0 -> {
                rect(px0, GROUND_Y - 30f, 2f, 31f, 0xFF1A1420)
                rect(px0 - 4f, GROUND_Y - 32f, 10f, 3f, 0xFF1A1420)
                rect(px0 - 3f, GROUND_Y - 29f, 8f, 2f, theme.windowOn)
            }
            1 -> {
                rect(px0, GROUND_Y - 9f, 12f, 10f, 0xFF6E4527)
                rect(px0, GROUND_Y - 9f, 12f, 2f, 0xFF8C5E36)
                rect(px0 + 5f, GROUND_Y - 9f, 2f, 10f, 0xFF40271A)
            }
            else -> {
                rect(px0, GROUND_Y - 8f, 9f, 9f, 0xFF4B505A)
                rect(px0, GROUND_Y - 6f, 9f, 1f, 0xFF929AA3)
                rect(px0, GROUND_Y - 2f, 9f, 1f, 0xFF929AA3)
            }
        }
        prop++
    }

    // Héroe.
    val heroX = state.playerX * vw
    val heroBottom = FEET_Y - state.jump * VH
    if (heroVisible(state.invuln)) sprite(heroSprite(state.running, state.jump, distance), heroX, heroBottom, CHAR_SCALE)
    if (state.shotFlash > 0) sprite("flash", heroX + 22f * CHAR_SCALE, heroBottom - 10f * CHAR_SCALE + 5f, 1.5f)

    // Enemigos y jefe.
    state.enemies.forEach { enemy ->
        if (enemy.boss) {
            val name = bossSprite(distance)
            val img = Sprites.get(name)
            sprite(name, enemy.x * vw + 0.06f * vw - img.width * BOSS_SCALE / 2f, FEET_Y + 2f, BOSS_SCALE)
            val total = 8f + (state.cycle - 1) * 2f
            val bx = vw * 0.62f
            val bw = vw * 0.3f
            rect(bx - 1f, 15f, bw + 2f, 7f, 0xFF1A1420)
            rect(bx, 16f, bw, 5f, 0xFF402840)
            rect(bx, 16f, bw * (enemy.hp / total).coerceIn(0f, 1f), 5f, 0xFFE94F73)
        } else {
            val bob = if (floor(distance / 0.18f + enemy.x * 12f).toInt() % 2 == 0) 0f else -1f
            sprite(enemySprite(distance, enemy.x, enemy.type), enemy.x * vw + 0.03f * vw - 9f * CHAR_SCALE, FEET_Y + bob, CHAR_SCALE)
        }
    }

    // Proyectiles; la granada deja estela.
    state.bullets.forEach { bullet ->
        val bx = bullet.x * vw
        val by = bullet.y * VH
        when (bullet.weapon) {
            3 -> {
                rect(bx - 8f, by - 1f, 8f, 2f, 0x66F28C2C)
                sprite("grenade", bx, by + 3f, 1f)
            }
            2 -> sprite("bullet_ray", bx, by + 2f, 1.6f)
            1 -> sprite("bullet_pellet", bx, by + 1f, 1.5f)
            else -> sprite("bullet_pistol", bx, by + 1f, 2f)
        }
    }

    // Explosiones al destruir enemigos.
    state.explosions.forEach { boom ->
        val scale = if (boom.big) 5f else 2.4f
        val img = Sprites.get("boom${explosionFrame(boom.age)}")
        val cx = boom.x * vw + (if (boom.big) 0.06f else 0.03f) * vw
        val centerY = FEET_Y - (if (boom.big) 26f else 18f)
        sprite("boom${explosionFrame(boom.age)}", cx - img.width * scale / 2f, centerY + img.height * scale / 2f, scale)
    }
}
