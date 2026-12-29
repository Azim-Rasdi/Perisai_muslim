package my.perisaimuslim

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import my.perisaimuslim.ui.Aplikasi

class MainActivity : ComponentActivity() {
    private lateinit var simpanan: Simpanan
    private lateinit var pemain: Pemain
    private var bukaan by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            SystemBarStyle.light(Color.WHITE, Color.BLACK),
        )
        simpanan = buatSimpanan(this)
        pemain = Pemain(this) { simpanan.perlahan }
        val kandungan = Kandungan.baca(assets.open("doa.json").bufferedReader().use { it.readText() })
        if (savedInstanceState == null) bukaan = intent.getStringExtra(Peringatan.KUNCI)
        Peringatan.susun(this, simpanan.peringatan)
        setContent { Aplikasi(kandungan, simpanan, pemain, bukaan) { bukaan = null } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        bukaan = intent.getStringExtra(Peringatan.KUNCI)
    }

    override fun onStart() { super.onStart(); simpanan.segarkanHari() }

    override fun onStop() { pemain.henti(); super.onStop() }
}
