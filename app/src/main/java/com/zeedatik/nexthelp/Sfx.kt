package com.zeedatik.nexthelp

/** Eventos del juego que hacen ruido. */
internal enum class SoundEvent {
    ShootPistol, ShootShotgun, ShootRay, ShootGrenade,
    Explosion, BigExplosion, Hurt, Jump, Switch, GameOver, Boss, LevelUp, ComboUp
}

internal fun shootEvent(weapon: Int): SoundEvent = when (weapon) {
    1 -> SoundEvent.ShootShotgun
    2 -> SoundEvent.ShootRay
    3 -> SoundEvent.ShootGrenade
    else -> SoundEvent.ShootPistol
}

/** Efectos de sonido sintetizados. Cada función devuelve PCM mono de 16 bits a [SAMPLE_RATE]. */
internal object Sfx {
    private fun mix(seconds: Double, vararg layers: Pair<Double, FloatArray>): ShortArray {
        val buffer = FloatArray((seconds * SAMPLE_RATE).toInt())
        layers.forEach { (at, samples) -> mixInto(buffer, samples, (at * SAMPLE_RATE).toInt()) }
        return toPcm(softClip(buffer))
    }

    fun forEvent(event: SoundEvent): ShortArray = when (event) {
        SoundEvent.ShootPistol -> mix(0.12, 0.0 to renderTone(Wave.Square, 1700.0, 320.0, 0.10, 0.38f, duty = 0.25, decayPower = 2.0))
        SoundEvent.ShootShotgun -> mix(
            0.2,
            0.0 to renderTone(Wave.Noise, 0.0, 0.0, 0.17, 0.42f, decayPower = 2.2, noiseHoldHz = 9000.0),
            0.0 to renderTone(Wave.Square, 190.0, 70.0, 0.12, 0.30f, decayPower = 2.0),
        )
        SoundEvent.ShootRay -> mix(0.22, 0.0 to renderTone(Wave.Square, 520.0, 2800.0, 0.19, 0.30f, duty = 0.125, decayPower = 1.2))
        SoundEvent.ShootGrenade -> mix(
            0.26,
            0.0 to renderTone(Wave.Square, 260.0, 80.0, 0.22, 0.38f, decayPower = 1.6),
            0.0 to renderTone(Wave.Noise, 0.0, 0.0, 0.08, 0.20f, noiseHoldHz = 5000.0),
        )
        SoundEvent.Explosion -> mix(
            0.4,
            0.0 to renderTone(Wave.Noise, 0.0, 0.0, 0.36, 0.42f, decayPower = 1.8, seed = 7, noiseHoldHz = 7000.0),
            0.0 to renderTone(Wave.Sine, 130.0, 38.0, 0.32, 0.40f, decayPower = 1.5),
        )
        SoundEvent.BigExplosion -> mix(
            1.0,
            0.0 to renderTone(Wave.Noise, 0.0, 0.0, 0.95, 0.45f, decayPower = 1.4, seed = 11, noiseHoldHz = 4500.0),
            0.0 to renderTone(Wave.Sine, 110.0, 30.0, 0.85, 0.42f, decayPower = 1.3),
            0.12 to renderTone(Wave.Noise, 0.0, 0.0, 0.5, 0.25f, decayPower = 1.6, seed = 3, noiseHoldHz = 9000.0),
        )
        SoundEvent.Hurt -> mix(0.34, 0.0 to renderTone(Wave.Square, 720.0, 110.0, 0.32, 0.42f, decayPower = 1.1))
        SoundEvent.Jump -> mix(0.16, 0.0 to renderTone(Wave.Square, 260.0, 820.0, 0.13, 0.30f, duty = 0.5, decayPower = 1.4))
        SoundEvent.Switch -> mix(
            0.16,
            0.0 to renderTone(Wave.Square, 880.0, 880.0, 0.05, 0.28f, decayPower = 0.8),
            0.06 to renderTone(Wave.Square, 1320.0, 1320.0, 0.06, 0.28f, decayPower = 0.8),
        )
        SoundEvent.GameOver -> mix(
            1.1,
            0.0 to renderTone(Wave.Triangle, midiFrequency(69), midiFrequency(69), 0.22, 0.55f, decayPower = 0.8),
            0.24 to renderTone(Wave.Triangle, midiFrequency(65), midiFrequency(65), 0.22, 0.55f, decayPower = 0.8),
            0.48 to renderTone(Wave.Triangle, midiFrequency(62), midiFrequency(62), 0.22, 0.55f, decayPower = 0.8),
            0.72 to renderTone(Wave.Triangle, midiFrequency(57), midiFrequency(57), 0.38, 0.55f, decayPower = 1.2),
        )
        SoundEvent.Boss -> mix(
            0.9,
            0.0 to renderTone(Wave.Square, 90.0, 220.0, 0.7, 0.40f, duty = 0.25, decayPower = 0.6),
            0.0 to renderTone(Wave.Noise, 0.0, 0.0, 0.5, 0.22f, decayPower = 1.0, noiseHoldHz = 3000.0),
        )
        SoundEvent.LevelUp -> mix(
            0.5,
            0.0 to renderTone(Wave.Square, midiFrequency(72), midiFrequency(72), 0.09, 0.3f, decayPower = 0.8),
            0.1 to renderTone(Wave.Square, midiFrequency(76), midiFrequency(76), 0.09, 0.3f, decayPower = 0.8),
            0.2 to renderTone(Wave.Square, midiFrequency(79), midiFrequency(79), 0.09, 0.3f, decayPower = 0.8),
            0.3 to renderTone(Wave.Square, midiFrequency(84), midiFrequency(84), 0.2, 0.3f, decayPower = 1.1),
        )
        SoundEvent.ComboUp -> mix(
            0.2,
            0.0 to renderTone(Wave.Square, midiFrequency(84), midiFrequency(84), 0.05, 0.22f, duty = 0.25, decayPower = 0.8),
            0.05 to renderTone(Wave.Square, midiFrequency(88), midiFrequency(88), 0.05, 0.22f, duty = 0.25, decayPower = 0.8),
            0.1 to renderTone(Wave.Square, midiFrequency(91), midiFrequency(91), 0.08, 0.22f, duty = 0.25, decayPower = 1.0),
        )
    }
}

/** Qué suena al pasar de [prev] a [next]: compara los dos estados del motor. */
internal fun soundEvents(prev: ArcadeState, next: ArcadeState): List<SoundEvent> {
    val events = mutableListOf<SoundEvent>()
    if (next.shotFlash > prev.shotFlash && next.bullets.size > prev.bullets.size) events.add(shootEvent(next.weapon))
    val fresh = next.explosions.filter { it.age == 0 }
    if (fresh.isNotEmpty()) events.add(if (fresh.any { it.big }) SoundEvent.BigExplosion else SoundEvent.Explosion)
    if (next.lives < prev.lives && next.lives > 0) events.add(SoundEvent.Hurt)
    if (prev.jump <= 0f && next.jump > 0f) events.add(SoundEvent.Jump)
    if (next.weapon != prev.weapon) events.add(SoundEvent.Switch)
    if (!prev.bossSpawned && next.bossSpawned) events.add(SoundEvent.Boss)
    if (next.level > prev.level) events.add(SoundEvent.LevelUp)
    if (next.combo > prev.combo && next.combo >= 3) events.add(SoundEvent.ComboUp)
    if (!prev.finished && next.finished) events.add(SoundEvent.GameOver)
    return events
}
