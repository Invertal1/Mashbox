package com.mashbox.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import com.mashbox.game.data.GameSettings
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/** Все звуки синтезируются в коде (без внешних файлов, работает офлайн). */
object SoundFx {
    private const val SR = 22050
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var sound = true
    private var music = true
    private var vibration = true
    private var active = false
    private var musicTrack: AudioTrack? = null

    fun init(c: Context) {
        vibrator = c.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun sync(s: GameSettings) {
        sound = s.sound
        vibration = s.vibration
        music = s.music
        if (music) startMusic() else stopMusic()
    }

    fun resume() { active = true; if (music) startMusic() }
    fun pause() { active = false; stopMusic() }

    private fun startMusic() {
        if (!active || !music || musicTrack != null) return
        val seq = doubleArrayOf(220.0, 261.63, 329.63, 392.0, 440.0, 392.0, 329.63, 261.63,
            196.0, 261.63, 329.63, 392.0, 329.63, 261.63, 246.94, 196.0)
        musicTrack = playPcm(synth(seq.map { it to 280 }, 0.10), true)
    }

    private fun stopMusic() {
        musicTrack?.let { try { it.stop(); it.release() } catch (e: Exception) { /* ignore */ } }
        musicTrack = null
    }

    private fun synth(notes: List<Pair<Double, Int>>, vol: Double): ShortArray {
        val total = notes.sumOf { it.second * SR / 1000 }
        val out = ShortArray(maxOf(total, 2048))
        var pos = 0
        for ((f, ms) in notes) {
            val n = ms * SR / 1000
            for (i in 0 until n) {
                val tt = i.toDouble() / SR
                val att = minOf(1.0, i / 150.0)
                val dec = 1.0 - i.toDouble() / n
                val v = (sin(2 * PI * f * tt) * 0.75 + sin(4 * PI * f * tt) * 0.2) * att * dec * vol
                out[pos + i] = (v * Short.MAX_VALUE).toInt().toShort()
            }
            pos += n
        }
        return out
    }

    private fun playPcm(data: ShortArray, loop: Boolean): AudioTrack? = try {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            )
            .setAudioFormat(
                AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SR).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
            )
            .setBufferSizeInBytes(data.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(data, 0, data.size)
        if (loop) track.setLoopPoints(0, data.size, -1)
        track.play()
        if (!loop) {
            handler.postDelayed({
                try { track.release() } catch (e: Exception) { /* ignore */ }
            }, data.size * 1000L / SR + 300)
        }
        track
    } catch (e: Exception) {
        null
    }

    private fun sfx(notes: List<Pair<Double, Int>>, vol: Double) {
        if (!sound) return
        playPcm(synth(notes, vol), false)
    }

    fun tap() = sfx(listOf(880.0 to 45), 0.25)
    fun tick() = sfx(listOf(520.0 to 30), 0.22)
    fun whoosh() = sfx((0 until 10).map { (300.0 + it * 90) to 30 }, 0.25)
    fun claim() = sfx(listOf(660.0 to 80, 880.0 to 80, 1100.0 to 160), 0.3)
    fun reveal(rarity: Int) {
        val n = 3 + rarity
        sfx((0 until n).map { 440.0 * 2.0.pow(it / 4.0) to (if (it == n - 1) 420 else 100) }, 0.32)
    }

    fun buzz(ms: Long) {
        if (!vibration) return
        try {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) { /* ignore */ }
    }
}
