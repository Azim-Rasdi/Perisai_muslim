package my.perisaimuslim.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.List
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import my.perisaimuslim.Kandungan
import my.perisaimuslim.Kemaskini
import my.perisaimuslim.ModPaparan
import my.perisaimuslim.Pemain
import my.perisaimuslim.Simpanan

/** Halaman disimpan sebagai teks supaya kekal apabila telefon menutup aplikasi: "baca/pagi/3", "hafaz/bab-1". */
@Composable
fun Aplikasi(k: Kandungan, s: Simpanan, p: Pemain, km: Kemaskini, bukaan: String? = null, sudahBuka: () -> Unit = {}) = TemaPerisai(s.mod.gelap()) {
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
            bah[0] == "tetapan" -> Tetapan(s, km, kembali) { pergi("tentang") }
            bah[0] == "tentang" -> Tentang(s, kembali)
            else -> Utama(k, s, km, pergi)
        }
    }
}

@Composable
private fun Utama(k: Kandungan, s: Simpanan, km: Kemaskini, pergi: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Warna.Latar).verticalScroll(rememberScrollState()).jalinanWarna(Warna)
            .safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Perisai Muslim", Modifier.padding(top = 20.dp, bottom = 24.dp), style = Tulisan.Tajuk.copy(fontSize = 34.sp, lineHeight = 42.sp))
        km.baharu?.let { KadVersiBaharu(it) }
        s.tempat?.let { t ->
            k.sesi(t.kunci, s.kegemaran)?.takeIf { t.indeks < it.item.size }?.let { sesi ->
                Kad { BarisPergi("Sambung bacaan", { pergi("baca/${t.kunci}/${t.indeks}") }, Icons.Filled.PlayArrow, "${sesi.tajuk}, doa ${t.indeks + 1}") }
            }
        }
        KadWaktu("Zikir Pagi", Warna.Fajar, Warna.AtasFajar, Langit.FAJAR) { pergi("baca/pagi/0") }
        KadWaktu("Zikir Petang", Warna.Senja, Warna.AtasSenja, Langit.SENJA) { pergi("baca/petang/0") }
        KadWaktu("Sebelum Tidur", Warna.Malam, Color.White, Langit.MALAM) { pergi("baca/tidur/0") }
        Kad(Modifier.padding(top = 8.dp)) {
            BarisPergi("Semua Doa", { pergi("semua") }, Icons.AutoMirrored.Filled.List, "${k.bab.size} bab")
            GarisBaris()
            BarisPergi("Doa Kegemaran", { pergi("baca/kegemaran/0") }, Icons.Filled.Favorite)
            GarisBaris()
            BarisPergi("Latih Hafazan", { pergi("hafazan") }, Icons.Filled.Refresh)
        }
        Kad(Modifier.padding(top = 8.dp)) {
            BarisSuis("Mod gelap", Warna.gelap, BULAN) { s.tetapkanMod(if (it) ModPaparan.GELAP else ModPaparan.CERAH) }
            GarisBaris()
            BarisPergi("Tetapan", { pergi("tetapan") }, Icons.Filled.Settings)
        }
        Text("Versi ${km.versi}", Modifier.fillMaxWidth().padding(vertical = 8.dp), style = Tulisan.Isi, color = Warna.Pudar, textAlign = TextAlign.Center)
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

/** Kad besar berlukis langit pada waktunya, supaya dikenali sebelum dibaca. Lukisan hanya di kanan; tulisan kekal di atas warna rata. */
@Composable
private fun KadWaktu(teks: String, latar: Color, warnaTeks: Color, langit: Langit, tekan: () -> Unit) {
    val gelap = Warna.gelap
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(latar).clickable(role = Role.Button, onClick = tekan)) {
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width - 58.dp.toPx(), size.height)
            val r = 34.dp.toPx()
            val sinar = when (langit) {
                Langit.FAJAR -> Color(0xFFFFB07C)
                Langit.SENJA -> Color(0xFFEA2261)
                Langit.MALAM -> Color(0xFF665EFD)
            }
            val pusat = if (langit == Langit.MALAM) Offset(c.x, size.height / 2) else c
            val jejari = 118.dp.toPx()
            drawCircle(Brush.radialGradient(listOf(sinar.copy(alpha = if (gelap) .75f else .9f), sinar.copy(alpha = 0f)), pusat, jejari), jejari, pusat)
            when (langit) {
                Langit.FAJAR -> drawCircle(Color(0xFFFFF6E3), r, Offset(c.x, size.height - 8.dp.toPx()))
                Langit.SENJA -> drawCircle(Color(0xFFFFD9A0), r, Offset(c.x, size.height + 6.dp.toPx()))
                Langit.MALAM -> {
                    val bulan = Path().apply { addOval(Rect(pusat, r * .8f)) }
                    val potong = Path().apply { addOval(Rect(pusat + Offset(r * .38f, -r * .2f), r * .7f)) }
                    drawPath(Path.combine(PathOperation.Difference, bulan, potong), Color(0xFFF5E9D4))
                    for ((x, y, b) in listOf(Triple(-46, -24, 2f), Triple(-34, 22, 1.5f), Triple(36, -30, 1.5f), Triple(40, 16, 2f)))
                        drawCircle(Color(0xFFF5E9D4), b.dp.toPx(), pusat + Offset(x.dp.toPx(), y.dp.toPx()))
                }
            }
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 104.dp).padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(teks, Modifier.weight(1f), style = Tulisan.Tajuk, color = warnaTeks)
            Box(Modifier.width(92.dp))
        }
    }
}

@Composable
fun ModPaparan.gelap() = when (this) {
    ModPaparan.CERAH -> false
    ModPaparan.GELAP -> true
    ModPaparan.TELEFON -> isSystemInDarkTheme()
}

private val BULAN = ImageVector.Builder("Bulan", 24.dp, 24.dp, 24f, 24f).addPath(
    PathParser().parsePathString("M12,3a9,9 0,1 0,9 9c0,-0.46 -0.04,-0.92 -0.1,-1.36a5.39,5.39 0,0 1,-4.4 2.26a5.4,5.4 0,0 1,-3.14 -9.8c-0.44,-0.06 -0.9,-0.1 -1.36,-0.1z").toNodes(),
    fill = SolidColor(Color.Black)).build()
