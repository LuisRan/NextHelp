package com.zeedatik.nexthelp

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** Frecuencia de muestreo de todo el audio del juego (mono, 16 bits). */
internal const val SAMPLE_RATE = 22050

internal enum class Wave { Square, Triangle, Sine, Noise }

/** Frecuencia en Hz de una nota MIDI (69 = La4 = 440 Hz). */
internal fun midiFrequency(note: Int): Double = 440.0 * 2.0.pow((note - 69) / 12.0)

/**
 * Genera un tono: [startHz] a [endHz] con barrido exponencial, [seconds] de duración y una envolvente de
 * ataque de 2 ms y caída `(1 - t)^decayPower`. Para [Wave.Noise] la frecuencia se ignora y el ruido
 * (registro LFSR de 15 bits, determinista según [seed]) se mantiene [noiseHoldHz] veces por segundo.
 * La salida queda entre `-volume` y `volume`.
 */
internal fun renderTone(
    wave: Wave,
    startHz: Double,
    endHz: Double,
    seconds: Double,
    volume: Float,
    duty: Double = 0.5,
    decayPower: Double = 1.5,
    seed: Int = 1,
    noiseHoldHz: Double = 6000.0,
): FloatArray {
    val n = (seconds * SAMPLE_RATE).toInt().coerceAtLeast(1)
    val out = FloatArray(n)
    val attack = (0.002 * SAMPLE_RATE).toInt().coerceAtLeast(1)
    var phase = 0.0
    var lfsr = (seed and 0x7FFF).let { if (it == 0) 1 else it }
    var held = 1f
    var counter = 0.0
    val ratio = if (startHz > 0.0 && endHz > 0.0) endHz / startHz else 1.0
    for (i in 0 until n) {
        val t = i.toDouble() / n
        phase += startHz * ratio.pow(t) / SAMPLE_RATE
        phase -= floor(phase)
        val raw = when (wave) {
            Wave.Square -> if (phase < duty) 1f else -1f
            Wave.Triangle -> (4.0 * abs(phase - 0.5) - 1.0).toFloat()
            Wave.Sine -> sin(2.0 * PI * phase).toFloat()
            Wave.Noise -> {
                counter += noiseHoldHz / SAMPLE_RATE
                if (counter >= 1.0) {
                    counter -= 1.0
                    val bit = (lfsr xor (lfsr shr 1)) and 1
                    lfsr = (lfsr shr 1) or (bit shl 14)
                    held = if (lfsr and 1 == 0) 1f else -1f
                }
                held
            }
        }
        val envelope = (1.0 - t).pow(decayPower) * min(1.0, (i + 1).toDouble() / attack)
        out[i] = (raw * envelope * volume).toFloat()
    }
    return out
}

/** Suma [source] en [target] desde [offset]; si se pasa del final da la vuelta, lo que hace que los bucles no tengan cortes. */
internal fun mixInto(target: FloatArray, source: FloatArray, offset: Int) {
    if (target.isEmpty()) return
    for (i in source.indices) {
        val index = Math.floorMod(offset + i, target.size)
        target[index] += source[i]
    }
}

/** Convierte la mezcla (−1..1) a PCM de 16 bits, recortando lo que se pase. */
internal fun toPcm(buffer: FloatArray): ShortArray =
    ShortArray(buffer.size) { (buffer[it].coerceIn(-1f, 1f) * 32767f).toInt().toShort() }

/**
 * Limitador suave: `tanh(drive · x)`. Deja pasar casi igual lo suave y redondea los picos en lugar de recortarlos,
 * así varias voces a la vez no producen el chasquido de un recorte duro.
 */
internal fun softClip(buffer: FloatArray, drive: Float = 1.1f): FloatArray =
    FloatArray(buffer.size) { kotlin.math.tanh(buffer[it] * drive) }
