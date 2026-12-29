package my.perisaimuslim.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import my.perisaimuslim.Item
import my.perisaimuslim.Pemain
import my.perisaimuslim.Simpanan

@Composable
fun Butang(
    teks: String, tekan: () -> Unit, modifier: Modifier = Modifier, ikon: ImageVector? = null,
    penuh: Boolean = true, hidup: Boolean = true, latar: Color = Warna.Utama, warnaTeks: Color = Warna.AtasUtama,
) {
    Button(
        onClick = tekan, enabled = hidup, modifier = modifier.heightIn(min = 60.dp), shape = RoundedCornerShape(4.dp),
        colors = if (penuh) ButtonDefaults.buttonColors(containerColor = latar, contentColor = warnaTeks)
        else ButtonDefaults.buttonColors(Warna.Latar, Warna.Utama, Warna.Latar, Warna.Pudar.copy(alpha = .5f)),
        border = if (penuh) null else BorderStroke(2.dp, if (hidup) Warna.Utama else Warna.Garis),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (ikon != null) {
            Icon(ikon, null, Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = Tulisan.Butang)
    }
}

/** Bar atas yang sentiasa kelihatan: Kembali, A−, A+. */
@Composable
fun Halaman(kembali: () -> Unit, saiz: Simpanan?, bawah: @Composable () -> Unit = {}, isi: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Warna.Latar).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val sempit = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } < 300.dp * LocalDensity.current.fontScale.coerceAtLeast(1.1f)
            Butang("Kembali", kembali, ikon = if (sempit) null else Icons.AutoMirrored.Filled.ArrowBack, penuh = false)
            Spacer(Modifier.weight(1f))
            if (saiz != null) ButangSaiz(saiz)
        }
        HorizontalDivider(thickness = 2.dp, color = Warna.Garis)
        Box(Modifier.weight(1f)) { isi() }
        bawah()
    }
}

@Composable
fun ButangSaiz(s: Simpanan) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Butang("A−", { s.ubahSaiz(-1) }, Modifier.widthIn(min = 64.dp).semantics { contentDescription = "Kecilkan tulisan" }, penuh = false, hidup = s.bolehKecil)
        Butang("A+", { s.ubahSaiz(1) }, Modifier.widthIn(min = 64.dp).semantics { contentDescription = "Besarkan tulisan" }, penuh = false, hidup = s.bolehBesar)
    }
}

/** Teks Arab; bahagian dalam {…} ialah arahan atau riwayat, dipaparkan lebih kecil dan pudar. */
@Composable
fun TeksArab(teks: String, skala: Float, modifier: Modifier = Modifier) {
    val pudar = Warna.Pudar
    val rias = remember(teks, pudar) {
        buildAnnotatedString {
            teks.split('{').forEachIndexed { i, b ->
                if (i == 0) append(b) else {
                    withStyle(SpanStyle(color = pudar, fontSize = 0.78.em)) { append(b.substringBefore('}')) }
                    append(b.substringAfter('}'))
                }
            }
        }
    }
    Text(rias, modifier.fillMaxWidth(), style = Tulisan.arab(skala))
}

@Composable
fun NotaRakaman(item: Item) {
    if (item.gunaLafazPetang && item.doa.adaAudio)
        Text("Rakaman doa ini menyebut lafaz pagi. Untuk petang, ikut tulisan di atas.",
            Modifier.fillMaxWidth().background(Warna.Lembut, RoundedCornerShape(6.dp)).padding(12.dp), style = Tulisan.Isi)
}

/** Dua butang sebelah-menyebelah; pada skrin sempit atau tulisan besar, bertindan supaya perkataan tidak terputus. */
@Composable
fun DuaButang(isi: @Composable (Modifier) -> Unit) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    if (maxWidth / LocalDensity.current.fontScale >= 300.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { isi(Modifier.weight(1f)) }
    else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { isi(Modifier.fillMaxWidth()) }
}

/** Muncul di bawah semasa rakaman dimainkan. */
@Composable
fun BarAudio(p: Pemain, s: Simpanan) {
    if (p.ralat) Text("Rakaman tidak dapat dimainkan. Cuba tekan Dengar sekali lagi.",
        Modifier.fillMaxWidth().background(Warna.Lembut).padding(16.dp), style = Tulisan.Isi, color = Warna.Dakwat)
    if (p.idSemasa == null) return
    Box(Modifier.fillMaxWidth().background(Warna.Lembut).padding(12.dp)) {
        DuaButang { m ->
            Butang("Berhenti", p::henti, m, ikon = Icons.Filled.Close)
            ButangKelajuan(p, s, m)
        }
    }
}

@Composable
fun ButangKelajuan(p: Pemain, s: Simpanan, modifier: Modifier = Modifier) =
    Butang(if (s.perlahan) "Biasa" else "Perlahan", { s.tetapkanPerlahan(!s.perlahan); p.kemasKiniKelajuan() }, modifier, penuh = false)

@Composable
fun ButangDengar(p: Pemain, id: Int, modifier: Modifier = Modifier) {
    val main = p.idSemasa == id
    Butang(if (main) "Berhenti" else "Dengar", { if (main) p.henti() else p.main(listOf(id)) }, modifier,
        ikon = if (main) Icons.Filled.Close else Icons.Filled.PlayArrow)
}
