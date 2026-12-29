package my.perisaimuslim.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import my.perisaimuslim.R

/** Warna mengikut tugas. Setiap pasangan teks/latar sekurang-kurangnya 7:1 (lihat LogikTest). */
data class Palet(
    val gelap: Boolean,
    val Latar: Color, val Kad: Color, val Dakwat: Color, val Pudar: Color, val Ralat: Color,
    val Utama: Color, val AtasUtama: Color,
    val Lembut: Color, val AtasLembut: Color, val Garis: Color,
    val Fajar: Color, val AtasFajar: Color, val Senja: Color, val AtasSenja: Color, val Malam: Color,
) {
    /** Doa yang sedang dimainkan dan butang pembilang. */
    val Aktif get() = Color(0xFFFFBE98)
    val AtasAktif get() = Dalam

    companion object {
        private val Dalam = Color(0xFF0D253D)
        private val Nila = Color(0xFF1C1E54)
        private val NilaPucat = Color(0xFFB9B9F9)
        private val Krim = Color(0xFFF5E9D4)

        val Cerah = Palet(
            gelap = false, Latar = Color(0xFFF6F9FC), Kad = Color.White, Dakwat = Dalam, Pudar = Color(0xFF273951), Ralat = Color(0xFFA8123F),
            Utama = Color(0xFF4434D4), AtasUtama = Color.White,
            Lembut = Color(0xFFE8E8FD), AtasLembut = Color(0xFF2E2B8C), Garis = Color(0xFFC3D3E4),
            Fajar = Krim, AtasFajar = Dalam, Senja = Color(0xFFFFBE98), AtasSenja = Dalam, Malam = Nila,
        )
        val Gelap = Palet(
            gelap = true, Latar = Dalam, Kad = Color(0xFF14304B), Dakwat = Color(0xFFF6F9FC), Pudar = Color(0xFFC9D5E3), Ralat = Color(0xFFFFB3C7),
            Utama = NilaPucat, AtasUtama = Dalam,
            Lembut = Color(0xFF2A2D6B), AtasLembut = Color(0xFFDCDCFF), Garis = Color(0xFF4A6079),
            Fajar = Color(0xFF5C4520), AtasFajar = Krim, Senja = Color(0xFF7A3420), AtasSenja = Color.White, Malam = Nila,
        )
    }
}

private val PaletSemasa = staticCompositionLocalOf { Palet.Cerah }
val Warna: Palet @Composable @ReadOnlyComposable get() = PaletSemasa.current

private val Andika = FontFamily(Font(R.font.andika), Font(R.font.andika_bold, FontWeight.Bold))
private val Scheherazade = FontFamily(Font(R.font.scheherazade))

object Tulisan {
    val Tajuk = TextStyle(fontFamily = Andika, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 35.sp)
    val Butang = TextStyle(fontFamily = Andika, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val Isi = TextStyle(fontFamily = Andika, fontSize = 20.sp, lineHeight = 29.sp)

    fun arab(skala: Float) = TextStyle(
        fontFamily = Scheherazade, fontSize = (30 * skala).sp, lineHeight = (57 * skala).sp,
        textAlign = TextAlign.Right, textDirection = TextDirection.Rtl,
        platformStyle = PlatformTextStyle(includeFontPadding = true),
    )
    fun maksud(skala: Float) = Isi.copy(fontSize = (18 * skala).sp, lineHeight = (27 * skala).sp)
    fun rujukan(skala: Float) = Isi.copy(fontSize = (15 * skala).sp, lineHeight = (22 * skala).sp)
}

@Composable
fun TemaPerisai(gelap: Boolean = false, isi: @Composable () -> Unit) {
    val d = LocalDensity.current
    val w = if (gelap) Palet.Gelap else Palet.Cerah
    CompositionLocalProvider(
        // Tulisan telefon yang sudah besar dihormati, tetapi dihadkan supaya butang tidak terkeluar dari skrin.
        LocalDensity provides Density(d.density, d.fontScale.coerceIn(1f, 1.4f)),
        PaletSemasa provides w,
        LocalContentColor provides w.Dakwat,
    ) {
        val asas = if (gelap) darkColorScheme() else lightColorScheme()
        MaterialTheme(
            colorScheme = asas.copy(
                primary = w.Utama, onPrimary = w.AtasUtama, background = w.Latar, onBackground = w.Dakwat,
                surface = w.Latar, onSurface = w.Dakwat, onSurfaceVariant = w.Pudar, outline = w.Utama,
            ),
            content = isi,
        )
    }
}
