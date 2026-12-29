package my.perisaimuslim.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import my.perisaimuslim.Kandungan
import my.perisaimuslim.Simpanan

/** Senarai 132 bab dengan carian. Jika [hafazan] diberi, papar kemajuan hafazan dan tiga waktu di atas. */
@Composable
fun Senarai(k: Kandungan, hafazan: Simpanan?, buka: (String) -> Unit, kembali: () -> Unit) {
    var soalan by rememberSaveable { mutableStateOf("") }
    val hasil = remember(soalan) { k.cari(soalan) }
    val fokus = LocalFocusManager.current
    Halaman(kembali, null) {
        LazyColumn(Modifier.fillMaxSize().testTag("senarai"), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (hafazan == null) "Semua Doa" else "Latih Hafazan", Modifier.semantics { heading() }, style = Tulisan.Tajuk, color = Warna.Pain)
                    if (hafazan != null) Text("Pilih bacaan yang hendak dihafal.", style = Tulisan.Isi)
                    OutlinedTextField(soalan, { soalan = it }, Modifier.fillMaxWidth(), textStyle = Tulisan.Isi, singleLine = true,
                        label = { Text("Cari doa, contoh: makan", style = Tulisan.Isi) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { fokus.clearFocus() }))
                    if (soalan.isNotEmpty()) Butang("Padam carian", { soalan = "" }, ikon = Icons.Filled.Close, penuh = false)
                    if (hasil.isEmpty()) Text("Tiada doa dijumpai untuk \"$soalan\". Cuba satu perkataan sahaja, contohnya: hujan, tidur, sakit.", style = Tulisan.Isi)
                }
            }
            if (hafazan != null && soalan.isEmpty()) items(Kandungan.TAJUK_WAKTU.keys.toList()) { kunci ->
                val sesi = k.sesi(kunci)!!
                Baris(null, sesi.tajuk, kemajuan(hafazan, sesi.item.map { it.doa.id })) { buka(kunci) }
            }
            items(hasil, key = { it.id }) { b ->
                Baris(b.id, b.tajuk, if (hafazan != null) kemajuan(hafazan, b.doa) else if (b.doa.size > 1) "${b.doa.size} doa" else null) { buka("bab-${b.id}") }
            }
        }
    }
}

private fun kemajuan(s: Simpanan, id: List<Int>) = "Hafal ${id.count { it in s.hafal }} daripada ${id.size}"

@Composable
private fun Baris(nombor: Int?, tajuk: String, nota: String?, tekan: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = tekan).heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        if (nombor != null) Text("$nombor", style = Tulisan.Butang, color = Warna.Pudar)
        Column(Modifier.weight(1f)) {
            Text(tajuk, style = Tulisan.Butang, color = Warna.Dakwat)
            if (nota != null) Text(nota, style = Tulisan.Isi, color = Warna.Pudar)
        }
    }
    HorizontalDivider(color = Warna.Pain.copy(alpha = .35f))
}
