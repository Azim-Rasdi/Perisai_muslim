package my.perisaimuslim.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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

/** Warna langit mengikut waktu; setiap pasangan teks/latar sekurang-kurangnya 7:1. */
object Warna {
    val Pain = Color(0xFF0A4D43)
    val PainLembut = Color(0xFFE3EFEC)
    val Fajar = Color(0xFFF7C85C)
    val FajarTeks = Color(0xFF2E1C00)
    val Senja = Color(0xFF8F2D1A)
    val Malam = Color(0xFF17214D)
    val Dakwat = Color.Black
    val Pudar = Color(0xFF4A4A4A)
}

private val Andika = FontFamily(Font(R.font.andika), Font(R.font.andika_bold, FontWeight.Bold))
private val Scheherazade = FontFamily(Font(R.font.scheherazade))

object Tulisan {
    val Tajuk = TextStyle(fontFamily = Andika, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 35.sp)
    val Butang = TextStyle(fontFamily = Andika, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val Isi = TextStyle(fontFamily = Andika, fontSize = 20.sp, lineHeight = 29.sp, color = Warna.Dakwat)

    fun arab(skala: Float) = TextStyle(
        fontFamily = Scheherazade, fontSize = (30 * skala).sp, lineHeight = (57 * skala).sp, color = Warna.Dakwat,
        textAlign = TextAlign.Right, textDirection = TextDirection.Rtl,
        platformStyle = PlatformTextStyle(includeFontPadding = true),
    )
    fun maksud(skala: Float) = Isi.copy(fontSize = (18 * skala).sp, lineHeight = (27 * skala).sp)
    fun rujukan(skala: Float) = Isi.copy(fontSize = (15 * skala).sp, lineHeight = (22 * skala).sp, color = Warna.Pudar)
}

@Composable
fun TemaPerisai(isi: @Composable () -> Unit) {
    val d = LocalDensity.current
    // Tulisan telefon yang sudah besar dihormati, tetapi dihadkan supaya butang tidak terkeluar dari skrin.
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale.coerceIn(1f, 1.4f))) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Warna.Pain, onPrimary = Color.White, background = Color.White, onBackground = Warna.Dakwat,
                surface = Color.White, onSurface = Warna.Dakwat, onSurfaceVariant = Warna.Pudar, outline = Warna.Pain,
            ),
            content = isi,
        )
    }
}
