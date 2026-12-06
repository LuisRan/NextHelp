package com.zeedatik.nexthelp

import kotlin.math.pow

/**
 * Tokens de la identidad Zeedatik (kit de marca, `tokens.css`). Sin color de acento:
 * lo pulsable se distingue por relleno carbón o subrayado, no por tono.
 * Los colores son ARGB en `Long` para poder probarlos sin Compose.
 */
internal data class BrandPalette(
    val ground: Long,        // fondo de pantalla
    val groundRaised: Long,  // un paso de tono sobre el fondo (superficies, botón secundario)
    val ink: Long,           // texto y titulares
    val inkSoft: Long,       // texto secundario
    val action: Long,        // relleno de botones, enlaces y foco
    val actionHover: Long,   // estado pulsado
    val onAction: Long,      // texto sobre un botón
    val field: Long,         // campo oscuro (uno por pantalla)
    val fieldDeep: Long,     // superficie dentro del campo oscuro
    val onField: Long,       // texto sobre el campo
    val onFieldSoft: Long,   // texto secundario sobre el campo
)

internal val LightPalette = BrandPalette(
    ground = 0xFFF8F6EF,
    groundRaised = 0xFFEEEBDF,
    ink = 0xFF1E2026,
    inkSoft = 0xFF494C56,
    action = 0xFF1E2026,
    actionHover = 0xFF3B3E48,
    onAction = 0xFFF8F6EF,
    field = 0xFF1E2026,
    fieldDeep = 0xFF2C2F38,
    onField = 0xFFF8F6EF,
    onFieldSoft = 0xFFC9CCD4,
)

private fun channel(value: Int): Double {
    val c = value / 255.0
    return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}

private fun luminance(argb: Long): Double {
    val r = ((argb shr 16) and 0xFF).toInt()
    val g = ((argb shr 8) and 0xFF).toInt()
    val b = (argb and 0xFF).toInt()
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
}

/** Relación de contraste WCAG entre dos colores ARGB (de 1:1 a 21:1). AA exige 4.5 para texto normal. */
internal fun contrastRatio(foreground: Long, background: Long): Double {
    val a = luminance(foreground)
    val b = luminance(background)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}
