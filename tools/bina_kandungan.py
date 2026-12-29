#!/usr/bin/env python3
"""Bina app/src/main/assets/doa.json daripada sumber dalam tools/sumber.

Sumber:
  hisnul-muslim-en-ms-in.sql  terjemahan Melayu "Perisai Muslim" (IslamHouse), disusun oleh adiman-dev
  adhkar.json                 teks Arab penuh yang sepadan dengan rakaman (rn0x/Adhkar-json)
  quran-tanzil-simple.txt     teks Al-Quran Tanzil, untuk semakan sahaja
"""
import json, re, sqlite3
from unicodedata import normalize
from pathlib import Path

AKAR = Path(__file__).resolve().parent.parent
SUMBER = AKAR / "tools/sumber"
ASET = AKAR / "app/src/main/assets"

# ---- Pembetulan salah imbas/taip sahaja. (id, asal, betul); mesti dijumpai tepat sekali.
EJAAN_MAKSUD = [
    (74, "bawasanya", "bahawasanya"), (75, "diperhara", "dipelihara"),
    (108, "mencukupkannnya", "mencukupkannya"), (130, "daripda", "daripada"),
    (160, "daln letakkan", "dan letakkan"), (164, "ampunlah", "ampunilah"),
    (165, "meberi", "memberi"), (165, "yang perhi dahulu", "yang pergi dahulu"),
    (166, "keburukkannya", "keburukannya"), (199, "Seisapa", "Sesiapa"),
    (229, "makan pohonlah", "maka pohonlah"), (238, "Baginda melakukannya selepas solat subuh)", "Baginda (melakukannya selepas solat subuh)"),
    (239, "ketikat", "ketika"), (255, "merekat yang", "mereka yang"),
    (264, "sebail-baik", "sebaik-baik"), (266, "menghitun", "menghitung"),
    (267, "makan tahanlah", "maka tahanlah"),
    # Kedua-dua sumber Arab menyebut sepuluh kali (عشر مرات).
    (92, "(Seratus kali)(1) atau (Sekali sahaja ketika penat)(2)",
         "(Sepuluh kali) atau (Sekali sahaja ketika penat)"),
]
EJAAN_RUJUKAN = [(7, "Sahir", "Sahih"), (49, "Sahit", "Sahih"), (81, "adalam", "dalam"),
                 (83, "Zalul", "Zadul"), (89, "Zaul", "Zadul"), (153, "3/190/", "3/190.")]

# ---- Maksud surah seperti dicetak dalam buku Perisai Muslim (tiada dalam pangkalan data).
IKHLAS = ("Dengan nama Allah Yang Maha Pemurah lagi Maha Mengasihani. Katakanlah (wahai Muhammad): (Tuhanku) ialah "
  "Allah Yang Maha Esa. Allah yang menjadi tumpuan sekalian makhluk untuk memohon sebarang hajat. Dia tidak beranak "
  "dan Dia pula tidak diperanakkan dan tidak ada seseorang pun yang serupa denganNya.")
FALAQ = ("Dengan nama Allah Yang Maha Pemurah lagi Maha Mengasihani. Katakanlah (wahai Muhammad): Aku berlindung dengan "
  "(Allah) Tuhan yang menguasai waktu subuh dan aku berlindung daripada kejahatan sekalian makhluk, dan daripada "
  "kejahatan malam apabila ia gelap-gelita dan daripada kejahatan tukang-tukang sihir yang menghembus pada "
  "simpulan-simpulan (dan ikatan-ikatan), serta dari kejahatan orang yang dengki apabila dia melakukan hasad dengki.")
NAS = ("Dengan nama Allah Yang Maha Pemurah lagi Maha Mengasihani. Katakanlah (wahai Muhammad): Aku berlindung dengan "
  "(Allah) Tuhan (yang memelihara dan menguasai) sekalian manusia. Yang Memerintah sekalian manusia. Tuhan yang berhak "
  "disembah oleh sekalian manusia. Dari kejahatan (bisikan) syaitan yang biasa bersembunyi. Yang membisikkan "
  "(kejahatan) ke dalam hati manusia. (Iaitu pembisik dan penghasut) dari kalangan jin dan manusia.")
KURSI = ("Allah, tiada Tuhan yang berhak disembah melainkan Dia, Yang Tetap hidup, Yang Kekal selama-lamanya mentadbirkan "
  "(sekalian makhlukNya). Yang tidak mengantuk usahkan tidur. Yang memiliki segala yang ada di langit dan yang ada di "
  "bumi. Tiada sesiapa yang dapat memberi syafaat (pertolongan) di sisiNya melainkan dengan izinNya, Yang Mengetahui "
  "segala yang ada di hadapan mereka dan segala yang ada di belakang mereka, sedang mereka tidak mengetahui sesuatu pun "
  "dari (kandungan) ilmu Allah melainkan perkara yang Allah kehendaki (memberitahu kepadanya). Luasnya Kursi Allah "
  "meliputi langit dan bumi dan tiadalah menjadi keberatan kepada Allah menjaga serta memelihara keduanya dan Dialah "
  "Yang Maha Tinggi (darjat kemuliaanNya), lagi Maha Besar (kekuasaanNya).")
AKHIR_BAQARAH = ("Rasulullah telah beriman dengan segala yang diturunkan kepadanya daripada Tuhannya. Demikian juga "
  "orang-orang yang beriman. Semuanya beriman kepada Allah, Para MalaikatNya, Kitab-kitabNya dan Rasul-rasulNya. (Mereka "
  "berkata): Kami tidak membezakan di antara seorang rasul dengan Rasul-rasul yang lain. Mereka berkata lagi: Kami dengar "
  "dan kami taat. (Kami memohon) keampunanMu wahai Tuhan kami dan kepadaMu jualah tempat kembali.\n\nAllah tidak "
  "memberatkan seseorang melainkan dengan sesuatu yang terdaya dilakukan olehnya. Dia mendapat pahala daripada kebaikan "
  "yang diusahakannya dan dia juga menanggung dosa dari kejahatan yang diusahakannya. (Mereka berdoa dengan berkata): "
  "Wahai Tuhan kami! Janganlah Engkau mengirakan kami bersalah jika kami terlupa atau kami tersalah. Wahai Tuhan kami! "
  "Janganlah Engkau bebankan kepada kami bebanan yang berat seperti yang telah Engkau bebankan kepada orang-orang yang "
  "terdahulu daripada kami. Wahai Tuhan kami! Janganlah Engkau pikulkan kepada kami sesuatu yang kami tidak terdaya "
  "memikulnya dan maafkanlah kesalahan kami serta ampunkanlah dosa kami dan berilah rahmat kepada kami. Engkaulah "
  "Penolong kami. Oleh itu, tolonglah kami untuk mencapai kemenangan ke atas kaum-kaum yang kafir.")
ALI_IMRAN = "\n\n".join([
  "Sesungguhnya pada kejadian langit dan bumi, dan pada pertukaran malam dan siang, ada tanda-tanda (kekuasaan, "
  "kebijaksanaan dan keluasan rahmat Allah) bagi orang-orang yang berakal, (190)",
  "(Iaitu) orang-orang yang menyebut dan mengingati Allah sama ada ketika berdiri, duduk atau berbaring dan mereka "
  "memikirkan tentang kejadian langit dan bumi (sambil berkata): Wahai Tuhan kami! Tidaklah Engkau menjadikan semua ini "
  "dengan sia-sia, Maha Suci Engkau, maka peliharalah kami dari azab Neraka (191).",
  "Wahai Tuhan kami! Sesungguhnya orang-orang yang Engkau telah masukkan ke dalam Neraka maka sesungguhnya Engkau telah "
  "menghinakannya dan orang-orang yang zalim tidak ada baginya walaupun seorang penolong (192).",
  "Wahai Tuhan kami! Sesungguhnya kami telah mendengar seorang Penyeru (Rasul) yang menyeru kepada keimanan berkata: "
  "Berimanlah kamu kepada Tuhan kamu, maka kami pun beriman. Wahai Tuhan kami, ampunkanlah dosa-dosa kami dan hapuskanlah "
  "kesalahan-kesalahan kami dan matikanlah kami bersama orang-orang yang baik (yang banyak berbuat kebajikan) (193).",
  "Wahai Tuhan kami! Berikanlah kepada kami pahala yang telah Engkau janjikan kepada kami melalui Rasul-rasulMu dan "
  "janganlah Engkau hinakan kami pada Hari Kiamat, sesungguhnya Engkau tidak memungkiri janji (194).",
  "Maka Tuhan mereka memperkenankan doa mereka (dengan firmanNya): Sesungguhnya Aku tidak akan mensia-siakan amalan "
  "orang-orang yang beramal dari kalangan kamu, sama ada lelaki atau perempuan, (kerana) setengah kamu (adalah keturunan) "
  "dari setengahnya yang lain, maka orang-orang yang berhijrah (kerana menyelamatkan agamanya) dan yang diusir keluar dari "
  "tempat tinggalnya dan yang disiksa (dengan pelbagai siksaan) kerana menjalankan agamaKu dan yang berperang (untuk "
  "mempertahankan Islam) dan yang terbunuh (gugur Syahid dalam perang Sabil), sesungguhnya Aku akan hapuskan "
  "kesalahan-kesalahan mereka dan sesungguhnya Aku akan masukkan mereka ke dalam Syurga yang mengalir di bawahnya beberapa "
  "sungai, sebagai pahala dari sisi Allah dan di sisi Allah jualah pahala yang sebaik-baiknya (bagi mereka yang beramal "
  "soleh) (195).",
  "Jangan sekali-kali engkau (wahai Muhammad) terpedaya oleh usaha gerakan orang-orang kafir di dalam negeri (yang membawa "
  "keuntungan kepada mereka) (196).",
  "(Semua) itu hanyalah kesenangan yang sedikit, (yang akan lenyap), lalu tempat kembali mereka adalah Neraka Jahannam dan "
  "itulah seburuk-buruk tempat tinggal (197).",
  "Sebaliknya orang-orang yang bertakwa kepada Tuhan mereka, akan beroleh Syurga-syurga yang mengalir di bawahnya beberapa "
  "sungai, mereka kekal di dalamnya sebagai tempat tinggal (yang dikurniakan) oleh Allah dan segala yang ada di sisi Allah "
  "adalah lebih baik bagi orang-orang yang berbakti (yang taat, yang banyak berbuat kebajikan) (198).",
  "Dan sesungguhnya ada di antara Ahli Kitab (Yahudi dan Nasrani) yang beriman kepada Allah dan (kepada) apa yang diturunkan "
  "kepada kamu (Al-Quran) dan juga (kepada) apa yang diturunkan kepada mereka. Mereka tunduk kepada Allah dengan tidak "
  "menukarkan ayat-ayat Allah untuk mengambil keuntungan dunia yang sedikit. Mereka itu beroleh pahalanya di sisi Tuhan "
  "mereka. Sesungguhnya Allah amat segera perhitungan hisabNya (199).",
  "Wahai orang-orang yang beriman! Bersabarlah kamu dan kuatkanlah kesabaranmu dan bersedialah (dengan kekuatan pertahanan "
  "di perbatasan) serta bertakwalah kamu kepada Allah semoga kamu berjaya (mencapai kemenangan) (200)."])
TIGA_QUL = f"Al-Ikhlas: {IKHLAS}\n\nAl-Falaq: {FALAQ}\n\nAn-Nas: {NAS}"
TAMBAH_MAKSUD = {4: ALI_IMRAN, 70: TIGA_QUL, 71: KURSI, 75: KURSI, 76: TIGA_QUL, 99: TIGA_QUL, 100: KURSI, 101: AKHIR_BAQARAH}

KALI = {83: 7, 92: 10, 104: 3, 119: 3, 130: 3, 148: 7}
# Zikir berperingkat: sebutan ringkas dan bilangannya.
PERINGKAT = {106: [["Subhanallah", 33], ["Alhamdulillah", 33], ["Allahu Akbar", 34]]}

# ---- Pembetulan kurungan dan arahan pada teks Arab selepas dikemaskan. {…} ialah arahan/riwayat, bukan bacaan.
ARAB_BETUL = [
    (5, "وَلاَ قُوَّة", "وَلاَ قُوَّةٍ"),
    (19, "(اللَّهُمَّ اجْعَلْ فِي قَلْبِي", "اللَّهُمَّ اجْعَلْ فِي قَلْبِي"),
    (19, ")([", " ["), (19, "])[(", "] ["), (19, ")][(", "] ["), (19, ")]", "]"),
    (21, "يَبْدَأُ بِرِجْلِهِ الْيُسْرَى {وَيَقُولُ:}", "{يَبْدَأُ بِرِجْلِهِ الْيُسْرَى وَيَقُولُ:}"),
    (23, "يَقُولُ ذَلِكَ عَقِبَ تَشَهُّدِ الْمُؤَذِّنِ", "{يَقُولُ ذَلِكَ عَقِبَ تَشَهُّدِ الْمُؤَذِّنِ}"),
    (66, "(ثَلاَثَاً)", "{ثَلاَثاً}"), (67, "[ثلاثاً]", "{ثلاثاً}"),
    (69, "(ثلاثاً وثلاثين)", "{ثلاثاً وثلاثين}"),
    (99, "يَجْمَعُ كَفَّيْهِ ثُمَّ يَنْفُثُ فِيهِمَا فَيَقْرَأُ فِيهِمَا:", "{يَجْمَعُ كَفَّيْهِ ثُمَّ يَنْفُثُ فِيهِمَا فَيَقْرَأُ فِيهِمَا:}"),
    (99, "ثُمَّ يَمْسَحُ", "{ثُمَّ يَمْسَحُ"), (99, "وَمَا أَقبَلَ مِنْ جَسَدِهِ {(", "وَمَا أَقبَلَ مِنْ جَسَدِهِ ("),
    (106, "(ثلاثاً وثلاثين)", "{ثلاثاً وثلاثين}"), (106, "(أربعاً وثلاثينَ", "{أربعاً وثلاثينَ}"),
    (114, "[(يَنْفُثُ عَنْ يَسَارِهِ (ثلاثاً - (يَسْتَعِيذُ", "يَنْفُثُ عَنْ يَسَارِهِ (ثلاثاً) - يَسْتَعِيذُ"),
    (114, "(ثَلاَثَ مَرَّاتٍ -", "(ثَلاَثَ مَرَّاتٍ) -"), (114, "عَلَيْهِ]", "عَلَيْهِ"),
    (119, "ثلاثَ مرَّاتٍ والثَّالِثَةُ يَجْهَرُ بها ويَمُدُّ بها صَوتَهُ يقولُ:", "{ثلاثَ مرَّاتٍ والثَّالِثَةُ يَجْهَرُ بها ويَمُدُّ بها صَوتَهُ يقولُ:}"),
    (134, "يَقُولُ:", "{يَقُولُ:}"),
    (138, "وَاتْفُلْ عَلَى يَسَارِكَ (ثلاثاً", "{وَاتْفُلْ عَلَى يَسَارِكَ (ثلاثاً)}"),
    (165, "أَسْاَلُ", "أَسْأَلُ"), (195, "رضي الله عنه قَاَلَ", "رضي الله عنه قَالَ"),
    (195, "عَنِ ابْنِ عُمَرَ", "{عَنِ ابْنِ عُمَرَ"), (195, "أَنْ يَقُومَ:", "أَنْ يَقُومَ:}"),
    (207, "{اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ}", "اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ،"),
    (260, "{؟ فَقُلْتُ", "؟ {فَقُلْتُ"),
]
BAQIYAT = ("{الْبَاقِيَاتُ الصَّالِحَاتُ:} سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلاَ إِلَهَ إِلاَّ اللَّهُ، وَاللَّهُ أَكْبَرُ، "
           "وَلاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ")          # sumber tidak berbaris

# ---- Lafaz petang, mengikut nota kaki buku.
PETANG_ARAB = {
    77: [("أَصْبَحْنَا وَأَصْبَحَ", "أَمْسَيْنَا وَأَمْسَى"), ("هَذَا الْيَوْمِ", "هَذِهِ اللَّيْلَةِ"), ("بَعْدَهُ", "بَعْدَهَا")],
    78: [("بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا", "بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا"), ("النُّشُورُ", "الْمَصِيرُ")],
    80: [("أَصْبَحْتُ", "أَمْسَيْتُ")],
    81: [("أَصْبَحَ", "أَمْسَى")],
    89: [("أَصْبَحْنَا وَأَصْبَحَ", "أَمْسَيْنَا وَأَمْسَى"), ("هَذَا الْيَوْمِ", "هَذِهِ اللَّيْلَةِ"), ("فَتْحَهُ", "فَتْحَهَا"),
         ("نَصْرَهُ", "نَصْرَهَا"), ("نورَهُ", "نُورَهَا"), ("بَرَكَتَهُ", "بَرَكَتَهَا"), ("هُدَاهُ", "هُدَاهَا"),
         ("مَا فِيهِ", "مَا فِيهَا"), ("بَعْدَهُ", "بَعْدَهَا")],
    90: [("أَصْبَحْنا", "أَمْسَيْنَا")],
}
PETANG_MAKSUD = {
    77: [("pagi", "petang"), ("hari ini", "malam ini")],
    78: [("waktu pagi kami, denganMu kami hayati waktu petang kami", "waktu petang kami, denganMu kami hayati waktu pagi kami")],
    80: [("pagi", "petang")], 81: [("pagi", "petang")],
    89: [("pagi", "petang"), ("hari ini", "malam ini")], 90: [("pagi", "petang")],
}

BASMALAH = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ"
HARAKAT = "\u064b-\u0652\u0670\u0653-\u065f"


def tukar(teks, pasangan, id_):
    teks = normalize("NFC", teks)
    for a, b in pasangan:
        a, b = normalize("NFC", a), normalize("NFC", b)
        assert a in teks, f"{id_}: '{a}' tidak dijumpai"
        teks = teks.replace(a, b)
    return teks


def rangka(s):
    """Rangka huruf tanpa baris, alif dan hamzah: tahan perbezaan rasm."""
    return re.sub("[^ب-ي]", "", re.sub("[ٱأإآاىءؤئـ]", "", s))


def kemas_arab(id_, t):
    t = normalize("NFC", t).replace("\u0640", "").replace("\u00a0", " ")
    t = re.sub(r"صل[ىي] الله عليه وسلم", "ﷺ", t).replace("بسم الله الرحمن الرحيم", BASMALAH)
    if 75 <= id_ <= 98:
        t = re.sub(r"\[[^\]]*أمسى[^\]]*\]", "", t)
        t = re.sub(r"(\)\)).*$", r"\1", t, flags=re.S)       # bilangan dipaparkan pada pembilang
    t = re.sub(r"\s*\*\s*", " ۝ ", t)
    t = re.sub(r"\s+", " ", t).strip()
    buka, tutup = t.count("(("), t.count("))")
    if buka and buka == tutup and not re.search(r"\(\((?:(?!\)\)).)*\(\(", t):
        hasil = ""
        for bah in re.split(r"(\(\(.*?\)\)|﴿.*?﴾)", t):
            if bah.startswith("(("):
                hasil += bah[2:-2].strip() + " "
            elif bah.startswith("﴿"):
                hasil += bah + " "
            else:
                isi = bah.strip(" .،:")
                if not re.search("[ء-ي]", isi):
                    continue
                if isi.startswith("["):                      # tambahan riwayat: sebahagian bacaan
                    hasil += bah.strip() + " "
                elif re.fullmatch(r"\(?\s*(ثلاث|سبع|عشر|مائ|أربع)\S*\s*مر\S*\s*\)?", re.sub(f"[{HARAKAT}]", "", isi)):
                    continue
                else:
                    hasil += "{" + bah.strip(" .،") + "} "
        t = hasil
    else:
        t = t.replace("((", "").replace("))", "")
        m = re.fullmatch(r"\(\s*(.*?)\s*\)\s*\.?", t)
        if m and id_ <= 19:
            t = m.group(1)
    t = re.sub(r"\s+([،.؛])", r"\1", t).replace("[ ", "[").replace(" ]", "]")
    t = re.sub(r"\.{2,}\s*$", "", t.strip())
    return re.sub(r"\s+", " ", t).strip().rstrip(".").strip()


def semak_quran(entri):
    mushaf = "".join(rangka(re.sub("[\u06d6-\u06ed]", "", b.split("|", 2)[2]))
                     for b in (SUMBER / "quran-tanzil-simple.txt").read_text("utf8").splitlines()
                     if re.match(r"\d+\|\d+\|", b))
    n = 0
    for e in entri:
        for petikan in re.findall("﴿(.*?)﴾", e["arab"]):
            for ayat in petikan.split("۝"):
                n += 1
                assert rangka(ayat) in mushaf, f"{e['id']}: ayat tidak sepadan dengan mushaf: {ayat}"
    return n


def main():
    db = sqlite3.connect(":memory:")
    db.executescript((SUMBER / "hisnul-muslim-en-ms-in.sql").read_text("utf8"))
    arab = {}
    for g in json.loads((SUMBER / "adhkar.json").read_text("utf8")):
        for i in g["array"]:
            arab[int(re.sub(r"\D", "", i["filename"]))] = (i["text"], i["count"])
    nota = lambda s: re.sub(r"\n{3,}", "\n\n", s.replace("(salla Allaahu ʻalayhi wa salaam)", "ﷺ")
                            .replace("(RadiAllah ʻanhu)", "r.a.").strip())
    entri, bab = [], {}
    for id_, b, ar_sql, maksud, rujukan in db.execute(
            "select id,group_id,ar_dua,ms_translation,ms_reference from dua order by id"):
        teks, kali = arab.get(id_, (ar_sql, 1))
        if id_ == 265:
            teks = BAQIYAT
        maksud, rujukan = nota(maksud), nota(rujukan)
        for senarai, medan in ((EJAAN_MAKSUD, "m"), (EJAAN_RUJUKAN, "r")):
            for i, a, c in senarai:
                if i == id_:
                    if medan == "m": maksud = tukar(maksud, [(a, c)], id_)
                    else: rujukan = tukar(rujukan, [(a, c)], id_)
        if id_ in TAMBAH_MAKSUD:
            maksud += "\n\nMaksudnya:\n" + TAMBAH_MAKSUD[id_]
        ar = kemas_arab(id_, teks)
        for i, a, c in ARAB_BETUL:
            if i == id_:
                ar = tukar(ar, [(a, c)], id_)
        ar = re.sub(r"\s+", " ", re.sub(r":(?=[^\s}])", ": ", ar).replace("}", "} ")).strip()
        ar = re.sub(r"﴾\s*\.", "﴾", ar)
        for b1, b2 in ("()", "[]", "{}", "﴿﴾"):
            assert ar.count(b1) == ar.count(b2), f"{id_}: kurungan {b1}{b2} tidak seimbang: {ar}"
        e = {"id": id_, "arab": normalize("NFC", ar), "maksud": maksud, "rujukan": rujukan,
             "kali": KALI.get(id_, kali), "audio": (ASET / f"audio/{id_}.mp3").exists()}
        if id_ in PERINGKAT:
            e["peringkat"] = PERINGKAT[id_]
            e["kali"] = sum(n for _, n in PERINGKAT[id_])
        if id_ in PETANG_ARAB:
            e["petang"] = {"arab": tukar(e["arab"], PETANG_ARAB[id_], id_), "maksud": tukar(maksud, PETANG_MAKSUD[id_], id_)}
            assert not re.search("[Pp]agi", e["petang"]["maksud"]) or id_ == 78
        entri.append(e)
        bab.setdefault(b, []).append(id_)
    tajuk = dict(db.execute("select id,ms_title from dua_group"))
    data = {"bab": [{"id": b, "tajuk": nota(tajuk[b]), "doa": ids} for b, ids in bab.items()], "doa": entri,
            "sesi": {"pagi": [i for i in range(75, 99) if i != 97],
                     "petang": [i for i in range(75, 99) if i not in (93, 94, 95)],
                     "tidur": list(range(99, 112))}}
    print("ayat disemak dengan Tanzil:", semak_quran(entri))
    (ASET / "doa.json").write_text(json.dumps(data, ensure_ascii=False, indent=1), "utf8")


if __name__ == "__main__":
    main()
