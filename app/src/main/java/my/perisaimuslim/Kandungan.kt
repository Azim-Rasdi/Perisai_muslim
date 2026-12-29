package my.perisaimuslim

import org.json.JSONArray
import org.json.JSONObject

data class Lafaz(val arab: String, val maksud: String)

data class Doa(
    val id: Int,
    val lafaz: Lafaz,
    val rujukan: String,
    val kali: Int,
    val adaAudio: Boolean,
    val lafazPetang: Lafaz?,
    val peringkat: List<Pair<String, Int>>,
)

data class Bab(val id: Int, val tajuk: String, val doa: List<Int>)

/** Satu doa seperti dipaparkan dalam sesi tertentu; pada waktu petang sebahagian lafaz berubah. */
data class Item(val doa: Doa, val petang: Boolean) {
    val gunaLafazPetang get() = petang && doa.lafazPetang != null
    val lafaz get() = if (gunaLafazPetang) doa.lafazPetang!! else doa.lafaz
}

/** Satu bacaan yang ditatal dari mula hingga tamat. */
data class Sesi(val kunci: String, val tajuk: String, val item: List<Item>)

class Kandungan(val bab: List<Bab>, val doa: Map<Int, Doa>, private val waktu: Map<String, List<Int>>) {

    fun sesi(kunci: String, kegemaran: Collection<Int> = emptyList()): Sesi? {
        val (tajuk, id) = when {
            kunci == KEGEMARAN -> "Doa Kegemaran" to kegemaran.sorted()
            kunci in TAJUK_WAKTU -> TAJUK_WAKTU.getValue(kunci) to waktu.getValue(kunci)
            kunci.startsWith("bab-") -> bab.find { "bab-${it.id}" == kunci }?.let { it.tajuk to it.doa } ?: return null
            else -> return null
        }
        return Sesi(kunci, tajuk, id.mapNotNull { doa[it] }.map { Item(it, kunci == PETANG) })
    }

    /** Cari pada tajuk dahulu, kemudian pada maksud doa. Setiap perkataan mesti dijumpai. */
    fun cari(soalan: String): List<Bab> {
        val kata = biasa(soalan).split(" ").filter { it.isNotEmpty() }
        if (kata.isEmpty()) return bab
        val (tajuk, lain) = bab.partition { b -> biasa(b.tajuk).let { t -> kata.all { it in t } } }
        return tajuk + lain.filter { b ->
            val isi = biasa(b.tajuk + " " + b.doa.joinToString(" ") { doa.getValue(it).lafaz.maksud })
            kata.all { it in isi }
        }
    }

    companion object {
        const val PAGI = "pagi"
        const val PETANG = "petang"
        const val TIDUR = "tidur"
        const val KEGEMARAN = "kegemaran"
        val TAJUK_WAKTU = mapOf(PAGI to "Zikir Pagi", PETANG to "Zikir Petang", TIDUR to "Sebelum Tidur")

        private fun biasa(s: String) =
            s.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

        fun baca(json: String): Kandungan {
            val o = JSONObject(json)
            return Kandungan(
                bab = o.getJSONArray("bab").objek().map { Bab(it.getInt("id"), it.getString("tajuk"), it.getJSONArray("doa").nombor()) },
                doa = o.getJSONArray("doa").objek().map(::doa).associateBy { it.id },
                waktu = o.getJSONObject("sesi").let { s -> TAJUK_WAKTU.keys.associateWith { s.getJSONArray(it).nombor() } },
            )
        }

        private fun doa(o: JSONObject) = Doa(
            id = o.getInt("id"),
            lafaz = lafaz(o),
            rujukan = o.getString("rujukan"),
            kali = o.getInt("kali"),
            adaAudio = o.getBoolean("audio"),
            lafazPetang = o.optJSONObject("petang")?.let(::lafaz),
            peringkat = o.optJSONArray("peringkat")?.let { a ->
                List(a.length()) { a.getJSONArray(it).let { p -> p.getString(0) to p.getInt(1) } }
            }.orEmpty(),
        )

        private fun lafaz(o: JSONObject) = Lafaz(o.getString("arab"), o.getString("maksud"))
        private fun JSONArray.objek() = List(length()) { getJSONObject(it) }
        private fun JSONArray.nombor() = List(length()) { getInt(it) }
    }
}

/** Untuk zikir berperingkat (33, 33, 34): sebutan semasa dan bilangannya. */
fun peringkatSemasa(peringkat: List<Pair<String, Int>>, kiraan: Int): Triple<String, Int, Int>? {
    var baki = kiraan
    for ((nama, n) in peringkat) {
        if (baki < n) return Triple(nama, baki, n)
        baki -= n
    }
    return peringkat.lastOrNull()?.let { (nama, n) -> Triple(nama, n, n) }
}
