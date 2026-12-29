package my.perisaimuslim

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Memainkan rakaman doa satu demi satu. */
class Pemain(private val konteks: Context, private val perlahan: () -> Boolean) {
    var idSemasa by mutableStateOf<Int?>(null); private set
    /** Benar semasa "Dengar Semua": halaman ikut menatal. */
    var berturutan by mutableStateOf(false); private set
    var ralat by mutableStateOf(false); private set

    private var giliran = ArrayDeque<Int>()
    private var mp: MediaPlayer? = null
    private val audio = konteks.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    // Berhenti untuk panggilan atau audio lain, tetapi bukan untuk bunyi mesej yang singkat.
    private val fokus = AudioManager.OnAudioFocusChangeListener {
        if (it == AudioManager.AUDIOFOCUS_LOSS || it == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) henti()
    }

    fun main(id: List<Int>, berturutan: Boolean = false) {
        henti()
        @Suppress("DEPRECATION")
        val dapat = audio.requestAudioFocus(fokus, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        if (dapat != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) { ralat = true; return }
        this.berturutan = berturutan
        giliran = ArrayDeque(id)
        seterusnya()
    }

    private fun seterusnya() {
        lepas()
        val id = giliran.removeFirstOrNull() ?: return henti()
        try {
            mp = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                konteks.assets.openFd("audio/$id.mp3").use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                setOnCompletionListener { seterusnya() }
                setOnErrorListener { _, _, _ -> gagal(); true }
                prepare()
                start()
            }
            idSemasa = id
            kemasKiniKelajuan()
        } catch (e: Exception) {
            Log.e("Pemain", "Rakaman $id gagal dimainkan", e)
            gagal()
        }
    }

    fun kemasKiniKelajuan() {
        val p = mp ?: return
        try {
            p.playbackParams = p.playbackParams.setSpeed(if (perlahan()) 0.75f else 1f)
        } catch (e: Exception) {
            Log.w("Pemain", "Telefon ini tidak menyokong kelajuan perlahan", e)
        }
    }

    private fun gagal() { henti(); ralat = true }

    fun henti() {
        giliran.clear()
        lepas()
        idSemasa = null
        berturutan = false
        ralat = false
        @Suppress("DEPRECATION")
        audio.abandonAudioFocus(fokus)
    }

    private fun lepas() {
        mp?.run { setOnCompletionListener(null); setOnErrorListener(null); release() }
        mp = null
    }
}
