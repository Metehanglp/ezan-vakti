package com.ezanvakti.app.service

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

data class QuranReciter(
    val id: String,
    val displayName: String
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val currentSurah: Int = 1,
    val currentAyah: Int = 1,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val repeatAyah: Boolean = false,
    val autoNextSurah: Boolean = true,
    val reciterId: String = "ar.alafasy",
    val downloadProgress: Float? = null,
    val downloadedSurahs: Set<Int> = emptySet(),
    val error: String? = null
)

class QuranAudioPlayer(private val context: Context) {

    val reciters = listOf(
        QuranReciter("ar.alafasy", "Mişâri Râşid el-Afâsî"),
        QuranReciter("ar.husary", "Mahmûd Halîl el-Husarî"),
        QuranReciter("ar.minshawi", "Muhammed Sıddîk el-Minşâvî"),
        QuranReciter("ar.abdulbasitmurattal", "Abdülbâsıt Abdüssamed")
    )

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: ExoPlayer? = null
    private val httpClient = OkHttpClient()
    private val scope = CoroutineScope(Dispatchers.Main)

    private var currentSurahAyahCount = 7
    private var onAutoNextSurahCallback: ((Int) -> Unit)? = null

    init {
        refreshDownloadedSet()
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        return player ?: ExoPlayer.Builder(context).build().also { exo ->
            exo.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _state.value = _state.value.copy(isPlaying = isPlaying)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        val s = _state.value
                        if (s.repeatAyah) {
                            playAyah(s.currentSurah, s.currentAyah, currentSurahAyahCount)
                        } else if (s.currentAyah < currentSurahAyahCount) {
                            playAyah(s.currentSurah, s.currentAyah + 1, currentSurahAyahCount)
                        } else if (s.autoNextSurah && s.currentSurah < 114) {
                            onAutoNextSurahCallback?.invoke(s.currentSurah + 1)
                        }
                    }
                }
            })
            player = exo
        }
    }

    fun setOnAutoNextSurah(callback: (Int) -> Unit) {
        onAutoNextSurahCallback = callback
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int, totalAyahsInSurah: Int) {
        currentSurahAyahCount = totalAyahsInSurah
        val s = _state.value
        val reciter = s.reciterId
        val localFile = getLocalAyahFile(reciter, surahNumber, ayahNumber)
        val uri = if (localFile.exists()) {
            Uri.fromFile(localFile)
        } else {
            val globalNum = globalAyahNumber(surahNumber, ayahNumber)
            Uri.parse("https://cdn.islamic.network/quran/audio/128/$reciter/$globalNum.mp3")
        }

        val exo = getOrCreatePlayer()
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.setPlaybackSpeed(s.speed)
        exo.volume = s.volume
        exo.prepare()
        exo.play()

        _state.value = s.copy(
            currentSurah = surahNumber,
            currentAyah = ayahNumber,
            isPlaying = true,
            error = null
        )
    }

    fun togglePlayPause() {
        val exo = getOrCreatePlayer()
        if (exo.isPlaying) {
            exo.pause()
        } else if (exo.mediaItemCount == 0) {
            val s = _state.value
            playAyah(s.currentSurah, s.currentAyah, currentSurahAyahCount)
        } else {
            exo.play()
        }
    }

    fun nextAyah() {
        val s = _state.value
        if (s.currentAyah < currentSurahAyahCount) {
            playAyah(s.currentSurah, s.currentAyah + 1, currentSurahAyahCount)
        }
    }

    fun prevAyah() {
        val s = _state.value
        if (s.currentAyah > 1) {
            playAyah(s.currentSurah, s.currentAyah - 1, currentSurahAyahCount)
        }
    }

    fun setSpeed(speed: Float) {
        player?.setPlaybackSpeed(speed)
        _state.value = _state.value.copy(speed = speed)
    }

    fun setVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        player?.volume = v
        _state.value = _state.value.copy(volume = v)
    }

    fun toggleRepeat() {
        _state.value = _state.value.copy(repeatAyah = !_state.value.repeatAyah)
    }

    fun toggleAutoNextSurah() {
        _state.value = _state.value.copy(autoNextSurah = !_state.value.autoNextSurah)
    }

    fun setReciter(reciterId: String) {
        _state.value = _state.value.copy(reciterId = reciterId)
        refreshDownloadedSet()
    }

    fun downloadSurahAudio(surahNumber: Int, totalAyahs: Int) {
        val reciter = _state.value.reciterId
        scope.launch {
            _state.value = _state.value.copy(downloadProgress = 0f, error = null)
            try {
                withContext(Dispatchers.IO) {
                    for (ayah in 1..totalAyahs) {
                        val file = getLocalAyahFile(reciter, surahNumber, ayah)
                        if (!file.exists()) {
                            file.parentFile?.mkdirs()
                            val globalNum = globalAyahNumber(surahNumber, ayah)
                            val url = "https://cdn.islamic.network/quran/audio/128/$reciter/$globalNum.mp3"
                            val req = Request.Builder().url(url).build()
                            httpClient.newCall(req).execute().use { resp ->
                                if (!resp.isSuccessful) throw IllegalStateException("İndirme hatası: ${resp.code}")
                                resp.body?.byteStream()?.use { input ->
                                    file.outputStream().use { out -> input.copyTo(out) }
                                }
                            }
                        }
                        _state.value = _state.value.copy(downloadProgress = ayah.toFloat() / totalAyahs)
                    }
                }
                refreshDownloadedSet()
                _state.value = _state.value.copy(downloadProgress = null)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    downloadProgress = null,
                    error = "Ses indirilemedi: ${e.localizedMessage ?: "Bağlantı hatası"}"
                )
            }
        }
    }

    private fun refreshDownloadedSet() {
        val reciter = _state.value.reciterId
        val dir = File(context.filesDir, "quran_audio/$reciter")
        val downloaded = if (dir.exists()) {
            dir.listFiles()?.mapNotNull { it.name.toIntOrNull() }?.toSet() ?: emptySet()
        } else {
            emptySet()
        }
        _state.value = _state.value.copy(downloadedSurahs = downloaded)
    }

    private fun getLocalAyahFile(reciter: String, surah: Int, ayah: Int): File {
        return File(context.filesDir, "quran_audio/$reciter/$surah/$ayah.mp3")
    }

    private fun globalAyahNumber(surahNumber: Int, ayahNumber: Int): Int {
        val counts = com.ezanvakti.app.data.local.SurahCatalog.allSurahs
        var total = 0
        for (s in counts) {
            if (s.number < surahNumber) total += s.ayahCount else break
        }
        return total + ayahNumber
    }

    fun release() {
        player?.release()
        player = null
    }
}
