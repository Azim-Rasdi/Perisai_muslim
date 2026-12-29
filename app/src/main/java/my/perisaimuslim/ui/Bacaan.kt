package my.perisaimuslim.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import my.perisaimuslim.Item
import my.perisaimuslim.Pemain
import my.perisaimuslim.Sesi
import my.perisaimuslim.Simpanan
import my.perisaimuslim.Tempat
import my.perisaimuslim.peringkatSemasa

/** Satu bab, ditatal terus dari doa pertama hingga terakhir. */
@Composable
fun Bacaan(sesi: Sesi, s: Simpanan, p: Pemain, mula: Int, kembali: () -> Unit) {
    // Kedudukan dalam senarai: 0 tajuk, 1..n doa, n+1 penutup.
    val senarai = rememberLazyListState(if (mula > 0) mula + 1 else 0)
    val skop = rememberCoroutineScope()
    val n = sesi.item.size
    KekalkanSkrin()

    // Tamat apabila seluruh bahagian penutup kelihatan, walaupun ruang kosong di bawahnya belum ditatal.
    val ruang = with(LocalDensity.current) { 16.dp.roundToPx() }
    val tamat by remember(senarai) {
        derivedStateOf {
            val l = senarai.layoutInfo
            val akhir = l.visibleItemsInfo.lastOrNull()
            akhir != null && akhir.index == l.totalItemsCount - 1 && akhir.offset + akhir.size - ruang <= l.viewportEndOffset
        }
    }

    LaunchedEffect(sesi.kunci) {
        snapshotFlow { senarai.firstVisibleItemIndex - 1 to tamat }.collect { (i, tamat) ->
            when {
                senarai.layoutInfo.totalItemsCount == 0 -> Unit
                tamat -> s.lupaTempat(sesi.kunci)
                i in 1 until n -> s.ingatTempat(Tempat(sesi.kunci, i))
            }
        }
    }
    LaunchedEffect(p.idSemasa) {
        val i = sesi.item.indexOfFirst { it.doa.id == p.idSemasa }
        if (p.berturutan && i >= 0) senarai.animateScrollToItem(i + 1)
    }

    val maju = { if (tamat) 1f else if (n == 0) 0f else (senarai.firstVisibleItemIndex - 1).coerceAtLeast(0) / n.toFloat() }
    Halaman(kembali, s, maju, bawah = { BarAudio(p, s) }) {
        LazyColumn(Modifier.fillMaxSize().testTag("bacaan"), senarai, PaddingValues(bottom = 24.dp)) {
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(sesi.tajuk, Modifier.semantics { heading() }, style = Tulisan.Tajuk, color = Warna.Utama)
                    when {
                        n == 0 -> Text("Belum ada doa yang disimpan. Semasa membaca, tekan butang Simpan di bawah mana-mana doa, dan doa itu akan ada di sini.", style = Tulisan.Isi)
                        n > 1 -> Butang("Dengar Semua", { p.main(sesi.item.filter { it.doa.adaAudio }.map { it.doa.id }, berturutan = true) },
                            Modifier.fillMaxWidth(), Icons.Filled.PlayArrow)
                    }
                    if (sesi.kunci.startsWith("bab-") && sesi.item.any { it.doa.lafazPetang != null })
                        Text("Bacaan di sini menggunakan lafaz pagi. Untuk lafaz petang, buka Zikir Petang di halaman utama.", style = Tulisan.Isi)
                }
            }
            itemsIndexed(sesi.item, key = { _, it -> it.doa.id }) { i, it -> KadDoa(sesi, i, it, s, p) }
            if (n > 0) item {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Alhamdulillah, selesai", Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        style = Tulisan.Tajuk, color = Warna.Utama, textAlign = TextAlign.Center)
                    Butang("Kembali", kembali, Modifier.fillMaxWidth())
                    Butang("Baca semula dari mula", {
                        s.kosongkanKiraan(sesi.kunci, sesi.item.map { it.doa.id })
                        skop.launch { senarai.scrollToItem(0) }
                    }, Modifier.fillMaxWidth(), penuh = false)
                }
            }
        }
    }
}

@Composable
private fun KadDoa(sesi: Sesi, i: Int, item: Item, s: Simpanan, p: Pemain) {
    val doa = item.doa
    val main = p.idSemasa == doa.id
    Kad(Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp), if (main) Warna.Aktif else Warna.Garis, if (main) 3.dp else 1.dp) {
        Row(Modifier.fillMaxWidth().background(if (main) Warna.Aktif else Warna.Lembut).padding(horizontal = 14.dp, vertical = 10.dp)) {
            val warna = if (main) Warna.AtasAktif else Warna.AtasLembut
            Text("Doa ${i + 1} daripada ${sesi.item.size}", Modifier.weight(1f).semantics { heading() }, style = Tulisan.Butang, color = warna)
            if (doa.kali > 1) Text("${doa.kali} kali", style = Tulisan.Butang, color = warna)
        }
        Column(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TeksArab(item.lafaz.arab, s.skala)
            Text(item.lafaz.maksud, style = Tulisan.maksud(s.skala))
            Text("Sumber: ${doa.rujukan}", style = Tulisan.rujukan(s.skala), color = Warna.Pudar)
            NotaRakaman(item)
            if (doa.kali > 1) Pembilang(sesi.kunci, item, s)
            DuaButang { m ->
                if (doa.adaAudio) ButangDengar(p, doa.id, m)
                val simpan = doa.id in s.kegemaran
                Butang(if (simpan) "Disimpan" else "Simpan", { s.tukarKegemaran(doa.id) }, m,
                    if (simpan) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, penuh = false)
            }
        }
    }
}

@Composable
private fun Pembilang(kunci: String, item: Item, s: Simpanan) {
    val konteks = LocalContext.current
    val sasaran = item.doa.kali
    val kini = s.kiraan(kunci, item.doa.id)
    val selesai = kini >= sasaran
    val (nama, k, daripada) = peringkatSemasa(item.doa.peringkat, kini) ?: Triple(null, kini, sasaran)
    Button(
        onClick = {
            val sebelum = nama
            val cukup = s.kira(kunci, item.doa.id, sasaran)
            val sesudah = peringkatSemasa(item.doa.peringkat, s.kiraan(kunci, item.doa.id))?.first
            if (cukup || sesudah != sebelum) getar(konteks)
        },
        enabled = !selesai, modifier = Modifier.fillMaxWidth().heightIn(min = 108.dp).testTag("kira-${item.doa.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Warna.Aktif, contentColor = Warna.AtasAktif,
            disabledContainerColor = Warna.Lembut, disabledContentColor = Warna.Dakwat),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (selesai) Text("Cukup $sasaran kali", style = Tulisan.Tajuk) else {
                if (nama != null) Text(nama, style = Tulisan.Butang)
                Text("$k / $daripada", style = Tulisan.Tajuk)
                Text("Tekan setiap kali selesai baca", style = Tulisan.Butang, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun getar(k: Context) {
    @Suppress("DEPRECATION") val v = k.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
    else @Suppress("DEPRECATION") v.vibrate(400)
}

/** Skrin tidak terpadam semasa membaca. */
@Composable
fun KekalkanSkrin() {
    val v = LocalView.current
    DisposableEffect(v) { v.keepScreenOn = true; onDispose { v.keepScreenOn = false } }
}
