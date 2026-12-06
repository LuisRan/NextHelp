package com.zeedatik.nexthelp

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors

/** Tema de música que corresponde al estado: 0 centro, 1 fábrica y 2 jefe. */
internal fun musicThemeFor(state: ArcadeState): Int = when {
    state.level >= 3 && state.bossSpawned -> 2
    else -> (state.level - 1).coerceIn(0, 1)
}

/**
 * Reproduce la música y los efectos sintetizados por código. Todo el audio se genera una vez en un hilo
 * aparte y se guarda en pistas `AudioTrack` estáticas; llama a [release] al salir del juego.
 */
internal class GameAudio {
    private val executor = Executors.newSingleThreadExecutor()
    private val lock = Any()
    private val sfx = HashMap<SoundEvent, Array<AudioTrack>>()
    private val sfxNext = HashMap<SoundEvent, Int>()
    private val music = arrayOfNulls<AudioTrack>(MusicThemes.size)

    private var ready = false
    private var released = false
    private var muted = false
    private var wantedTheme = -1
    private var playingTheme = -1
    private var pausedTheme = -1

    init { executor.execute { load() } }

    private fun track(pcm: ShortArray, loop: Boolean, volume: Float): AudioTrack {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        if (loop) track.setLoopPoints(0, pcm.size, -1)
        track.setVolume(volume)
        return track
    }

    private fun load() {
        try {
            val loadedSfx = SoundEvent.entries.associateWith { event ->
                val pcm = Sfx.forEvent(event)
                val copies = if (event.name.startsWith("Shoot")) 3 else 1
                Array(copies) { track(pcm, loop = false, volume = 1f) }
            }
            val loadedMusic = MusicThemes.indices.map { track(buildMusic(it), loop = true, volume = 0.5f) }
            synchronized(lock) {
                if (released) {
                    loadedSfx.values.forEach { tracks -> tracks.forEach { it.release() } }
                    loadedMusic.forEach { it.release() }
                    return
                }
                sfx.putAll(loadedSfx)
                loadedMusic.forEachIndexed { i, t -> music[i] = t }
                ready = true
                applyMusic()
            }
        } catch (failure: Exception) {
            // Sin audio la partida sigue funcionando.
        }
    }

    fun play(event: SoundEvent) = synchronized(lock) {
        if (muted || !ready || released) return@synchronized
        val tracks = sfx[event] ?: return@synchronized
        val index = (sfxNext[event] ?: 0) % tracks.size
        sfxNext[event] = index + 1
        runCatching {
            val t = tracks[index]
            t.stop()
            t.reloadStaticData()
            t.play()
        }
    }

    /** Elige la música: [theme] 0..2, o -1 para pausarla. Volver al mismo tema reanuda donde se quedó. */
    fun setMusic(theme: Int) = synchronized(lock) {
        wantedTheme = theme
        applyMusic()
    }

    fun setMuted(value: Boolean) = synchronized(lock) {
        muted = value
        applyMusic()
    }

    private fun applyMusic() {
        if (!ready || released) return
        val target = if (muted) -1 else wantedTheme
        runCatching {
            if (target == -1) {
                if (playingTheme >= 0) {
                    music[playingTheme]?.pause()
                    pausedTheme = playingTheme
                    playingTheme = -1
                }
                return
            }
            if (target == playingTheme) return
            if (playingTheme >= 0) music[playingTheme]?.stop()
            val next = music[target] ?: return
            if (target != pausedTheme) {
                next.stop()
                next.reloadStaticData()
            }
            next.play()
            playingTheme = target
            pausedTheme = -1
        }
    }

    fun release() = synchronized(lock) {
        if (released) return@synchronized
        released = true
        executor.shutdownNow()
        runCatching {
            sfx.values.forEach { tracks -> tracks.forEach { it.release() } }
            music.forEach { it?.release() }
        }
        sfx.clear()
    }
}
