package my.perisaimuslim

import android.app.UiModeManager
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import my.perisaimuslim.ui.Aplikasi
import my.perisaimuslim.ui.Palet
import my.perisaimuslim.ui.gelap

class MainActivity : ComponentActivity() {
    private lateinit var simpanan: Simpanan
    private lateinit var pemain: Pemain
    private var bukaan by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        simpanan = buatSimpanan(this)
        pemain = Pemain(this) { simpanan.perlahan }
        val kandungan = Kandungan.baca(assets.open("doa.json").bufferedReader().use { it.readText() })
        if (savedInstanceState == null) bukaan = intent.getStringExtra(Peringatan.KUNCI)
        Peringatan.susun(this, simpanan.peringatan)
        setContent {
            val gelap = simpanan.mod.gelap()
            LaunchedEffect(gelap) { warnakanBar(gelap) }
            LaunchedEffect(simpanan.mod) { beritahuTelefon(simpanan.mod) }
            Aplikasi(kandungan, simpanan, pemain, kemaskini, bukaan) { bukaan = null }
        }
    }

    private val kemaskini by lazy { Kemaskini(prefs(this)) }

    /** Ikon jam dan bateri mesti kelihatan pada latar cerah dan gelap. */
    private fun warnakanBar(gelap: Boolean) {
        val latar = (if (gelap) Palet.Gelap else Palet.Cerah).Latar.toArgb()
        val gaya = if (gelap) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(gaya, if (gelap) SystemBarStyle.dark(latar) else SystemBarStyle.light(latar, Color.BLACK))
        window.setBackgroundDrawable(latar.toDrawable())
    }

    /** Supaya skrin pembukaan aplikasi tidak menyilau dalam mod gelap (Android 12 ke atas). */
    private fun beritahuTelefon(m: ModPaparan) {
        if (Build.VERSION.SDK_INT < 31) return
        getSystemService(UiModeManager::class.java).setApplicationNightMode(when (m) {
            ModPaparan.CERAH -> UiModeManager.MODE_NIGHT_NO
            ModPaparan.GELAP -> UiModeManager.MODE_NIGHT_YES
            ModPaparan.TELEFON -> UiModeManager.MODE_NIGHT_AUTO
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        bukaan = intent.getStringExtra(Peringatan.KUNCI)
    }

    override fun onStart() { super.onStart(); simpanan.segarkanHari(); lifecycleScope.launch { kemaskini.semakHarian() } }

    override fun onStop() { pemain.henti(); super.onStop() }
}
