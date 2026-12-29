package my.perisaimuslim.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import my.perisaimuslim.Kandungan
import my.perisaimuslim.Pemain
import my.perisaimuslim.Simpanan

/** Halaman disimpan sebagai teks supaya kekal apabila telefon menutup aplikasi: "baca/pagi/3", "hafaz/bab-1". */
@Composable
fun Aplikasi(k: Kandungan, s: Simpanan, p: Pemain, bukaan: String? = null, sudahBuka: () -> Unit = {}) = TemaPerisai {
    var timbunan by rememberSaveable { mutableStateOf(listOf("utama")) }
    val pemegang = rememberSaveableStateHolder()
    val pergi = { h: String -> p.henti(); timbunan = timbunan + h }
    val kembali = {
        p.henti()
        pemegang.removeState(timbunan.size.toString() + timbunan.last())
        timbunan = timbunan.dropLast(1).ifEmpty { listOf("utama") }
    }
    LaunchedEffect(bukaan) {
        if (bukaan != null) { p.henti(); timbunan = listOf("utama", "baca/$bukaan/0"); sudahBuka() }
    }
    BackHandler(timbunan.size > 1) { kembali() }

    val kini = timbunan.last()
    pemegang.SaveableStateProvider(timbunan.size.toString() + kini) {
        val bah = kini.split('/')
        val sesi = if (bah.size > 1) k.sesi(bah[1], rememberSaveable { ArrayList(s.kegemaran) }) else null
        when {
            bah[0] == "baca" && sesi != null -> Bacaan(sesi, s, p, bah[2].toInt(), kembali)
            bah[0] == "hafaz" && sesi != null -> Hafazan(sesi, s, p, kembali)
            bah[0] == "semua" -> Senarai(k, null, { pergi("baca/$it/0") }, kembali)
            bah[0] == "hafazan" -> Senarai(k, s, { pergi("hafaz/$it") }, kembali)
            bah[0] == "tetapan" -> Tetapan(s, kembali) { pergi("tentang") }
            bah[0] == "tentang" -> Tentang(s, kembali)
            else -> Utama(k, s, pergi)
        }
    }
}

@Composable
private fun Utama(k: Kandungan, s: Simpanan, pergi: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.White).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Perisai Muslim", Modifier.padding(vertical = 4.dp), style = Tulisan.Tajuk, color = Warna.Pain)
        s.tempat?.let { t ->
            k.sesi(t.kunci, s.kegemaran)?.takeIf { t.indeks < it.item.size }?.let { sesi ->
                Butang("Sambung Bacaan: ${sesi.tajuk}, doa ${t.indeks + 1}", { pergi("baca/${t.kunci}/${t.indeks}") },
                    Modifier.fillMaxWidth(), Icons.Filled.PlayArrow, latar = Warna.PainLembut, warnaTeks = Warna.Pain)
            }
        }
        ButangWaktu("Zikir Pagi", Warna.Fajar, Warna.FajarTeks, Langit.FAJAR) { pergi("baca/pagi/0") }
        ButangWaktu("Zikir Petang", Warna.Senja, Color.White, Langit.SENJA) { pergi("baca/petang/0") }
        ButangWaktu("Sebelum Tidur", Warna.Malam, Color.White, Langit.MALAM) { pergi("baca/tidur/0") }
        ButangWaktu("Semua Doa", Warna.Pain, Color.White, null) { pergi("semua") }
        Butang("Doa Kegemaran", { pergi("baca/kegemaran/0") }, Modifier.fillMaxWidth(), Icons.Filled.Favorite, penuh = false)
        Butang("Latih Hafazan", { pergi("hafazan") }, Modifier.fillMaxWidth(), Icons.Filled.Refresh, penuh = false)
        Butang("Tetapan", { pergi("tetapan") }, Modifier.fillMaxWidth(), Icons.Filled.Settings, penuh = false)
    }
}

private enum class Langit { FAJAR, SENJA, MALAM }

/** Butang besar berwarna langit pada waktunya, supaya dikenali sebelum dibaca. */
@Composable
private fun ButangWaktu(teks: String, latar: Color, warnaTeks: Color, langit: Langit?, tekan: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(latar).clickable(role = Role.Button, onClick = tekan)) {
        if (langit != null) Canvas(Modifier.matchParentSize()) {
            val r = 40.dp.toPx()
            val x = size.width - 62.dp.toPx()
            when (langit) {
                Langit.FAJAR -> drawCircle(Color.White, r, Offset(x, size.height))
                Langit.SENJA -> drawCircle(Color(0xFFF08A3C), r, Offset(x, size.height + 14.dp.toPx()))
                Langit.MALAM -> {
                    val c = Offset(x, size.height / 2)
                    drawCircle(Color(0xFFF3E3B0), r * .62f, c)
                    drawCircle(latar, r * .52f, c + Offset(r * .26f, -r * .1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 92.dp).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(teks, Modifier.weight(1f), style = Tulisan.Tajuk, color = warnaTeks)
            if (langit != null) Box(Modifier.width(92.dp))
        }
    }
}
