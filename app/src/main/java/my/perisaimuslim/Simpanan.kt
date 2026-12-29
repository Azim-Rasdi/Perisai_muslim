package my.perisaimuslim

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

data class Tempat(val kunci: String, val indeks: Int)

/** Semua yang diingati oleh aplikasi. Disimpan dalam telefon sahaja. */
class Simpanan(private val prefs: SharedPreferences, private val hariIni: () -> String) {

    // ---- Saiz tulisan
    var tahapSaiz by mutableIntStateOf(prefs.getInt("saiz", SAIZ_ASAL).coerceIn(SKALA.indices))
        private set
    val skala get() = SKALA[tahapSaiz]
    val bolehBesar get() = tahapSaiz < SKALA.lastIndex
    val bolehKecil get() = tahapSaiz > 0

    fun ubahSaiz(langkah: Int) {
        tahapSaiz = (tahapSaiz + langkah).coerceIn(SKALA.indices)
        prefs.edit { putInt("saiz", tahapSaiz) }
    }

    // ---- Mod cerah atau gelap
    var mod by mutableStateOf(ModPaparan.entries.find { it.name == prefs.getString("mod", null) } ?: ModPaparan.TELEFON)
        private set

    fun tetapkanMod(m: ModPaparan) { mod = m; prefs.edit { putString("mod", m.name) } }

    // ---- Kegemaran dan hafazan
    var kegemaran by mutableStateOf(bacaSet("kegemaran")); private set
    var hafal by mutableStateOf(bacaSet("hafal")); private set

    fun tukarKegemaran(id: Int) {
        kegemaran = if (id in kegemaran) kegemaran - id else kegemaran + id
        tulisSet("kegemaran", kegemaran)
    }

    fun tandaHafal(id: Int, sudah: Boolean) {
        hafal = if (sudah) hafal + id else hafal - id
        tulisSet("hafal", hafal)
    }

    // ---- Tempat terakhir
    var tempat by mutableStateOf(
        prefs.getString("tempat-kunci", null)?.let { Tempat(it, prefs.getInt("tempat-indeks", 0)) })
        private set

    fun ingatTempat(t: Tempat) {
        tempat = t
        prefs.edit { putString("tempat-kunci", t.kunci); putInt("tempat-indeks", t.indeks) }
    }

    /** Bacaan ini sudah tamat; tiada lagi yang perlu disambung. */
    fun lupaTempat(kunci: String) {
        if (tempat?.kunci != kunci) return
        tempat = null
        prefs.edit { remove("tempat-kunci"); remove("tempat-indeks") }
    }

    // ---- Bacaan perlahan
    var perlahan by mutableStateOf(prefs.getBoolean("perlahan", false)); private set
    fun tetapkanPerlahan(ya: Boolean) { perlahan = ya; prefs.edit { putBoolean("perlahan", ya) } }

    // ---- Kiraan zikir: kekal jika keluar dari halaman, bermula semula setiap hari
    private var hariKiraan = ""
    private val kiraan = mutableStateMapOf<String, Int>()

    init { segarkanHari() }

    /** Dipanggil apabila aplikasi dibuka semula, supaya kiraan semalam tidak terbawa. */
    fun segarkanHari() {
        val hari = hariIni()
        if (hari == hariKiraan) return
        hariKiraan = hari
        kiraan.clear()
        prefs.all.keys.filter { it.startsWith(KIRAAN) && !it.startsWith("$KIRAAN$hari/") }
            .let { lama -> if (lama.isNotEmpty()) prefs.edit { lama.forEach(::remove) } }
        prefs.all.forEach { (k, v) -> if (k.startsWith(KIRAAN) && v is Int) kiraan[k] = v }
    }

    fun kiraan(sesi: String, id: Int) = kiraan[kunciKiraan(sesi, id)] ?: 0

    /** Tambah satu; pulangkan true hanya pada saat bilangan mencukupi. */
    fun kira(sesi: String, id: Int, sasaran: Int): Boolean {
        val kini = kiraan(sesi, id)
        if (kini >= sasaran) return false
        val k = kunciKiraan(sesi, id)
        kiraan[k] = kini + 1
        prefs.edit { putInt(k, kini + 1) }
        return kini + 1 == sasaran
    }

    fun kosongkanKiraan(sesi: String, id: List<Int>) = prefs.edit {
        id.map { kunciKiraan(sesi, it) }.forEach { kiraan.remove(it); remove(it) }
    }

    private fun kunciKiraan(sesi: String, id: Int) = "$KIRAAN$hariKiraan/$sesi/$id"

    // ---- Peringatan
    var peringatan by mutableStateOf(Waktu.entries.associateWith {
        Tetap(prefs.getBoolean("ingat-${it.kunci}", false), prefs.getInt("masa-${it.kunci}", it.minitAsal))
    })
        private set

    fun tetapkanPeringatan(w: Waktu, t: Tetap) {
        peringatan = peringatan + (w to t)
        prefs.edit { putBoolean("ingat-${w.kunci}", t.hidup); putInt("masa-${w.kunci}", t.minit) }
    }

    private fun bacaSet(k: String) = prefs.getStringSet(k, null).orEmpty().mapNotNull(String::toIntOrNull).toSet()
    private fun tulisSet(k: String, s: Set<Int>) = prefs.edit { putStringSet(k, s.map(Int::toString).toSet()) }

    companion object {
        val SKALA = listOf(1f, 1.2f, 1.4f, 1.65f, 1.9f, 2.2f, 2.5f)
        const val SAIZ_ASAL = 1
        const val NAMA = "perisai"
        private const val KIRAAN = "kiraan/"
    }
}

enum class ModPaparan(val tajuk: String) { CERAH("Cerah"), GELAP("Gelap"), TELEFON("Ikut tetapan telefon") }

/** Tetapan satu peringatan; [minit] dikira dari tengah malam. */
data class Tetap(val hidup: Boolean, val minit: Int)

enum class Waktu(val kunci: String, val minitAsal: Int) {
    PAGI(Kandungan.PAGI, 6 * 60 + 30),
    PETANG(Kandungan.PETANG, 18 * 60),
    TIDUR(Kandungan.TIDUR, 22 * 60);

    val tajuk get() = Kandungan.TAJUK_WAKTU.getValue(kunci)
}

/** 390 -> "6:30 pagi" */
fun masaMelayu(minit: Int): String {
    val jam = minit / 60
    val sebutan = when (jam) {
        in 0..11 -> "pagi"
        12, 13 -> "tengah hari"
        in 14..18 -> "petang"
        else -> "malam"
    }
    return "${(jam + 11) % 12 + 1}:${(minit % 60).toString().padStart(2, '0')} $sebutan"
}

fun tarikhHariIni(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date())

fun prefs(k: android.content.Context): SharedPreferences = k.getSharedPreferences(Simpanan.NAMA, android.content.Context.MODE_PRIVATE)

fun buatSimpanan(k: android.content.Context) = Simpanan(prefs(k), ::tarikhHariIni)
