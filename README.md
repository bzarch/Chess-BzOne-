<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS V6.0

### *Full System Upgrade — Offline 2D & 3D Chess, Koordinat Jelas & Bahasa Catur ID/EN + BZONE AI CORE V6*

Aplikasi catur Android **100% offline** yang dibangun dengan **Kotlin**, **Jetpack Compose M3**, **OpenGL ES 2.0**, dan **Room v4** — menggabungkan permainan manusia, koordinat papan tegas (`A–H` termasuk `C`, `F`; `1–8`), **Kamus & Notasi Catur Indonesia/Inggris**, AI lokal berkarakter & varian-aware, **AI Arena**, **Training & Evolution Lab**, serta papan 2D/3D Staunton.  
Tanpa izin internet • Tanpa cloud • Tanpa API key • Tanpa akun • Tanpa iklan.

<p>
  <img src="https://img.shields.io/badge/Version-6.0-71C7E8?style=for-the-badge" alt="Version 6.0" />
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-D8B97D?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Offline-100%25%20Local-10B981?style=for-the-badge" alt="100% Offline" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v6.0-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v6.0%20Debug-71C7E8?style=for-the-badge&logo=android&logoColor=10151D" alt="Download APK V6.0" />
  </a>
</p>

</div>

---

## Ringkasan Perubahan V5.0 → V6.0

- **Koordinat Papan Jelas, Nama Bidak & Notasi Catur ID/EN (`ChessNotation.kt` & `ChessDictionarySheet.kt`):**
  - 3 gaya koordinat pada papan 2D: **Tepi Jelas (`OUTER_BOLD`)** di bingkai luar papan (`A–H`, termasuk `C` dan `F`, serta `8–1`), **Sudut Dalam (`INNER`)**, dan **Mati (`OFF`)**.
  - 4 gaya label bidak: **Mati**, **Kode (`K/Q/R/B/N/P` atau `R/M/B/G/K/P`)**, **Kode ID (`Rj/Rt/Bt/Gj/Kd/Pn`)**, dan **Nama (`Raja/Ratu/Benteng/Gajah/Kuda/Pion`)**.
  - Indikator petak terpilih di layar pertandingan (contoh: `Petak C4 • Gajah (Bishop) Putih [G]`), banner saran langkah mudah dibaca (`Gajah: C1 → F4`), serta tombol **Kamus** langsung dari layar laga dan Pengaturan.
  - Selisih material real-time (`+N`), sorotan merah/kuning bidak menggantung (*hanging pieces*), dan panah cyan langkah terbaik (*best move arrow*) di layar Analisis.
- **Peningkatan Engine AI V6 (`BzoneAiEngine.kt`, `PositionEvaluator.kt`, `TournamentEngine.kt`):**
  - Pencarian ditingkatkan dengan **Aspiration Windows**, **Null-Move Pruning**, **Late Move Reductions (LMR)**, **Check Extension**, dan **History Heuristic**.
  - **Classical Evaluator V6** kini memiliki heuristik khusus untuk varian: **Antichess**, **Atomic** (bahaya ledakan raja), **Horde**, **Racing Kings**, **King of the Hill**, **Three Check**, dan **Crazyhouse**.
  - **AI Arena:** Knockout multi-babak (termasuk *bye* otomatis untuk peserta ganjil), viewer **2D/3D**, serta **Salin PGN** dari daftar pertandingan terbaru.
  - **Ekspor/Impor Profil AI (JSON)** murni Kotlin (`AiProfileJsonCodec.kt`) tanpa dependensi `org.json` agar konsisten di Android dan pengujian JVM.
- **Pembelajaran Gaya Main, Analisis Interaktif & Audio:**
  - Kartu **Profil Gaya Main** di halaman Profil (jumlah laga, blunder/mistake, rata-rata CP loss Pembukaan/Tengah/Akhir, pembukaan favorit, dan saran Coach).
  - Analisis pasca-laga: grafik evaluasi interaktif (ketuk untuk lompat ke langkah + titik merah blunder), tombol **Lompat Blunder**, dan **Coba Ulang Posisi**.
  - Peringatan waktu menipis (`playLowTimeTick()` saat tersisa `1–10` detik) dengan warna jam kritis.
- **Polesan Light Mode & Kompatibilitas:**
  - Penyesuaian dinamis warna status bar & navigation bar saat beralih Mode Gelap / Terang (`SystemBarStyle.light/dark`).
  - Migrasi warna hardcoded pada layar `Stats`, `PlayHub`, `Home`, `Match`, `Analysis`, `AiArena`, `Settings`, `AiCharactersLeaderboard`, dan `TrainingEvolution` ke `MaterialTheme.colorScheme`.

---

## Panduan Notasi Catur Indonesia vs Inggris

| Bidak | Nama Indonesia | Kode Inggris (EN) | Kode Indonesia (ID) | Kode Singkat ID |
| :--- | :--- | :---: | :---: | :---: |
| Raja (*King*) | Raja | `K` | **`R`** | `Rj` |
| Ratu (*Queen*) | Ratu / Menteri | `Q` | `M` | `Rt` |
| Benteng (*Rook*) | Benteng | **`R`** | `B` | `Bt` |
| Gajah (*Bishop*) | Gajah / Peluncur | `B` | `G` | `Gj` |
| Kuda (*Knight*) | Kuda | `N` | `K` | `Kd` |
| Pion (*Pawn*) | Pion / Bidak | `P` | `P` | `Pn` |

> **Catatan penting kode `R`:** Dalam notasi **Inggris (EN)**, **`R` = Rook (Benteng)** dan **`K` = King (Raja)**. Dalam notasi **Indonesia (ID)**, **`R` = Raja** dan **`B` = Benteng**. Anda dapat mengganti mode notasi kapan saja di **Kamus** atau **Pengaturan**.

---

## Unduh & Instal APK

- **Terbaru:** [`releases/BZONE-CHESS-v6.0-debug.apk`](releases/BZONE-CHESS-v6.0-debug.apk) (`versionCode 6`, `versionName 6.0`, 21 MB)
- *Arsip rilis sebelumnya:* [`releases/BZONE-CHESS-v5.0-debug.apk`](releases/BZONE-CHESS-v5.0-debug.apk) • [`releases/BZONE-CHESS-v4.0-debug.apk`](releases/BZONE-CHESS-v4.0-debug.apk) • [`releases/BZONE-CHESS-v3.1-debug.apk`](releases/BZONE-CHESS-v3.1-debug.apk) • [`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk)

**Cara instal di Android:**
1. Unduh file `BZONE-CHESS-v6.0-debug.apk` ke perangkat Android Anda.
2. Buka file APK melalui folder Downloads / File Manager.
3. Jika diminta, izinkan **Instal aplikasi dari sumber tidak dikenal**.
4. Jalankan **BZONE CHESS** dan mainkan secara offline tanpa akun.

> Aplikasi hanya mendeklarasikan izin `android.permission.VIBRATE` untuk getar haptik opsional. Tidak ada izin `INTERNET` di `AndroidManifest.xml`.

---

## Hasil Pengujian & Verifikasi

Pengujian dijalankan melalui `./gradlew :app:testDebugUnitTest --console=plain` — **45/45 lulus** (`0` gagal, `0` error, `0` dilewati):

- **`ChessEngineTest` (43 test):** seluruh 36 test V5 + **7 test baru V6**:
  - `perft_kiwipete_matchesKnownCounts` (`depth 1 = 48`, `depth 2 = 2039`)
  - `perft_epAndPromotionPos5_matchesKnownCounts` (`depth 1 = 14`, `depth 2 = 191`, `depth 3 = 2812`)
  - `variantEvaluators_scoreGoalsProperly` (`KING_OF_THE_HILL`, `ANTICHESS`, `ATOMIC`, `RACING_KINGS`, `HORDE`)
  - `chessNotationFormatter_handlesEnAndIdCodesIncludingR_overlap` (kode EN vs ID, konversi SAN, deskripsi petak & bidak, selisih material)
  - `aiProfileJsonCodec_roundTripsAndRejectsInvalidJson`
  - `tournamentEngine_multiRoundKnockoutHandlesOddBye`
  - `searchWithStats_depth3EnhancedSearch_returnsLegalMove`
- **`ExampleRobolectricTest` (1 test)** & **`ExampleUnitTest` (1 test)**.
- **Build & Kompilasi:** `compile_applet` dan `./gradlew assembleDebug` berhasil tanpa error maupun warning Kotlin.

---

## Keterbatasan & Catatan Kejujuran Teknis

- **Tidak ada Emulator / ADB di lingkungan build:** Uji sentuh multi-jari 3D, FPS aktual OpenGL ES 2.0, suara real-time, serta tampilan piksel-demi-piksel di perangkat fisik belum dapat diverifikasi langsung dalam sesi ini.
- **Evaluator Neural belum dibundel:** Seluruh evaluasi aktif berjalan menggunakan **BZONE Classical Evaluator V6** (belum ada bobot model neural yang dibundel).
- **Skala Rating AI Internal:** Angka `550–1980` pada `BzoneAiLevel` adalah skala internal BZONE untuk membandingkan level lokal, bukan kalibrasi rating FIDE resmi.
- **APK Release bertanda tangan:** APK yang disertakan adalah build `debug`. Build `release` memerlukan keystore eksternal (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`).

---

## Build & Test Dari Source

```bash
# Jalankan seluruh Unit & Robolectric Tests (45 test)
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build Release APK (membutuhkan env var KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew assembleRelease
```

**Spesifikasi:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr`

---

<div align="center">
  BZONE CHESS V6.0 — Dibangun untuk strategi catur & riset AI 100% offline.
</div>
