<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS V10.0

### *16 Latar 3D (Indo & Anime), Cuaca & Waktu Hari, 36 Commander & 30 Robot AI, Aksesori & Rambut, 16 Gaya/Emote, Properti Tongkrongan, Audio Ambient Offline, Komentator, Mode Foto & Turnamen Lokal*

Aplikasi catur Android **offline-first** yang dibangun dengan **Kotlin**, **Jetpack Compose M3**, **OpenGL ES 2.0**, dan **Room v4** — kini dilengkapi **16 latar venue 3D** (*Warkop Indo, Pos Ronda, Candi Stupa, Kota Anime, Kuil Sakura, Istana Isekai, Tongkrongan, dll.*), **cuaca & waktu hari dinamis**, **66 skin karakter** (**36 Commander + 30 Robot AI**) termasuk karakter khas **Indonesia & Anime Jepang**, **8 aksesori & 5 gaya rambut**, **16 pose/emote**, **properti tongkrongan**, **audio ambient & suara bidak berbasis material**, **komentator offline (Formal / Santai Indo)**, **Mode Foto zero-permission**, serta **Turnamen Lokal 4/8/16 pemain**.

<p>
  <img src="https://img.shields.io/badge/Version-10.0-71C7E8?style=for-the-badge" alt="Version 10.0" />
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-D8B97D?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Hybrid%20AI-Firebase%20%2B%20BYOK-10B981?style=for-the-badge" alt="Firebase + BYOK" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v10.0-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v10.0%20Debug%20(25%20MB)-71C7E8?style=for-the-badge&logo=android&logoColor=10151D" alt="Download APK V10.0" />
  </a>
</p>

</div>

---

## Ringkasan Perubahan V9.0 → V10.0

- **Karakter Khas Indonesia & Anime Jepang + Aksesori & Rambut (`ChessModels.kt`, `BoardThemes.kt`, `StageScene3D.kt`):**
  - **`RobotSkin`: 20 → 30** (+5 Indo/Nusantara: *Garuda Mecha, Wayang Gold, Barong Cyber, Warkop Bot, Komodo Armor*; +5 Anime/Mecha: *Unit 01, RX Putih, Shinobi Droid, Kitsune Mecha, Awan Merah*).
  - **`CommanderSkin`: 20 → 36** (+8 Indo: *Sultan Batik, Pejuang Merah Putih, Pendekar Silat, Kang Warkop, Abang Ojol, Putri Kebaya, Gadis Batik, Juragan Kopi*; +8 Anime: *Shinobi Oranye, Pemburu Bayangan, Penyihir Mata Biru, Kapten Topi Jerami, Kapten Haori, Miko Kuil, Idol Sailor, Gadis Kitsune*).
  - **`CharacterAccessory` (8 mix-and-match):** *Polos, Peci Hitam, Blangkon Jawa, Headset Gaming, Kacamata Hitam, Topi Jerami, Topeng Kitsune, Topi Santai*.
  - **`HairStyle` (5):** *Bawaan, Spiky Anime, Panjang Lurus, Kuncir Dua, Sanggul/Cepol*.
- **16 Latar Venue 3D, Waktu Hari & Cuaca (`StageEnvironments3D.kt`, `ChessBoard3D.kt`):**
  - **`StageEnvironment`: 10 → 16** (+6 baru: *Warkop Indo, Pos Ronda, Candi Stupa, Kota Anime, Kuil Sakura, Istana Isekai*).
  - **`TimeOfDay` (4):** *Ikut Latar, Pagi Cerah, Sore Senja, Malam* lengkap dengan matahari/bulan 3D.
  - **`WeatherMode` (5):** *Cerah, Hujan Petir, Angin Sakura, Salju, Kunang-kunang*.
  - Animasi lengan meraih saat melangkah (`moveReach`) & ekspresi kaget saat skak (`isShocked`).
- **16 Pose/Emote & Properti Tongkrongan (`StageScene3D.kt`, `SceneStudioSheet.kt`):**
  - **`CharacterEmote`: 9 → 16** (+7 baru: *Ngevape, Ngemil Gorengan, Main HP, Gaya Cool, Pose Anime, Tepuk Tangan, Tepok Jidat*).
  - **4 hiasan meja baru:** *Piring Gorengan, Gelas Es Teh Manis, Asbak Meja, Kipas Angin Mini*.
- **Audio Ambient Offline, Suara Material Bidak & Komentator (`BzoneAudio.kt`, `CharacterSpeaker.kt`, `MatchScreen.kt`):**
  - Ambient suara venue/cuaca sintetis offline (hujan, ombak pantai, keramaian warkop/turnamen) & tepuk tangan saat skakmat.
  - Suara langkah/tangkapan/rokade menyesuaikan material bidak (*Kayu, Marmer/Ivory, Kaca, Metal*).
  - **`CommentatorStyle`:** *Mati, Formal Turnamen, Santai Indo* + **salaman intro otomatis** & **kamera sinematik**.
- **Mode Foto & Turnamen Lokal Offline (`MatchScreen.kt`, `LocalTournamentSheet.kt`, `PlayHubScreen.kt`):**
  - **Mode Foto:** menyembunyikan seluruh UI pertandingan dan menyimpan tangkapan OpenGL 3D ke `Pictures/BZONE_CHESS` melalui `MediaStore` (zero-permission di Android 10+).
  - **Turnamen Lokal 4 / 8 / 16 Pemain:** lawan rival AI Indo & Anime berurutan hingga Final dengan pencatat koleksi trofi (`trophiesWon`) tersimpan lokal di DataStore.

---

## Ringkasan Perubahan V8.0 → V9.0

- **True Edge-to-Edge Cutout Fullscreen & Perbaikan Orientasi/Scroll (`MainActivity.kt`, `MatchScreen.kt`, `LiquidGlassComponents.kt`, `HomeScreen.kt`):**
  - Mode layar penuh kini memakai `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` / `SHORT_EDGES`, menyembunyikan `systemBars() + displayCutout()`, serta menghilangkan padding/sudut membulat papan sehingga area 3D menutup penuh hingga pinggir layar dengan floating pill bar.
  - Orientasi layar **dikunci bawaan ke `PORTRAIT`** (tidak otomatis berputar kecuali pengguna memilih `Otomatis`).
  - Memperbaiki scroll di seluruh `GlassModal`, `GlassBottomSheet`, panel kamera 3D, `HomeScreen` landscape 2 kolom, dan `MatchScreen` pada layar pendek.
- **10 Latar Suasana / Venue 3D (`StageEnvironments3D.kt`):**
  - Pilihan **Turnamen**, **Tongkrongan** (lampu gantung hangat, gerobak kopi, pagar kayu), **Ruang Rumah** (jendela, gorden, rak buku, lukisan, karpet), **Kedai Kopi**, **Taman Kota**, **Pantai Senja**, **Rooftop Malam**, **Cyber Arena**, **Dojo Jepang** (torii & sakura), dan **Istana Emas**.
  - Warna langit OpenGL ES (`glClearColor`) dan lantai otomatis menyesuaikan masing-masing venue.
- **Model Karakter HD Laki-Laki & Perempuan + 82 Skin (`StageScene3D.kt`, `HdCharacterMeshes.kt`, `BoardThemes.kt`, `SkinPickerSheet.kt`):**
  - Resolusi mesh ditingkatkan (*high-detail spheres, capsules, cylinders, cones, tori, trophy cup*) agar karakter halus & tidak kaku.
  - Pilihan gender **`Laki-Laki` / `Perempuan`** untuk **Commander** maupun **Robot AI** dengan siluet berbeda (rambut panjang/ponytail, rok lipit, tiara, pinggang ramping vs bahu bidang, topi perwira, crest mecha).
  - Total **82 skin unik**: **18** papan + **12** bidak + **12** meja 3D + **20** Robot AI + **20** Commander.
- **9 Aksi/Emote + Salaman Tangan, 8 Hiasan Meja, Penonton Anomali & Suara TTS (`SceneStudioSheet.kt`, `CharacterSpeaker.kt`):**
  - 9 emote untuk Commander & Robot AI: *Santai, Berpikir, Ngopi, Asap/Cerutu, Ngeteh, Sapa, **Salaman Tangan**, Selebrasi, Ketuk Meja*.
  - Tombol **Salaman Tangan** membuat keduanya condong ke depan & berjabat tangan di tengah meja dengan efek cincin emas berdenyut dan kamera samping otomatis.
  - **8 toggle hiasan meja:** Jam Catur, Lampu Studio, Kopi & Uap, Piala Emas, Tanaman Bonsai, Buku/Skor, Baki Bidak Mati, dan Panggung/Cincin Arena.
  - **Penonton Turnamen & Anomali:** `Kosong / Turnamen (Laki-laki & Perempuan) / Anomali / VIP Penuh` (0–24 penonton) + konfeti saat skakmat.
  - **Suara Karakter (TTS Offline):** pitch menyesuaikan gender (`Laki-Laki` / `Perempuan`), teks kustom tersimpan lokal di DataStore, bubble dialog di layar `Match`, dan komentar otomatis saat skak/skakmat.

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

- **Terbaru:** [`releases/BZONE-CHESS-v10.0-debug.apk`](releases/BZONE-CHESS-v10.0-debug.apk) (`versionCode 10`, `versionName 10.0`, 25 MB)
- *Arsip rilis sebelumnya:* [`releases/BZONE-CHESS-v9.0-debug.apk`](releases/BZONE-CHESS-v9.0-debug.apk) • [`releases/BZONE-CHESS-v8.0-debug.apk`](releases/BZONE-CHESS-v8.0-debug.apk) • [`releases/BZONE-CHESS-v7.5-debug.apk`](releases/BZONE-CHESS-v7.5-debug.apk) • [`releases/BZONE-CHESS-v6.0-debug.apk`](releases/BZONE-CHESS-v6.0-debug.apk) • [`releases/BZONE-CHESS-v5.0-debug.apk`](releases/BZONE-CHESS-v5.0-debug.apk) • [`releases/BZONE-CHESS-v4.0-debug.apk`](releases/BZONE-CHESS-v4.0-debug.apk) • [`releases/BZONE-CHESS-v3.1-debug.apk`](releases/BZONE-CHESS-v3.1-debug.apk) • [`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk)

**Cara instal di Android:**
1. Unduh file `BZONE-CHESS-v10.0-debug.apk` ke perangkat Android Anda.
2. Buka file APK melalui folder Downloads / File Manager.
3. Jika diminta, izinkan **Instal aplikasi dari sumber tidak dikenal**.
4. Jalankan **BZONE CHESS** — permainan utama langsung berjalan offline tanpa akun.

> **Izin Android (`AndroidManifest.xml`):** `VIBRATE` (haptik opsional), `INTERNET` dan `ACCESS_NETWORK_STATE` (khusus fitur opsional **Hybrid Online AI Coach** via Firebase AI Logic; tidak ada server pribadi dan tidak ada akun wajib).

---

## Hasil Pengujian & Verifikasi

Pengujian dijalankan melalui `./gradlew :app:testDebugUnitTest --console=plain` — **50/50 lulus** (`0` gagal, `0` error, `0` dilewati):

- **`ChessEngineTest` (48 test):** seluruh test sebelumnya + pembaruan V10.0 **`allBoardAndPieceSkins_resolveCleanly`** (18 papan, 12 bidak, 12 meja, 30 robot AI, 36 Commander, 16 latar suasana 3D, 2 gender, 16 emote termasuk `HANDSHAKE`, 8 aksesori, 5 gaya rambut, 4 waktu hari, 5 cuaca, 3 gaya komentator, 4 mode penonton) & **`screenOrientationMode_fromId_resolvesExpectedValues`** (verifikasi `fromId`, warna langit `TimeOfDay`, dan generator komentar offline).
- **`ExampleRobolectricTest` (1 test)** & **`ExampleUnitTest` (1 test)**.
- **Build & Kompilasi:** `compile_applet` dan `./gradlew assembleDebug` berhasil tanpa error (`versionCode 10`, `versionName 10.0`, ukuran APK debug `25 MB` di `releases/BZONE-CHESS-v10.0-debug.apk`; seluruh APK versi sebelumnya `v1.0`–`v9.0` tetap tersimpan).

---

## Keterbatasan & Catatan Kejujuran Teknis

- **Tidak ada Emulator / ADB di lingkungan build:** Visual 3D karakter Indo/Anime, aksesori & gaya rambut, animasi gerak lengan & ekspresi skak, 16 latar venue 3D, partikel cuaca & waktu hari, audio ambient offline & suara bidak material, komentator TTS, penyimpanan PNG Mode Foto, serta panggilan langsung **Gemini API** belum dapat diuji secara interaktif di perangkat fisik selama sesi ini.
- **Keamanan API Key Pribadi (BYOK):** Jangan bagikan API key Gemini pribadi Anda kepada orang lain atau memasukkannya ke repositori publik.
- **Evaluator Neural belum dibundel:** Evaluasi lokal tetap menggunakan **BZONE Classical Evaluator V7.5–V10.0** (belum ada bobot model neural yang dibundel).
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

**Spesifikasi:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr` • `versionCode: 10` • `versionName: 10.0`

---

<div align="center">
  BZONE CHESS V10.0 — Dibangun untuk catur offline-first, panggung 3D realistis Indo & Anime, cuaca dinamis & turnamen lokal.
</div>
