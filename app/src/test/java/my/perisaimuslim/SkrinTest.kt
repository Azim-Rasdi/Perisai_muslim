package my.perisaimuslim

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import java.io.File
import my.perisaimuslim.ui.Aplikasi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h740dp-xhdpi")
class SkrinTest {
    @get:Rule val r = createComposeRule()
    private val konteks = ApplicationProvider.getApplicationContext<Context>()
    private val s = buatSimpanan(konteks)

    private var jawapan: () -> String = { throw java.io.IOException() }
    private val km = Kemaskini(prefs(konteks), "1.2", konteks = kotlin.coroutines.EmptyCoroutineContext) { jawapan() }

    private fun mula(tulisanTelefon: Float = 1f) = r.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, tulisanTelefon)) {
            Aplikasi(kandunganUjian(), s, Pemain(konteks) { s.perlahan }, km)
        }
    }
    private fun tekan(teks: String) = r.onNodeWithText(teks).performScrollTo().performClick()
    private fun tatal(teks: String) = r.onNodeWithTag("bacaan").performScrollToNode(hasText(teks))
    private fun gambar(nama: String) {
        r.waitForIdle()
        val f = File("build/gambar/$nama.png").apply { parentFile!!.mkdirs() }
        val v = (r.onRoot().fetchSemanticsNode().root as ViewRootForTest).view
        r.runOnIdle {
            val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(b))
            f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun `zikir pagi ditatal dari doa pertama hingga selesai`() {
        mula(); gambar("utama")
        tekan("Zikir Pagi"); gambar("pagi")
        for (i in 1..23) { tatal("Doa $i daripada 23"); if (i == 3) gambar("pagi-3") }
        assertEquals("pagi", s.tempat!!.kunci)
        tatal("Baca semula dari mula")
        r.onNodeWithText("Alhamdulillah, selesai").assertIsDisplayed(); gambar("selesai")
        assertNull(s.tempat)
    }

    @Test fun `butang saiz sentiasa ada dan berhenti pada had`() {
        mula(); tekan("Zikir Pagi")
        tatal("Doa 9 daripada 23")
        val besar = r.onNodeWithContentDescription("Besarkan tulisan")
        besar.assertIsDisplayed().assertHeightIsAtLeast(56.dp)
        val asal = s.skala
        repeat(Simpanan.SKALA.size) { besar.performClick() }
        besar.assertIsNotEnabled(); assertTrue(s.skala > asal); gambar("paling-besar")
        repeat(Simpanan.SKALA.size) { r.onNodeWithContentDescription("Kecilkan tulisan").performClick() }
        r.onNodeWithContentDescription("Kecilkan tulisan").assertIsNotEnabled()
    }

    @Test fun `sambung bacaan membuka tempat terakhir`() {
        s.ingatTempat(Tempat("petang", 4)); mula()
        gambar("utama-sambung")
        r.onNodeWithText("Zikir Petang, doa 5").assertIsDisplayed()
        tekan("Sambung bacaan")
        r.onNodeWithText("Doa 5 daripada 21").assertIsDisplayed(); gambar("petang-5")
    }

    @Test fun `pembilang berhenti apabila cukup`() {
        mula(); tekan("Sebelum Tidur")
        r.onNodeWithTag("bacaan").performScrollToNode(androidx.compose.ui.test.hasTestTag("kira-99"))
        gambar("pembilang")
        repeat(4) { r.onNodeWithTag("kira-99").performClick() }
        r.onNodeWithText("Cukup 3 kali").assertExists(); gambar("cukup")
        assertEquals(3, s.kiraan("tidur", 99))
    }

    @Test fun `cari dan simpan doa`() {
        mula(); tekan("Semua Doa"); gambar("semua")
        r.onNodeWithText("Cari doa, contoh: makan").performTextInput("masuk masjid"); gambar("cari")
        r.onNodeWithText("Doa ketika masuk masjid").performClick()
        tatal("Simpan"); r.onNodeWithText("Simpan").performClick()
        r.onNodeWithText("Disimpan").assertIsDisplayed()
        assertEquals(setOf(20), s.kegemaran)
    }

    @Test fun `hafazan sembunyi, tunjuk dan tanda`() {
        mula(); tekan("Latih Hafazan"); gambar("hafazan")
        r.onNodeWithText("Sebelum Tidur").performClick(); gambar("hafaz")
        r.onNodeWithText("Sudah hafal 0 daripada 13").assertIsDisplayed()
        tekan("Sembunyikan teks"); r.onNodeWithText("Sembunyikan teks").assertDoesNotExist(); gambar("hafaz-sembunyi")
        r.onNodeWithText("Baca dari ingatan. Maksudnya di bawah boleh membantu.").assertIsDisplayed()
        tekan("Ulang lagi nanti"); tekan("Sudah hafal")
        r.onNodeWithText("Sudah hafal 1 daripada 13").assertIsDisplayed()
        assertEquals(setOf(100), s.hafal)
    }

    @Test fun `tukar mod gelap dan cerah`() {
        mula(); tekan("Mod gelap"); gambar("gelap-utama")
        assertEquals(ModPaparan.GELAP, s.mod)
        tekan("Sebelum Tidur"); gambar("gelap-tidur")
        r.onNodeWithTag("bacaan").performScrollToNode(androidx.compose.ui.test.hasTestTag("kira-99")); gambar("gelap-kira")
        r.onNodeWithText("Kembali").performClick(); tekan("Semua Doa"); gambar("gelap-semua")
        r.onNodeWithText("Kembali").performClick(); tekan("Tetapan")
        tekan("Ikut tetapan telefon"); assertEquals(ModPaparan.TELEFON, s.mod)
        tekan("Gelap"); gambar("gelap-tetapan")
        r.onNodeWithText("Kembali").performClick(); tekan("Mod gelap")
        assertEquals(ModPaparan.CERAH, s.mod)
    }

    @Test @Config(qualifiers = "w360dp-h740dp-night-xhdpi")
    fun `ikut telefon yang dalam mod gelap`() {
        mula(); r.onNodeWithText("Mod gelap").assertIsOn()
    }

    @Test fun `semak versi dan muat turun`() {
        mula(); r.onNodeWithText("Versi 1.2").assertExists(); tekan("Tetapan")
        tekan("Semak versi baharu"); r.onNodeWithText("Tidak dapat menyemak", substring = true).assertExists(); gambar("versi-gagal")
        fun v(n: String) = """{"tag_name":"v$n","assets":[{"browser_download_url":"https://github.com/${Kemaskini.REPO}/releases/download/v$n/P.apk"}]}"""
        jawapan = { v("1.2") }; tekan("Semak versi baharu"); r.onNodeWithText("Ini versi terkini.").assertExists()
        r.onNodeWithText("Muat turun").assertDoesNotExist()
        jawapan = { v("1.3") }; tekan("Semak versi baharu"); r.onNodeWithText("Ada versi baharu: 1.3").assertExists()
        r.onNodeWithText("Kembali").performClick(); gambar("versi-baharu")
        tekan("Muat turun")
        val i = org.robolectric.Shadows.shadowOf(konteks as android.app.Application).nextStartedActivity
        assertEquals("https://github.com/${Kemaskini.REPO}/releases/download/v1.3/P.apk", i.dataString)
    }

    @Test fun `tetapan peringatan`() {
        mula(); tekan("Tetapan"); gambar("tetapan")
        r.onAllNodesWithText("Padam").assertCountEquals(3); r.onNodeWithText("Mati").assertDoesNotExist()
        tekan("Zikir Pagi")
        r.onNodeWithContentDescription("Lewatkan 15 minit").performScrollTo().performClick()
        r.onNodeWithText("6:45 pagi").assertExists(); gambar("tetapan-peringatan")
        assertEquals(Tetap(true, 405), s.peringatan[Waktu.PAGI])
        tekan("Tentang aplikasi ini"); gambar("tentang")
    }

    @Test @Config(qualifiers = "w320dp-h600dp-xhdpi")
    fun `telefon kecil dengan tulisan paling besar masih boleh digunakan`() {
        mula(2f); gambar("besar-utama")
        tekan("Zikir Pagi")
        for (n in listOf("Besarkan tulisan", "Kecilkan tulisan")) r.onNodeWithContentDescription(n).assertIsDisplayed()
        r.onNodeWithText("Kembali").assertIsDisplayed()
        repeat(9) { r.onNodeWithContentDescription("Besarkan tulisan").performClick() }
        tatal("Dengar"); gambar("besar-bacaan")
        r.onNodeWithText("Kembali").performClick(); tekan("Tetapan"); tekan("Zikir Pagi"); gambar("besar-tetapan")
    }
}
