package my.perisaimuslim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import my.perisaimuslim.Pemain
import my.perisaimuslim.Sesi
import my.perisaimuslim.Simpanan

/** Satu doa pada satu masa: dengar, sembunyi, ingat, kemudian tandakan. Tiada markah dan tiada masa. */
@Composable
fun Hafazan(sesi: Sesi, s: Simpanan, p: Pemain, kembali: () -> Unit) {
    val semua = sesi.item.map { it.doa.id }
    var giliran by rememberSaveable { mutableStateOf(semua.filter { it !in s.hafal }) }
    var sembunyi by rememberSaveable { mutableStateOf(false) }
    var langkah by rememberSaveable { mutableIntStateOf(0) }
    val tatal = rememberScrollState()
    LaunchedEffect(langkah, sembunyi) { if (langkah > 0 || sembunyi) tatal.scrollTo(0) }
    KekalkanSkrin()

    fun seterusnya(sudah: Boolean) {
        p.henti()
        val id = giliran.first()
        s.tandaHafal(id, sudah)
        giliran = giliran.drop(1) + if (sudah) emptyList() else listOf(id)
        sembunyi = false
        langkah++
    }

    Halaman(kembali, s, bawah = { BarAudio(p, s) }) {
        Column(Modifier.fillMaxSize().verticalScroll(tatal).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(sesi.tajuk, Modifier.semantics { heading() }, style = Tulisan.Tajuk, color = Warna.Pain)
            Text("Sudah hafal ${semua.count { it in s.hafal }} daripada ${semua.size}", style = Tulisan.Butang)
            val item = sesi.item.find { it.doa.id == giliran.firstOrNull() }
            if (item == null) {
                Text("Alhamdulillah, semua doa di sini sudah dihafal.", style = Tulisan.Tajuk, color = Warna.Pain)
                Butang("Ulang kaji semua", { giliran = semua; sembunyi = false; langkah++ }, Modifier.fillMaxWidth(), Icons.Filled.Refresh)
                Butang("Kembali", kembali, Modifier.fillMaxWidth(), penuh = false)
                return@Column
            }
            if (sembunyi) {
                Text("Baca dari ingatan. Maksudnya di bawah boleh membantu.",
                    Modifier.fillMaxWidth().background(Warna.PainLembut, RoundedCornerShape(10.dp)).padding(horizontal = 16.dp, vertical = 48.dp),
                    style = Tulisan.Butang, textAlign = TextAlign.Center)
                Butang("Tunjukkan teks", { sembunyi = false }, Modifier.fillMaxWidth(), penuh = false)
            } else {
                TeksArab(item.lafaz.arab, s.skala)
                NotaRakaman(item)
                if (item.doa.adaAudio) Butang("Dengar 3 kali", { p.main(List(3) { item.doa.id }) }, Modifier.fillMaxWidth(), Icons.Filled.PlayArrow)
                Butang("Sembunyikan teks", { p.henti(); sembunyi = true }, Modifier.fillMaxWidth(), penuh = false)
            }
            Text(item.lafaz.maksud, style = Tulisan.maksud(s.skala))
            Butang("Sudah hafal", { seterusnya(true) }, Modifier.fillMaxWidth(), Icons.Filled.Check)
            Butang("Ulang lagi nanti", { seterusnya(false) }, Modifier.fillMaxWidth(), Icons.Filled.Refresh, penuh = false)
        }
    }
}
