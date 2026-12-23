<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS V8.0

### *Layar Penuh & Portrait/Landscape, Meja & Robot AI 3D Realistis, 46 Pilihan Skin, dan Custom Gemini API Key (BYOK)*

Aplikasi catur Android **offline-first** yang dibangun dengan **Kotlin**, **Jetpack Compose M3**, **OpenGL ES 2.0**, dan **Room v4** — kini dilengkapi **mode layar penuh immersive**, **rotasi Portrait / Landscape / Auto**, **meja catur 3D realistis**, **lawan robot AI 3D duduk animatif**, **46 total skin** (18 papan, 12 bidak, 8 meja, 8 robot), serta **API Key Gemini pribadi (BYOK)** dengan tutorial langkah-demi-langkah di Pengaturan (tetap fallback otomatis ke **Firebase AI Logic** bila kosong).

<p>
  <img src="https://img.shields.io/badge/Version-8.0-71C7E8?style=for-the-badge" alt="Version 8.0" />
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-D8B97D?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Hybrid%20AI-Firebase%20%2B%20BYOK-10B981?style=for-the-badge" alt="Firebase + BYOK" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v8.0-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v8.0%20Debug-71C7E8?style=for-the-badge&logo=android&logoColor=10151D" alt="Download APK V8.0" />
  </a>
</p>

</div>

---

## Ringkasan Perubahan V7.5 → V8.0

- **Mode Layar Penuh (Immersive) & Orientasi Portrait / Landscape (`MainActivity.kt`, `MatchScreen.kt`, `SettingsScreen.kt`):**
  - Toggle **Mode Layar Penuh** yang menyembunyikan status bar dan navigation bar sistem (`WindowInsetsControllerCompat`).
  - Pilihan orientasi **Otomatis / Potret / Lanskap** di Pengaturan dan tombol siklus cepat langsung di header pertandingan.
  - Tata letak **2 kolom berdampingan** otomatis aktif saat HP berada dalam mode Landscape.
- **Meja Catur 3D Realistis & Lawan Robot AI Duduk (`ChessBoard3D.kt`):**
  - Meja kayu/marmer/slate 3D lengkap dengan bingkai kuningan, kaki/pedestal, lantai studio, **jam catur ganda** dengan LED giliran, **baki felt bidak tertangkap**, dan **cangkir kopi**.
  - **Robot AI 3D** duduk di kursi tinggi di seberang papan (animasi napas, kepala memindai papan, mencondong & menyalakan visor saat berpikir, merayakan skakmat; otomatis disembunyikan saat 1v1 lokal).
  - Tombol kamera **"Lihat AI"** dan toggle cepat **"Meja & AI"** pada panel kontrol 3D.
- **Ekspansi 46 Skin Terbuka (`BoardThemes.kt`, `SkinPickerSheet.kt`, `SettingsScreen.kt`):**
  - **`BoardTheme`: 10 → 18** tema papan.
  - **`PieceTheme`: 6 → 12** gaya bidak.
  - **`TableTheme`: 8** skin meja 3D baru (`WALNUT_CLUB`, `OAK_CAFE`, `MARBLE_LOUNGE`, `MAHOGANY_STUDY`, `CYBER_DESK`, `BAMBOO_TATAMI`, `SLATE_ARENA`, `CREAM_STUDIO`).
  - **`RobotSkin`: 8** skin robot AI 3D baru (`CHROME_TITAN`, `CYBER_CYAN`, `GOLD_GRANDMASTER`, `OBSIDIAN_STEALTH`, `CRIMSON_MECHA`, `SAKURA_ANDROID`, `EMERALD_SENTINEL`, `RETRO_BRONZE`).
- **API Key Gemini Sendiri (BYOK) + Tutorial (`GeminiChessCoach.kt`, `GeminiKeyTutorialSheet.kt`, `SettingsScreen.kt`):**
  - Pengguna dapat memasukkan, menyembunyikan/menampilkan, memilih model (`gemini-2.5-flash`, `gemini-2.5-pro`, `gemini-2.0-flash`, atau kustom), menyimpan, **menguji koneksi secara langsung**, atau mereset API key Gemini pribadi di Pengaturan.
  - **Privasi:** API key disimpan **lokal hanya di perangkat pengguna** (DataStore privat aplikasi), tidak pernah di-hardcode di APK atau `.env.example`. Jika dikosongkan, aplikasi otomatis kembali memakai **Firebase AI Logic** bawaan.
  - Dilengkapi **Tutorial Cara Setting** langkah-demi-langkah dengan tautan ke `aistudio.google.com/apikey`.

---

## Ringkasan Perubahan V6.0 → V7.5

- **Hybrid Online AI Coach — Tanpa Server & Tanpa API Key (`GeminiChessCoach.kt`, `AppCheckInit.kt`):**
  - Mesin lokal `BzoneAiEngine` menghitung langkah terbaik, evaluasi centipawn, dan **Multi-PV Top 3**.
  - **Gemini** melalui **Firebase AI Logic (`Firebase.ai` + App Check)** menjelaskan alasan taktik, blunder, rencana posisi, serta menjawab pertanyaan bebas secara **streaming**.
  - Model utama **`gemini-4-hydrogen`** (`ThinkingLevel.LOW`) dengan failover otomatis ke **`gemini-3.5-flash-lite`** (`ThinkingLevel.MINIMAL`).
  - Tersedia di layar **Analisis** dan tombol **"Tanya AI"** pada banner petunjuk di layar **Match**, lengkap dengan pesan error jujur + tombol coba ulang saat offline atau layanan gagal.
  - Dapat dimatikan kapan saja lewat pengaturan (`onlineCoachEnabled`) tanpa mengganggu permainan offline.
- **Upgrade Engine AI V7.5 (`BzoneAiEngine.kt`, `PositionEvaluator.kt`, `OpeningBook.kt`):**
  - **History Aging**, **Reverse Futility Pruning (RFP)**, dan **Quiescence Delta Pruning** untuk pencarian lebih tajam.
  - Skor **Akurasi (`accuracyPercent`)** pada ringkasan analisis pasca-laga (dikalibrasi dengan `0` cp loss = `100%`).
  - **Endgame Mop-Up** untuk posisi `KRvK`, `KQvK`, dan `KPvK`.
  - Heuristik evaluator khusus untuk **4 mode original BZONE** (`FOG_OF_WAR`, `MYSTERY_CHESS`, `EVOLUTION_CHESS`, `BZONE_POWER`).
  - **Opening Book diperluas 8 → 18 jalur ECO** (dilengkapi validasi posisi awal agar tidak salah mengembalikan langkah pembukaan dari FEN tengah/akhir laga).
- **Upgrade Papan 3D Realistis (`ChessBoard3D.kt` — OpenGL ES 2.0 `TextureView`):**
  - **Atlas koordinat 3D (`A–H` termasuk `C`/`F`, dan `1–8`)** langsung terukir jelas pada bingkai kayu papan.
  - **Cincin skak berdenyut**, **panah 3D langkah terbaik/petunjuk (`hintMove`)**, dan **sorotan petak ancaman (`threatSquares`)**.
  - **Animasi lompatan parabola Kuda**, bayangan ganda lembut (kualitas *HIGH*), serta latar belakang studio adaptif untuk **Light Mode**.
- **Upgrade 1v1 Offline & Mode Meja (`PlayHubScreen.kt`, `MatchScreen.kt`, `BzoneViewModel.kt`):**
  - Opsi **Lawan AI vs 1v1 Offline** tersedia di seluruh mode kecuali `AI_VS_AI`, `BOSS_RUSH`, `SURVIVAL`, dan `CUSTOM_ARENA`.
  - **Mode Meja (Tabletop 180°)** yang memutar panel pemain atas `180°` untuk bermain berhadapan di satu HP/tablet.
  - Dukungan **nama kustom Pemain 1 & Pemain 2** (tampil di layar pertandingan dan ekspor PGN).
- **Koordinat, Coordinate Trainer & Konten Diperluas:**
  - Notasi & label bidak ID/EN konsisten di `PuzzleScreen`, `OpeningTrainerScreen`, dan `CustomArenaScreen`.
  - **Mini-game Coordinate Trainer (`CoordinateTrainerScreen.kt`)**: kuis 30/60 detik menebak petak (`C4`, `F6`, dll.) dan nama bidak ID/EN lengkap dengan skor tertinggi lokal.
  - **Multi-PV Top 3** dan lencana **Akurasi %** di layar **Analisis**.
  - **`PuzzleCatalog`: 19 → 31 puzzle** dan **`AcademyCatalog`: 6 → 10 pelajaran**.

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

> **Catatan kode `R`:** Pada notasi **EN**, **`R` = Rook (Benteng)** dan **`K` = King (Raja)**. Pada notasi **ID**, **`R` = Raja** dan **`B` = Benteng**. Mode notasi dapat diganti kapan saja di **Kamus** atau **Pengaturan**.

---

## Unduh & Instal APK

- **Terbaru:** [`releases/BZONE-CHESS-v8.0-debug.apk`](releases/BZONE-CHESS-v8.0-debug.apk) (`versionCode 8`, `versionName 8.0`, 24 MB)
- *Arsip rilis sebelumnya:* [`releases/BZONE-CHESS-v7.5-debug.apk`](releases/BZONE-CHESS-v7.5-debug.apk) • [`releases/BZONE-CHESS-v6.0-debug.apk`](releases/BZONE-CHESS-v6.0-debug.apk) • [`releases/BZONE-CHESS-v5.0-debug.apk`](releases/BZONE-CHESS-v5.0-debug.apk) • [`releases/BZONE-CHESS-v4.0-debug.apk`](releases/BZONE-CHESS-v4.0-debug.apk) • [`releases/BZONE-CHESS-v3.1-debug.apk`](releases/BZONE-CHESS-v3.1-debug.apk) • [`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk)

**Cara instal di Android:**
1. Unduh file `BZONE-CHESS-v8.0-debug.apk` ke perangkat Android Anda.
2. Buka file APK melalui folder Downloads / File Manager.
3. Jika diminta, izinkan **Instal aplikasi dari sumber tidak dikenal**.
4. Jalankan **BZONE CHESS** — permainan utama langsung berjalan offline tanpa akun.

> **Izin Android (`AndroidManifest.xml`):** `VIBRATE` (haptik opsional), `INTERNET` dan `ACCESS_NETWORK_STATE` (khusus fitur opsional **Hybrid Online AI Coach** via Firebase AI Logic; tidak ada server pribadi dan tidak ada akun wajib).

---

## Hasil Pengujian & Verifikasi

Pengujian dijalankan melalui `./gradlew :app:testDebugUnitTest --console=plain` — **50/50 lulus** (`0` gagal, `0` error, `0` dilewati):

- **`ChessEngineTest` (48 test):** seluruh test V7.5 + pembaruan **`allBoardAndPieceSkins_resolveCleanly`** (memverifikasi 18 papan, 12 bidak, 8 meja, 8 robot AI) & **`screenOrientationMode_fromId_resolvesExpectedValues`**.
- **`ExampleRobolectricTest` (1 test)** & **`ExampleUnitTest` (1 test)**.
- **Perbaikan bug nyata yang tertangkap pengujian V7.5:**
  - `OpeningBook.findBookMoveUci`: kini memastikan posisi awal standar saat `history` kosong agar tidak salah mengembalikan langkah pembukaan pada posisi FEN tengah/akhir laga.
  - `PuzzleCatalog` (`puz_m1_05`): memperbaiki FEN agar Raja Putih di `g6` tidak berada dalam posisi skak ilegal.
  - `BzoneAiEngine.summarizeAnalysis`: menggunakan pembulatan `(rawAcc + 0.5).toInt()` sehingga rata-rata cp loss `0` menghasilkan akurasi `100%` (bukan `99%`).
- **Build & Kompilasi:** `compile_applet` dan `./gradlew assembleDebug` berhasil tanpa error (`versionCode 8`, `versionName 8.0`).

---

## Keterbatasan & Catatan Kejujuran Teknis

- **Tidak ada Emulator / ADB di lingkungan build:** Visual 3D meja realistis & robot AI duduk, mode layar penuh immersive, perpindahan orientasi Portrait/Landscape, suara real-time, serta panggilan langsung **Gemini API (Firebase AI Logic maupun Custom API Key BYOK)** belum dapat diuji secara interaktif di perangkat fisik selama sesi ini.
- **Keamanan API Key Pribadi (BYOK):** Jangan bagikan API key Gemini pribadi Anda kepada orang lain atau memasukkannya ke repositori publik.
- **Evaluator Neural belum dibundel:** Evaluasi lokal tetap menggunakan **BZONE Classical Evaluator V7.5/V8.0** (belum ada bobot model neural yang dibundel).
- **Skala Rating AI Internal:** Angka rating pada `BzoneAiLevel` adalah skala internal BZONE, bukan rating FIDE resmi.
- **APK Debug vs Release:** APK yang disertakan adalah build `debug` (menggunakan `debug.keystore`). Build `release` memerlukan keystore eksternal (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) serta konfigurasi reCAPTCHA App Check rilis pada Firebase.

---

## Build & Test Dari Source

```bash
# Jalankan seluruh Unit & Robolectric Tests (50 test)
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build Release APK (membutuhkan env var KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew assembleRelease
```

**Spesifikasi:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr` • `versionCode: 8` • `versionName: 8.0`

---

<div align="center">
  BZONE CHESS V8.0 — Dibangun untuk catur offline-first, panggung 3D realistis & pelatih AI hibrida.
</div>
