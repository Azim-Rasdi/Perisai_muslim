package my.perisaimuslim.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.launch
import my.perisaimuslim.Kemaskini
import my.perisaimuslim.ModPaparan
import my.perisaimuslim.Peringatan
import my.perisaimuslim.Semakan
import my.perisaimuslim.Simpanan
import my.perisaimuslim.Tetap
import my.perisaimuslim.Waktu
import my.perisaimuslim.masaMelayu

@Composable
fun Tetapan(s: Simpanan, km: Kemaskini, kembali: () -> Unit, tentang: () -> Unit) {
    val k = LocalContext.current
    val skop = rememberCoroutineScope()
    var boleh by remember { mutableStateOf(Peringatan.bolehMaklum(k)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { boleh = Peringatan.bolehMaklum(k) }
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh = Peringatan.bolehMaklum(k) }

    fun ubah(w: Waktu, t: Tetap) {
        s.tetapkanPeringatan(w, t)
        Peringatan.susun(k, s.peringatan)
        if (t.hidup && !boleh && Build.VERSION.SDK_INT >= 33) minta.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Halaman(kembali, s) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Tajuk("Saiz tulisan")
            Text("Tekan A− atau A+ di atas. Beginilah rupa tulisan semasa membaca:", style = Tulisan.Isi)
            Kad { Column(Modifier.padding(14.dp)) {
                TeksArab("بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ", s.skala)
                Text("Dengan nama Allah", style = Tulisan.maksud(s.skala))
            } }

            Tajuk("Mod paparan")
            Kad { ModPaparan.entries.forEachIndexed { i, m ->
                if (i > 0) GarisBaris()
                BarisPilihan(m.tajuk, s.mod == m) { s.tetapkanMod(m) }
            } }

            Tajuk("Kelajuan rakaman")
            Kad {
                BarisPilihan("Biasa", !s.perlahan) { s.tetapkanPerlahan(false) }
                GarisBaris()
                BarisPilihan("Perlahan", s.perlahan) { s.tetapkanPerlahan(true) }
            }

            Tajuk("Peringatan harian")
            if (!boleh && s.peringatan.values.any { it.hidup }) {
                Text("Telefon ini belum membenarkan peringatan. Tekan butang di bawah, kemudian hidupkan pemberitahuan untuk Perisai Muslim.", style = Tulisan.Isi, color = Warna.Ralat)
                Butang("Buka tetapan telefon", {
                    k.startActivity(if (Build.VERSION.SDK_INT >= 26)
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, k.packageName)
                    else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${k.packageName}")))
                }, Modifier.fillMaxWidth())
            }
            Kad { for (w in Waktu.entries) {
                if (w != Waktu.entries.first()) GarisBaris()
                val t = s.peringatan.getValue(w)
                BarisSuis(w.tajuk, t.hidup) { ubah(w, t.copy(hidup = it)) }
                if (t.hidup) Row(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val geser = { d: Int -> ubah(w, t.copy(minit = (t.minit + d + 1440) % 1440)) }
                    Butang("−", { geser(-15) }, Modifier.semantics { contentDescription = "Awalkan 15 minit" }, penuh = false)
                    Text(masaMelayu(t.minit), Modifier.weight(1f), style = Tulisan.Butang, textAlign = TextAlign.Center)
                    Butang("+", { geser(15) }, Modifier.semantics { contentDescription = "Lewatkan 15 minit" }, penuh = false)
                }
            } }

            Tajuk("Versi")
            km.baharu?.let { KadVersiBaharu(it) }
            Kad {
                IsiBaris("Versi ${km.versi}", Modifier, nota = when {
                    km.semakan == Semakan.SEDANG -> "Sedang menyemak…"
                    km.semakan == Semakan.GAGAL -> "Tidak dapat menyemak sekarang. Pastikan internet dihidupkan, kemudian cuba lagi."
                    km.semakan == Semakan.TERKINI && km.baharu == null -> "Ini versi terkini."
                    else -> null
                }) {}
                GarisBaris()
                BarisPergi("Semak versi baharu", { skop.launch { km.semak() } })
                GarisBaris()
                BarisPergi("Tentang aplikasi ini", tentang)
            }
        }
    }
}

@Composable
private fun Tajuk(teks: String) = Text(teks, Modifier.semantics { heading() }, style = Tulisan.Tajuk, color = Warna.Utama)

@Composable
fun Tentang(s: Simpanan, kembali: () -> Unit) = Halaman(kembali, s) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Tajuk("Tentang aplikasi ini")
        for (p in listOf(
            "Kandungan daripada buku Hisnul Muslim (Perisai Muslim) karangan Sa'id bin Ali bin Wahf Al-Qahtani.",
            "Terjemahan Melayu oleh Abdul Basit bin Abdul Rahman, disemak oleh Salehuddin dan Khairil Husaini. Diterbitkan sebagai wakaf lillahi ta'ala.",
            "Bacaan oleh Hamad Ad-Duraihim.",
            "Beberapa kesalahan taip dalam teks digital terjemahan telah dibetulkan. Bilangan bagi zikir \"La ilaha illallah wahdahu la syarika lah\" pada waktu pagi dan petang ditulis sepuluh kali, mengikut teks Arab.",
            "Dalam Zikir Petang, enam doa menggunakan lafaz petang seperti nota buku asal. Maksudnya disesuaikan daripada terjemahan lafaz pagi.",
            "Teks Al-Quran telah disemak dengan teks Tanzil. Tulisan Arab: Scheherazade New. Tulisan Melayu: Andika.",
            "Membaca dan mendengar tidak memerlukan internet. Sekali sehari, jika ada internet, aplikasi ini menyemak versi baharu di GitHub. Kegemaran dan kemajuan disimpan dalam telefon ini dan tidak dihantar.",
        )) Text(p, style = Tulisan.maksud(s.skala))
    }
}
