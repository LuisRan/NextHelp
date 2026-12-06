package com.zeedatik.nexthelp

/** Acorde: nota raíz MIDI y semitonos de la tercera (3 menor, 4 mayor). */
internal class Chord(val root: Int, val third: Int)

/** Receta de un tema: tempo, 8 compases de acordes, sonido del solista y ritmo de la batería. */
internal class ThemeSpec(
    val bpm: Int,
    val chords: List<Chord>,
    val leadDuty: Double,
    val bassMode: Int,
    val kickSteps: Set<Int>,
    val snareSteps: Set<Int>,
    val hatEvery: Int,
    val motifs: List<IntArray>,
)

internal const val STEPS_PER_BAR = 16

private val Am = Chord(45, 3); private val F2 = Chord(41, 4); private val C3 = Chord(48, 4)
private val G2 = Chord(43, 4); private val E2 = Chord(40, 4)

internal val MusicThemes: List<ThemeSpec> = listOf(
    // 0 · Centro: La menor, 156 ppm.
    ThemeSpec(156, listOf(Am, F2, C3, G2, Am, F2, G2, E2), 0.25, 0, setOf(0, 8, 10), setOf(4, 12), 2,
        listOf(intArrayOf(3, -1, 3, 2, 1, -1, 2, 3), intArrayOf(3, -1, 4, 3, 2, -1, 3, 5))),
    // 1 · Fábrica: Re menor, 168 ppm, solista más áspero y bajo en semicorcheas.
    ThemeSpec(168, listOf(Chord(50, 3), Chord(46, 4), Chord(41, 4), Chord(48, 4), Chord(50, 3), Chord(43, 3), Chord(45, 4), Chord(45, 4)),
        0.125, 1, setOf(0, 3, 8, 11), setOf(4, 12), 1,
        listOf(intArrayOf(4, -1, 3, -1, 2, 3, -1, 4), intArrayOf(3, 3, -1, 2, 1, -1, 2, 3))),
    // 2 · Jefe: Mi menor, 180 ppm, bombo en cada pulso.
    ThemeSpec(180, listOf(Chord(40, 3), Chord(48, 4), Chord(50, 4), Chord(47, 4), Chord(40, 3), Chord(48, 4), Chord(50, 4), Chord(47, 4)),
        0.25, 2, setOf(0, 4, 8, 12), setOf(4, 12), 1,
        listOf(intArrayOf(5, 3, 5, 3, 4, 2, 4, 2), intArrayOf(5, -1, 5, 4, 3, -1, 4, 5))),
)

private const val MUSIC_GAIN = 0.78f

private val ArpPattern = intArrayOf(0, 1, 2, 3, 2, 1, 2, 3, 0, 1, 2, 3, 2, 1, 2, 1)
private val BassEighths = intArrayOf(0, 0, 12, 0, 0, 0, 12, 7)

/** Muestras que dura un paso (semicorchea) del tema. */
internal fun stepSamples(bpm: Int): Int = (SAMPLE_RATE * 60.0 / bpm / 4.0).toInt()

/** Muestras totales del bucle de un tema: compases × 16 pasos. */
internal fun loopSamples(spec: ThemeSpec): Int = spec.chords.size * STEPS_PER_BAR * stepSamples(spec.bpm)

/** Sintetiza un bucle completo del tema [theme] (0 centro, 1 fábrica, 2 jefe) como PCM de 16 bits. */
internal fun buildMusic(theme: Int): ShortArray {
    val spec = MusicThemes[theme.coerceIn(0, MusicThemes.lastIndex)]
    val step = stepSamples(spec.bpm)
    val stepSeconds = step.toDouble() / SAMPLE_RATE
    val buffer = FloatArray(loopSamples(spec))

    fun note(at: Int, midi: Int, steps: Double, wave: Wave, volume: Float, duty: Double = 0.5, decay: Double = 1.2) {
        val f = midiFrequency(midi)
        mixInto(buffer, renderTone(wave, f, f, steps * stepSeconds, volume, duty, decay), at)
    }

    spec.chords.forEachIndexed { bar, chord ->
        val tones = intArrayOf(0, chord.third, 7, 12, 12 + chord.third, 19)
        val motif = spec.motifs[bar % spec.motifs.size]
        for (s in 0 until STEPS_PER_BAR) {
            val at = (bar * STEPS_PER_BAR + s) * step
            // Bajo triangular.
            when (spec.bassMode) {
                0 -> if (s % 2 == 0) note(at, chord.root + BassEighths[s / 2], 1.7, Wave.Triangle, .50f, decay = 0.9)
                1 -> note(at, chord.root + if (s % 4 == 2) 12 else 0, 1.2, Wave.Triangle, .46f, decay = 1.0)
                else -> note(at, chord.root + if (s % 8 == 6) 12 else 0, 1.2, Wave.Triangle, .50f, decay = 1.0)
            }
            // Arpegio rápido del solista.
            note(at, chord.root + 24 + tones[ArpPattern[s].coerceAtMost(3)], 0.9, Wave.Square, .10f, spec.leadDuty, 1.3)
            // Melodía a corcheas.
            if (s % 2 == 0) {
                val idx = motif[s / 2]
                if (idx >= 0) note(at, chord.root + 24 + tones[idx], 1.8, Wave.Square, .17f, 0.5, 1.1)
            }
            // Batería.
            if (s in spec.kickSteps) mixInto(buffer, renderTone(Wave.Sine, 170.0, 45.0, .13, .70f, decayPower = 2.2), at)
            if (s in spec.snareSteps) {
                mixInto(buffer, renderTone(Wave.Noise, 0.0, 0.0, .11, .34f, decayPower = 2.0, seed = 5 + s, noiseHoldHz = 11000.0), at)
                mixInto(buffer, renderTone(Wave.Sine, 210.0, 150.0, .08, .16f, decayPower = 2.0), at)
            }
            if (s % spec.hatEvery == 0) {
                val accent = if (s % 4 == 0) .13f else .07f
                mixInto(buffer, renderTone(Wave.Noise, 0.0, 0.0, .03, accent, decayPower = 1.0, seed = 9 + s, noiseHoldHz = 20000.0), at)
            }
        }
    }
    // Ganancia de la mezcla: deja margen para que las voces simultáneas no distorsionen.
    for (i in buffer.indices) buffer[i] *= MUSIC_GAIN
    return toPcm(softClip(buffer))
}
