# Perisai Muslim Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Offline Malay Hisnul Muslim app for an elderly reader, delivered as an installable APK.
**Architecture:** A Python script builds `assets/doa.json` and audio from pinned sources. A single-activity Compose app loads it into immutable models; state lives in SharedPreferences via `Simpanan`. Audio is a small MediaPlayer wrapper; reminders use AlarmManager.
**Tech Stack:** Kotlin 2.2, Compose Material 3, AGP 8.13, minSdk 24, Robolectric for UI tests.
**Spec:** docs/superpowers/specs/2026-12-29-perisai-muslim-design.md

## Global Constraints
- All user-visible text is Bahasa Malaysia (single-language app, so strings stay beside their screens). No INTERNET permission.
- Touch targets at least 56dp; body text at least 20sp at default size; contrast at least 7:1. No icon-only buttons.
- Execution: native, in session.

## Review Focus
- Phone's own font size already at maximum: buttons must stay readable and reachable (Task 4).
- She leaves mid-count and returns: count is kept (Task 2).
- Count tapped past the target: stays at target (Task 2).
- Phone restarts or clock changes: reminders are re-armed (Task 5).
- Phone call or leaving the page during audio: playback stops (Task 3).

### Task 1: Content
**Files:** `tools/bina_kandungan.py`, `tools/sumber/*`, `app/src/main/assets/{doa.json,audio/N.mp3}`, `KandunganTest.kt`
**Produces:** `{bab:[{id,tajuk,doa:[id]}], doa:[{id,arab,maksud,rujukan,kali,audio,petang?:{arab,maksud}}], sesi:{pagi,petang,tidur}}`; narration in `arab` is wrapped in `{}`.
- [ ] Tests: 132 bab, 267 doa, ids contiguous; no blank fields; audio file exists for all except 153; `kali[92]==10`, `kali[83]==7`, `kali[104]==3`; pagi excludes 97, petang excludes 93–95; evening text contains no أصبح as opening; no "salla Allaahu", "((" or tatweel left. The script itself fails on a Quran mismatch.

### Task 2: Models and state
**Files:** `Kandungan.kt`, `Simpanan.kt`, `Kiraan.kt` + tests
**Produces:** `Sesi(kunci,tajuk,item:List<Item>)`, `Kandungan.sesi(kunci)`, `Kandungan.cari(q)`, `Simpanan` (size step 0..7, favourites, memorised, last place, daily counts, reminders).
- [ ] Tests: search by Malay title/meaning; count caps, persists, resets next day; size clamps at both ends.

### Task 3: Audio
**Files:** `Pemain.kt`. **Produces:** `main(ids, ulang)`, `henti()`, `perlahan`, observable `idSemasa`. Stops on audio-focus loss and `onStop`.

### Task 4: Screens
**Files:** `MainActivity.kt`, `ui/{Tema,Komponen,Utama,Senarai,Bacaan,Hafazan,Tetapan}.kt`, `SkrinTest.kt`
- [ ] Tests: home buttons open their pages; Zikir Pagi scrolls first to last to "Alhamdulillah, selesai"; A+ grows and A− shrinks, disabled at the ends; counter; hide/show; screenshots at normal and maximum system font.

### Task 5: Reminders
**Files:** `Peringatan.kt`, manifest receivers. **Produces:** `masaSeterusnya(kini, jam, minit)`.
- [ ] Tests: later today, already passed gives tomorrow; reboot re-arms.

### Task 6: Release
- [ ] Signed release APK, README in Malay, lint clean, permissions checked with `aapt2`.
