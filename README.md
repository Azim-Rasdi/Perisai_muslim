# Perisai Muslim

Aplikasi Android dalam Bahasa Malaysia untuk membaca, mendengar dan menghafal doa serta zikir *Hisnul Muslim*. Direka untuk warga emas: tulisan besar, butang berlabel, dan setiap bab ditatal terus dari awal hingga akhir.

- 132 bab, 267 doa: teks Arab, maksud, sumber dan rakaman bacaan
- Zikir Pagi, Zikir Petang, Sebelum Tidur, Semua Doa (dengan carian), Doa Kegemaran, Sambung Bacaan
- Butang A− dan A+ sentiasa kelihatan semasa membaca
- Pembilang zikir, Latih Hafazan dan peringatan harian
- Mod cerah dan mod gelap
- Semakan versi baharu sekali sehari, dengan pautan muat turun
- Membaca dan mendengar tanpa internet; tiada iklan atau akaun

## Bina

Perlu JDK 17 ke atas, Android SDK 36 dan Gradle 8.13 ke atas.

```
python3 tools/bina_kandungan.py     # jana semula doa.json daripada tools/sumber
gradle :app:testDebugUnitTest       # ujian; gambar skrin di app/build/gambar
gradle :app:assembleRelease
```

Untuk menandatangani APK, letakkan `kunci.properties` (`fail`, `alias`, `laluan`) di akar projek. Fail kunci tidak disimpan di sini. Kemas kini hanya boleh dipasang di atas versi lama jika menggunakan kunci yang sama.

### Bina di GitHub

Setiap *push* menguji dan membina APK. Buka tab **Actions**, pilih binaan terkini, dan muat turun APK di bahagian **Artifacts** (disimpan 90 hari). Rahsia repositori `KUNCI` ialah zip yang mengandungi `perisai.jks` dan `kunci.properties`, dalam bentuk base64. Tanpanya, APK dinamakan `UJIAN-SAHAJA` dan tidak boleh mengemas kini aplikasi yang sudah dipasang.

### Terbitkan versi baharu

Aplikasi menyemak keluaran (*release*) terkini di repositori ini (`REPO` dalam `Kemaskini.kt`). Repositori mesti awam supaya telefon boleh menyemak tanpa akaun.

1. Naikkan `versionCode` dan `versionName` dalam `app/build.gradle.kts` dan gabungkan ke `main`.
2. Buat *release* baharu dengan tag `v` dan nombor versi, contohnya `v1.3`. GitHub membina, menandatangani dan melampirkan APK sendiri dalam beberapa minit.

Jika APK tidak dilampirkan, buka **Actions** → **Bina APK** → **Run workflow** dan isi tag itu.

Jangan sekali-kali lampirkan fail kunci atau letakkannya di dalam repositori.

## Sumber

| Bahan | Sumber |
|---|---|
| Kitab asal | *Hisnul Muslim*, Sa'id bin Ali bin Wahf Al-Qahtani |
| Terjemahan | *Perisai Muslim*, Abdul Basit bin Abdul Rahman (wakaf lillahi ta'ala); data digital [adiman-dev/hisnul-muslim](https://github.com/adiman-dev/hisnul-muslim) |
| Teks Arab dan rakaman | [rn0x/Adhkar-json](https://github.com/rn0x/Adhkar-json), bacaan Hamad Ad-Duraihim |
| Semakan ayat Al-Quran | [Tanzil](https://tanzil.net) |
| Fon | Scheherazade New dan Andika (SIL, lesen OFL, lihat `lesen/`) |

Semua pembetulan pada teks sumber disenaraikan dalam `tools/bina_kandungan.py`. Rakaman tidak disertakan dengan lesen yang jelas: sahkan kebenaran sebelum menerbitkan aplikasi ini kepada umum.
