# Perisai Muslim: design (approved in chat, 29 Dec 2026)

**Intent.** An Android app, entirely in Bahasa Malaysia, so the owner's elderly mother can learn and practise the du'a of *Hisnul Muslim* on her own phone, without help. She reads Arabic comfortably.

**Goals**
- All 132 chapters / 267 entries: Arabic, Malay meaning, reference, recitation.
- Home: *Zikir Pagi*, *Zikir Petang*, *Sebelum Tidur*, *Semua Doa*, then *Doa Kegemaran*, *Sambung Bacaan*, *Latih Hafazan*, *Tetapan*.
- **Every chapter is one continuous scroll, first du'a to last.** No per-du'a paging in reading.
- **A− / A+ buttons always visible while reading and practising**; size is remembered.
- *Dengar* per du'a, *Dengar Semua* per chapter (follows along by scrolling), normal or slow.
- Large tap counter for repeated zikir; vibrates when complete; count survives leaving the page, resets daily.
- Hafazan: listen, hide the text, recall, then *Sudah hafal* or *Ulang lagi*. No scores, no timers.
- Optional reminders: morning, evening, bedtime.
- Offline; no ads, login, analytics or INTERNET permission.

**Non-goals:** rumi (owner declined), Play Store release, prayer times, accounts.

**Anti-goals:** hidden gestures, icon-only buttons, small text, altered or invented religious text.

**Approaches.** (1) Native Kotlin/Compose: best text scaling, reminders and offline audio. **Chosen.** (2) Web app in a wrapper: weaker reminders and audio. (3) Flutter: bigger toolchain, no benefit for one platform.

**Content rules**
- Meaning: *Perisai Muslim*, tr. Abdul Basit bin Abdul Rahman (IslamHouse). Its copyright page permits reproduction without additions, deletions or changes, so wording is kept; only scan/typing slips are corrected, each listed in `tools/bina_kandungan.py`.
- Surah meanings missing from the database are transcribed from the same book.
- Arabic: the full text that matches the recordings; Quran passages are checked against Tanzil at build time.
- Entry 92: count is 10 (both Arabic sources), not the database's "Seratus kali".
- Evening: entries 77, 78, 80, 81, 89, 90 show the evening wording given in the book's footnotes, with the meaning adapted (pagi → petang, hari → malam) and a note that the recording has the morning wording. Morning-only: 93, 94, 95. Evening-only: 97.
- Entry 153 has no recording, so it shows no *Dengar* button.
