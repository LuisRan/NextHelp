package com.zeedatik.nexthelp

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Colores de la marca en formato Compose. Se leen con `Brand.colors`. */
internal class BrandColors(p: BrandPalette) {
    val ground = Color(p.ground)
    val groundRaised = Color(p.groundRaised)
    val ink = Color(p.ink)
    val inkSoft = Color(p.inkSoft)
    val action = Color(p.action)
    val actionHover = Color(p.actionHover)
    val onAction = Color(p.onAction)
    val field = Color(p.field)
    val fieldDeep = Color(p.fieldDeep)
    val onField = Color(p.onField)
    val onFieldSoft = Color(p.onFieldSoft)
}

private val LocalBrandColors = staticCompositionLocalOf { BrandColors(LightPalette) }

internal object Brand {
    val colors: BrandColors @Composable get() = LocalBrandColors.current
}

/** Inter variable incluida en la app (licencia OFL, ver docs/licencias.md). */
@OptIn(ExperimentalTextApi::class)
internal val InterFamily = FontFamily(
    Font(R.font.inter_variable, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter_variable, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

/** Cinco tamaños en total, como pide el kit. Ningún texto baja de 15 sp. */
internal object BrandType {
    val display = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 42.sp, letterSpacing = (-1.4).sp)
    val headline = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 34.sp, letterSpacing = (-0.75).sp)
    val title = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 27.sp, letterSpacing = (-0.33).sp)
    val body = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp)
    val label = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp)
}

private val BrandTypography = Typography(
    displayLarge = BrandType.display, displayMedium = BrandType.display, displaySmall = BrandType.headline,
    headlineLarge = BrandType.headline, headlineMedium = BrandType.headline, headlineSmall = BrandType.title,
    titleLarge = BrandType.title, titleMedium = BrandType.title, titleSmall = BrandType.label,
    bodyLarge = BrandType.body, bodyMedium = BrandType.body, bodySmall = BrandType.label,
    labelLarge = BrandType.label, labelMedium = BrandType.label, labelSmall = BrandType.label,
)

@Composable
internal fun NextHelpTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colors = remember(palette) { BrandColors(palette) }
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.action, onPrimary = colors.onAction,
            secondary = colors.inkSoft, onSecondary = colors.ground,
            background = colors.ground, onBackground = colors.ink,
            surface = colors.ground, onSurface = colors.ink,
            surfaceVariant = colors.groundRaised, onSurfaceVariant = colors.inkSoft,
            surfaceContainer = colors.groundRaised, surfaceContainerHigh = colors.groundRaised,
            outline = colors.ink, outlineVariant = colors.inkSoft,
        )
    } else {
        lightColorScheme(
            primary = colors.action, onPrimary = colors.onAction,
            secondary = colors.inkSoft, onSecondary = colors.ground,
            background = colors.ground, onBackground = colors.ink,
            surface = colors.ground, onSurface = colors.ink,
            surfaceVariant = colors.groundRaised, onSurfaceVariant = colors.inkSoft,
            surfaceContainer = colors.groundRaised, surfaceContainerHigh = colors.groundRaised,
            outline = colors.ink, outlineVariant = colors.inkSoft,
        )
    }
    CompositionLocalProvider(LocalBrandColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = BrandTypography) {
            CompositionLocalProvider(LocalTextStyle provides BrandType.body.copy(color = colors.ink)) { content() }
        }
    }
}

internal enum class ButtonKind { Primary, Quiet, OnField }

private val PressEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/**
 * Botón de la marca: esquinas rectas, 48 dp de alto mínimo, relleno plano, `scale(0.97)` al pulsar en 140 ms
 * y contorno de foco de 3 dp. Sin sombra ni degradado.
 */
@Composable
internal fun BrandButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp),
    repeatEveryMs: Long? = null,
) {
    val c = Brand.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    var holding by remember { mutableStateOf(false) }
    val latestClick by rememberUpdatedState(onClick)
    val pressedNow = pressed || holding
    val scale by animateFloatAsState(if (pressedNow) 0.97f else 1f, tween(140, easing = PressEasing), label = "press")
    val (fill, pressedFill, content) = when (kind) {
        ButtonKind.Primary -> Triple(c.action, c.actionHover, c.onAction)
        ButtonKind.Quiet -> Triple(c.groundRaised, c.groundRaised, c.ink)
        ButtonKind.OnField -> Triple(c.onField, c.onFieldSoft, c.field)
    }
    Box(
        modifier = modifier
            .scale(scale)
            .alpha(if (enabled) 1f else 0.4f)
            .defaultMinSize(minHeight = minHeight, minWidth = 48.dp)
            .background(if (pressedNow) pressedFill else fill, RectangleShape)
            .then(if (focused) Modifier.border(3.dp, c.ink) else Modifier)
            .then(
                if (repeatEveryMs != null && enabled) {
                    // Mantener pulsado repite la acción (disparo automático): una al tocar y luego cada [repeatEveryMs].
                    Modifier
                        .semantics(mergeDescendants = true) { role = Role.Button; onClick { latestClick(); true } }
                        .pointerInput(repeatEveryMs) {
                            detectTapGestures(onPress = {
                                holding = true
                                latestClick()
                                coroutineScope {
                                    val job = launch { while (true) { delay(repeatEveryMs); latestClick() } }
                                    tryAwaitRelease()
                                    job.cancel()
                                }
                                holding = false
                            })
                        }
                } else {
                    Modifier.clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
                }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = BrandType.label.copy(fontWeight = FontWeight.SemiBold), color = content)
    }
}

/** Enlace de la marca: carbón con subrayado, objetivo táctil de al menos 48 dp. */
@Composable
internal fun BrandLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Brand.colors.ink) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp, minWidth = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text, style = BrandType.label.copy(textDecoration = TextDecoration.Underline), color = color)
    }
}

/** Símbolo del logo de NextHelp: estrella de cuatro puntas, contorno carbón y relleno claro. */
@Composable
internal fun NextHelpMark(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    val c = Brand.colors
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outer = s * 0.48f
        val inner = s * 0.15f
        val path = Path().apply {
            moveTo(cx, cy - outer)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + outer, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + outer)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - outer, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(path, c.ground)
        drawPath(path, c.ink, style = Stroke(width = s * 0.07f))
    }
}
