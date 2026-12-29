package my.perisaimuslim.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import my.perisaimuslim.Item
import my.perisaimuslim.Keluaran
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
        else ButtonDefaults.buttonColors(Warna.Lembut, Warna.AtasLembut, Warna.Latar, Warna.Pudar.copy(alpha = .5f)),
        border = if (penuh) null else BorderStroke(1.dp, if (hidup) Warna.AtasLembut.copy(alpha = .45f) else Warna.Garis),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (ikon != null) {
            Icon(ikon, null, Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = Tulisan.Butang)
    }
}

/** Bar atas yang sentiasa kelihatan: Kembali, A−, A+. [maju] (0–1) dipaparkan sebagai garis kemajuan di bawahnya. */
@Composable
fun Halaman(kembali: () -> Unit, saiz: Simpanan?, maju: (() -> Float)? = null, bawah: @Composable () -> Unit = {}, isi: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Warna.Latar).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val sempit = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } < 300.dp * LocalDensity.current.fontScale.coerceAtLeast(1.1f)
            Butang("Kembali", kembali, ikon = if (sempit) null else Icons.AutoMirrored.Filled.ArrowBack, penuh = false)
            Spacer(Modifier.weight(1f))
            if (saiz != null) ButangSaiz(saiz)
        }
        val (garis, isian) = Warna.Garis to Warna.Utama
        Canvas(Modifier.fillMaxWidth().height(if (maju == null) 1.dp else 5.dp)) {
            drawRect(garis)
            if (maju != null) drawRect(isian, size = size.copy(width = size.width * maju().coerceIn(0f, 1f)))
        }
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
            Modifier.fillMaxWidth().background(Warna.Lembut, RoundedCornerShape(8.dp)).padding(12.dp), style = Tulisan.Isi)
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

/** Permukaan berbucu bulat yang mengumpulkan perkara berkaitan. */
@Composable
fun Kad(modifier: Modifier = Modifier, sempadan: Color = Warna.Garis, tebal: Dp = 1.dp, isi: @Composable ColumnScope.() -> Unit) {
    val bentuk = RoundedCornerShape(16.dp)
    Column(modifier.fillMaxWidth().clip(bentuk).background(Warna.Kad).border(tebal, sempadan, bentuk), content = isi)
}

/** Ikon atau nombor dalam petak lembut di kiri baris. */
@Composable
fun Petak(isi: @Composable () -> Unit) =
    Box(Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).background(Warna.Lembut, RoundedCornerShape(12.dp)).padding(8.dp), Alignment.Center) { isi() }

/** Isi baris: petak, tulisan, dan tanda di kanan. */
@Composable
fun IsiBaris(teks: String, modifier: Modifier, ikon: ImageVector? = null, nota: String? = null, kiri: (@Composable () -> Unit)? = null, kanan: @Composable () -> Unit) =
    Row(modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        if (ikon != null) Petak { Icon(ikon, null, Modifier.size(28.dp), Warna.AtasLembut) }
        kiri?.invoke()
        Column(Modifier.weight(1f)) {
            Text(teks, style = Tulisan.Butang)
            if (nota != null) Text(nota, style = Tulisan.Isi, color = Warna.Pudar)
        }
        kanan()
    }

/** Baris yang membuka halaman lain. */
@Composable
fun BarisPergi(teks: String, tekan: () -> Unit, ikon: ImageVector? = null, nota: String? = null, kiri: (@Composable () -> Unit)? = null) =
    IsiBaris(teks, Modifier.clickable(role = Role.Button, onClick = tekan), ikon, nota, kiri) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(32.dp), Warna.Pudar)
    }

/** Baris hidup/padam. */
@Composable
fun BarisSuis(teks: String, hidup: Boolean, ikon: ImageVector? = null, tukar: (Boolean) -> Unit) =
    IsiBaris(teks, Modifier.toggleable(hidup, role = Role.Switch, onValueChange = tukar), ikon, if (hidup) "Hidup" else "Padam") {
        Switch(hidup, null, colors = SwitchDefaults.colors(
            checkedThumbColor = Warna.AtasUtama, checkedTrackColor = Warna.Utama,
            uncheckedThumbColor = Warna.Pudar, uncheckedTrackColor = Warna.Latar, uncheckedBorderColor = Warna.Pudar))
    }

/** Satu pilihan daripada beberapa. */
@Composable
fun BarisPilihan(teks: String, dipilih: Boolean, pilih: () -> Unit) =
    IsiBaris(teks, Modifier.background(if (dipilih) Warna.Lembut else Warna.Kad).selectable(dipilih, role = Role.RadioButton, onClick = pilih)) {
        RadioButton(dipilih, null, colors = RadioButtonDefaults.colors(Warna.Utama, Warna.Pudar))
    }

@Composable
fun GarisBaris() = HorizontalDivider(color = Warna.Garis)

/** Muncul hanya apabila ada versi yang lebih baharu. Pelayar telefon yang memuat turun; aplikasi tidak memasang apa-apa sendiri. */
@Composable
fun KadVersiBaharu(k: Keluaran) {
    val pautan = LocalUriHandler.current
    var gagal by remember { mutableStateOf(false) }
    Kad(sempadan = Warna.Aktif, tebal = 3.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Ada versi baharu: ${k.versi}", style = Tulisan.Butang)
            Text("Tekan Muat turun. Apabila siap, buka fail itu dan tekan Kemas kini. Doa kegemaran dan kemajuan tidak hilang.", style = Tulisan.Isi)
            Butang("Muat turun", { gagal = runCatching { pautan.openUri(k.pautan) }.isFailure }, Modifier.fillMaxWidth())
            if (gagal) Text("Pautan tidak dapat dibuka. Telefon ini tiada pelayar internet.", style = Tulisan.Isi, color = Warna.Ralat)
        }
    }
}
