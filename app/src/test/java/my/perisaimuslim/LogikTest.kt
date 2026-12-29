package my.perisaimuslim

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.util.Calendar
import java.util.GregorianCalendar
import kotlinx.coroutines.runBlocking
import my.perisaimuslim.ui.Palet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

val ASET = File("src/main/assets")
fun kandunganUjian() = Kandungan.baca(File(ASET, "doa.json").readText())

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LogikTest {
    private val k = kandunganUjian()
    private val konteks = ApplicationProvider.getApplicationContext<Context>()
    private val prefs = konteks.getSharedPreferences("uji", 0)
    private var hari = "2026-01-01"
    private fun simpanan() = Simpanan(prefs) { hari }

    // ---- Kandungan
    @Test fun `semua 132 bab dan 267 doa lengkap`() {
        assertEquals((1..132).toList(), k.bab.map { it.id })
        assertEquals((1..267).toList(), k.bab.flatMap { it.doa })
        for (d in k.doa.values) for (l in listOfNotNull(d.lafaz, d.lafazPetang)) {
            assertTrue("${d.id}", l.arab.isNotBlank() && l.maksud.isNotBlank() && d.rujukan.isNotBlank())
            assertFalse("${d.id}", Regex("\\(\\(|\\)\\)|\u0640|\\*").containsMatchIn(l.arab))
            assertFalse("${d.id}", Regex("salla All|RadiAllah").containsMatchIn(l.maksud + d.rujukan))
        }
    }

    @Test fun `hanya doa 153 tiada rakaman`() {
        for (d in k.doa.values) assertEquals("${d.id}", d.id != 153, File(ASET, "audio/${d.id}.mp3").exists() && d.adaAudio)
    }

    @Test fun `bilangan zikir betul`() {
        val kali = mapOf(76 to 3, 83 to 7, 91 to 100, 92 to 10, 93 to 100, 104 to 3, 148 to 7, 106 to 100)
        for ((id, n) in kali) assertEquals("$id", n, k.doa.getValue(id).kali)
        assertTrue(k.doa.getValue(92).lafaz.maksud.contains("Sepuluh kali"))
        assertEquals(Triple("Alhamdulillah", 0, 33), peringkatSemasa(k.doa.getValue(106).peringkat, 33))
        assertEquals(Triple("Allahu Akbar", 34, 34), peringkatSemasa(k.doa.getValue(106).peringkat, 100))
    }

    @Test fun `zikir pagi dan petang menggunakan lafaz yang sesuai`() {
        val pagi = k.sesi("pagi")!!.item; val petang = k.sesi("petang")!!.item
        assertEquals((75..98) - 97, pagi.map { it.doa.id })
        assertEquals((75..98) - listOf(93, 94, 95), petang.map { it.doa.id })
        assertEquals(listOf(77, 78, 80, 81, 89, 90), petang.filter { it.gunaLafazPetang }.map { it.doa.id })
        assertTrue(petang.first { it.doa.id == 77 }.lafaz.arab.startsWith("أَمْسَيْنَا"))
        assertTrue(pagi.none { it.gunaLafazPetang })
    }

    @Test fun `carian mengikut tajuk dan maksud`() {
        assertTrue(k.cari("makan").isNotEmpty())
        assertTrue(k.cari("  MASJID masuk ").any { it.tajuk.contains("masjid", true) })
        assertEquals(132, k.cari("").size)
        assertTrue(k.cari("zzz").isEmpty())
    }

    // ---- Simpanan
    @Test fun `kiraan berhenti pada sasaran, kekal, dan bermula semula esok`() {
        val s = simpanan()
        assertEquals(listOf(false, false, true, false), List(4) { s.kira("pagi", 76, 3) })
        assertEquals(3, simpanan().kiraan("pagi", 76))
        assertEquals(0, s.kiraan("petang", 76))
        hari = "2026-01-02"; s.segarkanHari()
        assertEquals(0, s.kiraan("pagi", 76))
        assertTrue(prefs.all.keys.none { it.startsWith("kiraan/") })
    }

    @Test fun `saiz tulisan ada had dan diingati`() {
        val s = simpanan()
        repeat(20) { s.ubahSaiz(1) }; assertFalse(s.bolehBesar); assertEquals(Simpanan.SKALA.last(), simpanan().skala)
        repeat(20) { s.ubahSaiz(-1) }; assertFalse(s.bolehKecil)
    }

    @Test fun `kegemaran, hafazan dan tempat diingati`() {
        val s = simpanan()
        s.tukarKegemaran(5); s.tukarKegemaran(9); s.tukarKegemaran(5); s.tandaHafal(7, true); s.ingatTempat(Tempat("pagi", 4))
        simpanan().run { assertEquals(setOf(9), kegemaran); assertEquals(setOf(7), hafal); assertEquals(Tempat("pagi", 4), tempat) }
        s.lupaTempat("petang"); assertEquals(4, s.tempat!!.indeks)
        s.lupaTempat("pagi"); assertNull(simpanan().tempat)
    }

    @Test fun `mod paparan mengikut telefon pada asalnya dan pilihan diingati`() {
        assertEquals(ModPaparan.TELEFON, simpanan().mod)
        simpanan().tetapkanMod(ModPaparan.GELAP)
        assertEquals(ModPaparan.GELAP, simpanan().mod)
    }

    @Test fun `kontras tulisan sekurang-kurangnya 7 dalam mod cerah dan gelap`() {
        for (p in listOf(Palet.Cerah, Palet.Gelap)) mapOf(
            "isi" to (p.Dakwat to p.Latar), "pudar" to (p.Pudar to p.Latar), "ralat" to (p.Ralat to p.Latar),
            "tajuk" to (p.Utama to p.Latar), "butang" to (p.AtasUtama to p.Utama), "kad" to (p.Dakwat to p.Kad), "pudar pada kad" to (p.Pudar to p.Kad),
            "panel" to (p.Dakwat to p.Lembut), "butang lembut" to (p.AtasLembut to p.Lembut),
            "aktif" to (p.AtasAktif to p.Aktif),
            "pagi" to (p.AtasFajar to p.Fajar), "petang" to (p.AtasSenja to p.Senja), "tidur" to (Color.White to p.Malam),
        ).forEach { (nama, w) ->
            val (a, b) = listOf(w.first.luminance(), w.second.luminance()).sortedDescending()
            val k = (a + .05f) / (b + .05f)
            assertTrue("$nama, gelap=${p.gelap}: $k", k >= 7f)
        }
    }

    // ---- Peringatan
    @Test fun `masa peringatan seterusnya`() {
        val kini = GregorianCalendar(2026, Calendar.DECEMBER, 31, 6, 30, 0)
        assertEquals(GregorianCalendar(2026, Calendar.DECEMBER, 31, 18, 0, 0).timeInMillis, masaSeterusnya(kini, 18 * 60))
        assertEquals(GregorianCalendar(2027, Calendar.JANUARY, 1, 6, 30, 0).timeInMillis, masaSeterusnya(kini, 6 * 60 + 30))
    }

    @Test fun `masa disebut dalam bahasa Melayu`() {
        assertEquals(listOf("12:00 pagi", "6:30 pagi", "12:15 tengah hari", "6:00 petang", "10:00 malam"),
            listOf(0, 390, 735, 1080, 1320).map(::masaMelayu))
    }

    @Test fun `peringatan disusun semula selepas telefon dihidupkan`() {
        val am = shadowOf(konteks.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        PenerimaPeringatan().onReceive(konteks, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertEquals(0, am.scheduledAlarms.size)
        buatSimpanan(konteks).tetapkanPeringatan(Waktu.PAGI, Tetap(true, 390))
        PenerimaPeringatan().onReceive(konteks, Intent(Intent.ACTION_BOOT_COMPLETED))
        assertEquals(1, am.scheduledAlarms.size)
        assertEquals("mesti tepat pada masanya", 0L, am.scheduledAlarms.single().windowLengthMs)
    }

    // ---- Versi baharu
    private fun json(tag: String, url: String = "https://github.com/${Kemaskini.REPO}/releases/download/$tag/PerisaiMuslim.apk") =
        """{"tag_name":"$tag","assets":[{"browser_download_url":"https://github.com/${Kemaskini.REPO}/releases/download/$tag/nota.txt"},{"browser_download_url":"$url"}]}"""

    @Test fun `banding nombor versi`() {
        for ((a, b) in listOf("1.10" to "1.9", "2.0" to "1.9", "1.2.1" to "1.2")) {
            assertTrue(Kemaskini.lebihBaharu(a, b)); assertFalse(Kemaskini.lebihBaharu(b, a))
        }
        assertFalse(Kemaskini.lebihBaharu("1.2", "1.2")); assertFalse(Kemaskini.lebihBaharu("1.2.0", "1.2"))
    }

    @Test fun `semak sekali sehari, ingat hasil, dan hilang selepas dikemas kini`() = runBlocking {
        var kali = 0
        fun buat(versi: String) = Kemaskini(prefs, versi, { hari }) { kali++; json("v1.3") }
        val a = buat("1.2"); assertNull(a.baharu)
        a.semakHarian(); a.semakHarian()
        assertEquals(1, kali); assertEquals("1.3", a.baharu!!.versi); assertTrue(a.baharu!!.pautan.endsWith(".apk"))
        buat("1.2").let { it.semakHarian(); assertEquals(1, kali); assertEquals("1.3", it.baharu!!.versi) }
        assertNull(buat("1.3").baharu)
        hari = "2026-01-02"; a.semakHarian(); assertEquals(2, kali)
    }

    @Test fun `semakan gagal tidak mengganggu dan dicuba semula`() = runBlocking {
        val asing = "https://contoh.com/PerisaiMuslim.apk"
        var jawapan: () -> String = { throw java.io.IOException("tiada internet") }
        val a = Kemaskini(prefs, "1.2", { hari }) { jawapan() }
        for (j in listOf(jawapan, { "<html>" }, { json("terkini") }, { json("v1.3", asing) }, { """{"tag_name":"v1.3","assets":[]}""" })) {
            jawapan = j; a.semakHarian()
            assertEquals(Semakan.GAGAL, a.semakan); assertNull(a.baharu)
        }
        jawapan = { json("v1.3") }; a.semakHarian()
        assertEquals("1.3", a.baharu!!.versi)
    }

    // ---- Aplikasi sebenar
    @Test fun `aplikasi dibuka dalam mod gelap dan memberitahu telefon`() {
        buatSimpanan(konteks).tetapkanMod(ModPaparan.GELAP)
        Robolectric.buildActivity(MainActivity::class.java).use { a ->
            a.setup(); shadowOf(Looper.getMainLooper()).idle()
            val w = a.get().window
            assertFalse(WindowCompat.getInsetsController(w, w.decorView).isAppearanceLightStatusBars)
        }
        buatSimpanan(konteks).tetapkanMod(ModPaparan.CERAH)
        Robolectric.buildActivity(MainActivity::class.java).use { a ->
            a.setup(); shadowOf(Looper.getMainLooper()).idle()
            val w = a.get().window
            assertTrue(WindowCompat.getInsetsController(w, w.decorView).isAppearanceLightStatusBars)
        }
    }
}
