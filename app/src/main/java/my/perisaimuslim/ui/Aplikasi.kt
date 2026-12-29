package my.perisaimuslim.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import my.perisaimuslim.Kandungan
import my.perisaimuslim.ModPaparan
import my.perisaimuslim.Pemain
import my.perisaimuslim.Simpanan

/** Halaman disimpan sebagai teks supaya kekal apabila telefon menutup aplikasi: "baca/pagi/3", "hafaz/bab-1". */
@Composable
fun Aplikasi(k: Kandungan, s: Simpanan, p: Pemain, bukaan: String? = null, sudahBuka: () -> Unit = {}) = TemaPerisai(s.mod.gelap()) {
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
        Modifier.fillMaxSize().background(Warna.Latar).verticalScroll(rememberScrollState()).jalinanWarna(Warna)
            .safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Perisai Muslim", Modifier.padding(top = 20.dp, bottom = 24.dp), style = Tulisan.Tajuk.copy(fontSize = 34.sp, lineHeight = 42.sp))
        s.tempat?.let { t ->
            k.sesi(t.kunci, s.kegemaran)?.takeIf { t.indeks < it.item.size }?.let { sesi ->
                Butang("Sambung Bacaan: ${sesi.tajuk}, doa ${t.indeks + 1}", { pergi("baca/${t.kunci}/${t.indeks}") },
                    Modifier.fillMaxWidth(), Icons.Filled.PlayArrow, latar = Warna.Lembut, warnaTeks = Warna.Dakwat)
            }
        }
        ButangWaktu("Zikir Pagi", Warna.Fajar, Warna.AtasFajar, Langit.FAJAR) { pergi("baca/pagi/0") }
        ButangWaktu("Zikir Petang", Warna.Senja, Warna.AtasSenja, Langit.SENJA) { pergi("baca/petang/0") }
        ButangWaktu("Sebelum Tidur", Warna.Malam, Color.White, Langit.MALAM) { pergi("baca/tidur/0") }
        ButangWaktu("Semua Doa", Warna.Utama, Warna.AtasUtama, null) { pergi("semua") }
        Butang("Doa Kegemaran", { pergi("baca/kegemaran/0") }, Modifier.fillMaxWidth(), Icons.Filled.Favorite, penuh = false)
        Butang("Latih Hafazan", { pergi("hafazan") }, Modifier.fillMaxWidth(), Icons.Filled.Refresh, penuh = false)
        val gelap = Warna.gelap
        Butang(if (gelap) "Tukar ke mod cerah" else "Tukar ke mod gelap",
            { s.tetapkanMod(if (gelap) ModPaparan.CERAH else ModPaparan.GELAP) }, Modifier.fillMaxWidth(), penuh = false)
        Butang("Tetapan", { pergi("tetapan") }, Modifier.fillMaxWidth(), Icons.Filled.Settings, penuh = false)
    }
}

/** Jalinan warna pastel di belakang tajuk: krim, jingga, lembayung, nila dan delima; larut ke warna latar. */
private fun Modifier.jalinanWarna(w: Palet) = drawBehind {
    val t = 200.dp.toPx()
    val kuat = if (w.gelap) .38f else .75f
    fun tompok(warna: Color, x: Float, y: Float, r: Float) {
        val pusat = Offset(size.width * x, t * y)
        val jejari = size.width * r
        drawCircle(Brush.radialGradient(listOf(warna.copy(alpha = kuat), warna.copy(alpha = 0f)), pusat, jejari), jejari, pusat)
    }
    clipRect(bottom = t) {
        tompok(Color(0xFFF5E9D4), .05f, .1f, .55f)
        tompok(Color(0xFFFFB07C), .3f, -.1f, .45f)
        tompok(Color(0xFFB9B9F9), .55f, .35f, .5f)
        tompok(Color(0xFFF96BEE), .8f, -.05f, .4f)
        tompok(Color(0xFF665EFD), 1.02f, .3f, .4f)
        tompok(Color(0xFFEA2261), 1f, -.25f, .35f)
        drawRect(Brush.verticalGradient(listOf(w.Latar.copy(alpha = 0f), w.Latar), startY = t * .35f, endY = t))
    }
}

private enum class Langit { FAJAR, SENJA, MALAM }

/** Butang besar berwarna langit pada waktunya, supaya dikenali sebelum dibaca. */
@Composable
private fun ButangWaktu(teks: String, latar: Color, warnaTeks: Color, langit: Langit?, tekan: () -> Unit) {
    val bentuk = RoundedCornerShape(12.dp)
    val gelap = Warna.gelap
    Box(Modifier.fillMaxWidth().clip(bentuk).background(latar).then(if (gelap) Modifier.border(1.dp, Warna.Garis, bentuk) else Modifier).clickable(role = Role.Button, onClick = tekan)) {
        if (langit != null) Canvas(Modifier.matchParentSize()) {
            val r = 40.dp.toPx()
            val x = size.width - 62.dp.toPx()
            when (langit) {
                Langit.FAJAR -> drawCircle(if (gelap) Color(0xFFFFD9A0) else Color(0xFFFFB46B), r, Offset(x, size.height))
                Langit.SENJA -> drawCircle(Color(0xFFEA2261), r, Offset(x, size.height + 14.dp.toPx()))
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

@Composable
fun ModPaparan.gelap() = when (this) {
    ModPaparan.CERAH -> false
    ModPaparan.GELAP -> true
    ModPaparan.TELEFON -> isSystemInDarkTheme()
}
