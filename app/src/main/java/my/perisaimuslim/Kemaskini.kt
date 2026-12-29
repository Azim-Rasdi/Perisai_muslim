package my.perisaimuslim

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class Keluaran(val versi: String, val pautan: String)

enum class Semakan { BELUM, SEDANG, TERKINI, GAGAL }

/** Menyemak versi baharu di GitHub. Tiada maklumat pengguna dihantar; bacaan tidak bergantung padanya. */
class Kemaskini(
    private val prefs: SharedPreferences,
    val versi: String = BuildConfig.VERSION_NAME,
    private val hariIni: () -> String = ::tarikhHariIni,
    private val konteks: CoroutineContext = Dispatchers.IO,
    private val ambil: () -> String = ::ambilDariGitHub,
) {
    private var diketahui by mutableStateOf(
        prefs.getString("versi-baharu", null)?.let { v -> prefs.getString("versi-pautan", null)?.let { Keluaran(v, it) } })
    var semakan by mutableStateOf(Semakan.BELUM); private set

    /** Null jika versi yang dipasang sudah terkini, termasuk sebaik sahaja kemas kini dipasang. */
    val baharu get() = diketahui?.takeIf { lebihBaharu(it.versi, versi) }

    /** Sekali sehari. Jika gagal (tiada internet), dicuba semula apabila aplikasi dibuka lagi. */
    suspend fun semakHarian() { if (prefs.getString("versi-hari", null) != hariIni()) semak() }

    suspend fun semak() {
        if (semakan == Semakan.SEDANG) return
        semakan = Semakan.SEDANG
        try {
            val k = withContext(konteks) { bacaKeluaran(ambil()) }
            diketahui = k
            prefs.edit { putString("versi-baharu", k.versi); putString("versi-pautan", k.pautan); putString("versi-hari", hariIni()) }
            semakan = Semakan.TERKINI
        } catch (e: CancellationException) {
            semakan = Semakan.BELUM
            throw e
        } catch (_: Exception) {
            semakan = Semakan.GAGAL
        }
    }

    companion object {
        /** Repositori ini. Mesti awam supaya telefon boleh menyemak tanpa akaun. */
        const val REPO = "Azim-Rasdi/Perisai_muslim"

        fun lebihBaharu(a: String, b: String): Boolean {
            val (x, y) = listOf(a, b).map { v -> v.split('.').map { it.toInt() } }
            for (i in 0 until maxOf(x.size, y.size)) {
                val beza = x.getOrElse(i) { 0 } - y.getOrElse(i) { 0 }
                if (beza != 0) return beza > 0
            }
            return false
        }

        /** Hanya menerima fail APK dari repositori kita sendiri. */
        fun bacaKeluaran(json: String): Keluaran {
            val o = JSONObject(json)
            val versi = o.getString("tag_name").removePrefix("v")
            require(Regex("\\d{1,6}(\\.\\d{1,6}){0,3}").matches(versi)) { "Versi tidak sah" }
            val fail = o.getJSONArray("assets")
            val pautan = (0 until fail.length()).map { fail.getJSONObject(it).getString("browser_download_url") }
                .first { it.startsWith("https://github.com/$REPO/releases/download/", ignoreCase = true) && it.endsWith(".apk") }
            return Keluaran(versi, pautan)
        }
    }
}

private fun ambilDariGitHub(): String {
    val c = URL("https://api.github.com/repos/${Kemaskini.REPO}/releases/latest").openConnection() as HttpURLConnection
    try {
        c.connectTimeout = 10_000
        c.readTimeout = 10_000
        c.setRequestProperty("Accept", "application/vnd.github+json")
        c.setRequestProperty("User-Agent", "PerisaiMuslim")
        check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
        return c.inputStream.bufferedReader().use { it.readText() }
    } finally {
        c.disconnect()
    }
}
