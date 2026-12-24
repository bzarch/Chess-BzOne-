<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS V12.0

### *9 Keluarga Siluet Robot AI, 6 Arketipe Commander, Shader PBR-Lite 6 Material GLES2, Persona Suara TTS, Kamus Pengucapan Catur ID/EN, Cooldown Audio/Komentar & `ASSET_CREDITS.md`*

Aplikasi catur Android **offline-first** yang dibangun dengan **Kotlin**, **Jetpack Compose M3**, **OpenGL ES 2.0**, dan **Room v4** — kini dengan **9 keluarga desain Robot AI**, **6 arketipe siluet Commander**, **shader material GLES2 6 mode** (*ceramic, wood, tile/panel, brushed metal, woven fabric, stone/marble*), **kompresi sorotan agar bidak putih tidak silau**, **AO lantai**, **4 persona suara TTS**, **kamus pengucapan istilah catur Indonesia/Inggris**, **gerbang anti-spam komentar (`CommentaryGate`)**, **volume UI terpisah + cleanup `AudioTrack`**, serta **dokumentasi lisensi aset jujur di [`ASSET_CREDITS.md`](ASSET_CREDITS.md)**.

<p>
  <img src="https://img.shields.io/badge/Version-12.0-71C7E8?style=for-the-badge" alt="Version 12.0" />
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-D8B97D?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Hybrid%20AI-Firebase%20%2B%20BYOK-10B981?style=for-the-badge" alt="Firebase + BYOK" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v12.0-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v12.0%20Debug%20(25%20MB)-71C7E8?style=for-the-badge&logo=android&logoColor=10151D" alt="Download APK V12.0" />
  </a>
</p>

</div>

---

## Ringkasan Perubahan V10.1 → V12.0

- **9 Keluarga Siluet Robot AI & 6 Arketipe Commander (`ChessModels.kt`, `StageScene3D.kt`, `ChessBoard3D.kt`):**
  - Seluruh **30 `RobotSkin`** kini dipetakan ke **9 `RobotDesignFamily`** (*Tactical, Guardian, Scout, Heavy, Scholar, Futuristic, Industrial, Elegant, Experimental*) dengan modul punggung, bahu, halo, sirip, knalpot/boiler, dan node energi berbeda — bukan sekadar recolor.
  - Seluruh **36 `CommanderSkin`** dipetakan ke **6 `CommanderArchetype`** (*Tactical Officer, Imperial, Royal Elegant, Traditional Indo, Street Casual, Anime Hero*) lengkap dengan detail kerah tinggi, selendang Nusantara, syal anime, bros kerajaan, jaket santai, dan tali taktis.
- **Shader Material PBR-Lite GLES2 & Validasi Kompilasi (`ChessBoard3D.kt`, `StageEnvironments3D.kt`):**
  - `FRAGMENT_SHADER` ditingkatkan ke **6 mode material prosedural** (`0` *ceramic/resin*, `1` *wood grain*, `2` *tile/panel seam*, `3` *brushed metal streaks*, `4` *woven fabric*, `5` *stone/marble veins*) lengkap dengan **floor AO**, rim lighting lembut, dan **kompresi highlight** agar bidak putih tidak silau sementara detail bidak hitam tetap terbaca.
  - Setiap lantai pada **16 venue 3D** otomatis memakai mode material & kilau sesuai konteks + cincin kedalaman horizon halus.
  - Kompilasi & linking shader GLSL kini diverifikasi dengan `glGetShaderiv` / `glGetProgramiv` dan log error eksplisit.
- **Persona Suara TTS, Kamus Pengucapan Catur & Komentar Kontekstual (`CharacterSpeaker.kt`, `MatchScreen.kt`, `SceneStudioSheet.kt`):**
  - Menambahkan **`VoicePersona`** (*Profesional Tenang, Narator Santai, Energik Turnamen, Analitis Strategi*) dengan pengali pitch/tempo terkalibrasi.
  - **`ChessPronunciationDictionary`** menormalkan istilah & notasi catur (`O-O`, `O-O-O`, `e4`, `BZONE`, `checkmate`, `endgame`, `fork`, `draw`) agar pelafalan TTS Bahasa Indonesia & Inggris lebih natural.
  - **`CommentaryEvent`** diperluas (*`OPENING_PHASE`, `CHECK_RESOLVED`, `MATERIAL_BALANCE_CHANGED`, `ENDGAME_STARTED`, `GAME_WON`, `GAME_LOST`*) dengan **`CommentaryGate`** (cooldown per event + anti-ulang kalimat terakhir).
- **Audio Manager & Lifecycle Cleanup (`BzoneAudio.kt`, `BzoneViewModel.kt`, `SettingsScreen.kt`, `SettingsStore.kt`):**
  - Menambahkan slider **`uiVolume`** terpisah dari `sfxVolume`/`ambientVolume`, pembatasan cooldown klik cepat agar `AudioTrack` tidak bertumpuk, serta pelacakan & pembersihan **`releaseAll()`** di `BzoneViewModel.onCleared()`.
- **Transparansi Lisensi Aset ([`ASSET_CREDITS.md`](ASSET_CREDITS.md)):**
  - Mencatat dengan jujur bahwa seluruh mesh 3D, material GLSL, dan audio sintetis adalah **100% kode orisinal** tanpa file pihak ketiga belum terverifikasi.

---

## Ringkasan Perubahan V10.0 → V10.1

- **3 Keluarga Geometri Bidak Catur 3D Prosedural (`ChessBoard3D.kt`):**
  - 12 tema bidak kini terbagi ke **3 siluet mesh berbeda** (*bukan sekadar recolor*): **`CLASSIC`** (*Classic Staunton, Ivory/Ebony, Bronze Antique*), **`MODERN_CYBER`** (*Neo Glass, Cyber Holo, Emerald Glass, Arctic Ice, Crystal* — faset 6 sisi arsitektural), dan **`ROYAL_IMPERIAL`** (*Obsidian Metal, Royal Gold, Rose Gold, Obsidian Crimson* — profil lebih tinggi dengan mahkota 8 titik & surai imperial).
  - Benteng berkastil (*crenelated*), Kuda berleher lengkung & berpahat, Gajah bermitra, Ratu bermahkota, serta Raja bersalib/menara — seluruhnya **100% mesh prosedural GLES2 orisinal** tanpa aset eksternal berisiko lisensi.
- **Overhaul Kamera 3D, Gestur, Pencahayaan & Grounding (`ChessBoard3D.kt`, `HdCharacterMeshes.kt`, `StageScene3D.kt`, `StageEnvironments3D.kt`):**
  - Antrean perintah GL thread-safe, sensitivitas kamera berbasis DPI (`0.4x–2.2x`), **kunci orbit (`cameraLockOrbit`)**, **inersia fling (`VelocityTracker`) + redaman eksponensial**, perpindahan sentuhan multi-touch aman, **double-tap reset kamera**, target `lookAt` bergerak untuk close-up karakter, persistensi sudut kamera, serta **penghapusan pembajakan auto-orbit saat skakmat**.
  - Shader pencahayaan dinamis mengikuti **`TimeOfDay`** (`uKeyColor`, `uFillColor`, `uAmbientScale`, `uLightDir`), perbaikan normal skala non-seragam (`uNormInvSq`), partikel cuaca berskala kualitas (`Performance` / `Balanced` / `Ultra`), roda kursi menyentuh lantai (`y = -4.24f`), serta bayangan kontak di bawah kursi, meja, dan properti meja (*jam, cangkir, piala, lampu, bonsai*).
  - Tangkapan **Mode Foto** kini memakai `GLES20.glReadPixels` langsung dari thread GL (`CountDownLatch`).
- **Audio Ambient & Komentator TTS Offline Lebih Stabil (`BzoneAudio.kt`, `CharacterSpeaker.kt`, `SceneStudioSheet.kt`):**
  - Loop ambient dijaga generasi dengan potongan fade 250ms serta fokus/ducking **`AudioManager`** agar suara tidak bertumpuk.
  - Komentator mendukung **`CommentaryFrequency`** (`MINIMAL` / `NORMAL` / `DETAIL`), **slider volume & kecepatan suara TTS terpisah**, pembatalan ucapan usang (`AtomicInteger`), variasi kalimat ID/EN (termasuk **`PROMOTION`** & **`DEVELOPMENT`**), tombol **Tes Suara / Stop**, serta peringatan jujur bila layanan TTS perangkat tidak tersedia.
- **Mode Foto Bersih, Intro/Kamera Sinematik Sementara & Bracket Turnamen Persisten (`MatchScreen.kt`, `LocalTournamentSheet.kt`, `PlayHubScreen.kt`, `SettingsStore.kt`):**
  - Bubble dialog & panel kamera otomatis disembunyikan selama **Mode Foto**; **salaman intro** otomatis memulihkan emote & kamera setelah `2,8 dtk`; **kamera sinematik** kembali otomatis setelah `2,2 dtk`.
  - Progres **Turnamen Lokal** (*ukuran bracket, babak, daftar rival dikalahkan, status juara & laga berjalan*) kini tersimpan lokal di **DataStore**, otomatis maju saat laga selesai, serta menampilkan strip progres babak dengan warna bidak (`WHITE`/`BLACK`) dan kepribadian AI yang bervariasi untuk 15 rival.
- **Label Kualitas Grafis & Konsistensi Versi (`SettingsScreen.kt`, `HomeScreen.kt`, `SceneStudioSheet.kt`):**
  - Opsi kualitas grafis ditampilkan jelas sebagai **`Performance` / `Balanced` / `Ultra`**.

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

- **Terbaru:** [`releases/BZONE-CHESS-v12.0-debug.apk`](releases/BZONE-CHESS-v12.0-debug.apk) (`versionCode 12`, `versionName 12.0`, 25 MB)
- *Arsip rilis sebelumnya:* [`releases/BZONE-CHESS-v10.1-debug.apk`](releases/BZONE-CHESS-v10.1-debug.apk) • [`releases/BZONE-CHESS-v10.0-debug.apk`](releases/BZONE-CHESS-v10.0-debug.apk) • [`releases/BZONE-CHESS-v9.0-debug.apk`](releases/BZONE-CHESS-v9.0-debug.apk) • [`releases/BZONE-CHESS-v8.0-debug.apk`](releases/BZONE-CHESS-v8.0-debug.apk) • [`releases/BZONE-CHESS-v7.5-debug.apk`](releases/BZONE-CHESS-v7.5-debug.apk) • [`releases/BZONE-CHESS-v6.0-debug.apk`](releases/BZONE-CHESS-v6.0-debug.apk) • [`releases/BZONE-CHESS-v5.0-debug.apk`](releases/BZONE-CHESS-v5.0-debug.apk) • [`releases/BZONE-CHESS-v4.0-debug.apk`](releases/BZONE-CHESS-v4.0-debug.apk) • [`releases/BZONE-CHESS-v3.1-debug.apk`](releases/BZONE-CHESS-v3.1-debug.apk) • [`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk)

**Cara instal di Android:**
1. Unduh file `BZONE-CHESS-v12.0-debug.apk` ke perangkat Android Anda.
2. Buka file APK melalui folder Downloads / File Manager.
3. Jika diminta, izinkan **Instal aplikasi dari sumber tidak dikenal**.
4. Jalankan **BZONE CHESS** — permainan utama langsung berjalan offline tanpa akun.

> **Izin Android (`AndroidManifest.xml`):** `VIBRATE` (haptik opsional), `INTERNET` dan `ACCESS_NETWORK_STATE` (khusus fitur opsional **Hybrid Online AI Coach** via Firebase AI Logic; tidak ada server pribadi dan tidak ada akun wajib).

---

## Hasil Pengujian & Verifikasi

Pengujian dijalankan melalui `./gradlew :app:testDebugUnitTest --console=plain` — **53/53 lulus** (`0` gagal, `0` error, `0` dilewati):

- **`ChessEngineTest` (51 test):** seluruh 50 test sebelumnya + **`v12_characterFamiliesPronunciationAndCommentaryGate`** (verifikasi pemetaan seluruh 30 `RobotSkin` → `RobotDesignFamily`, seluruh 36 `CommanderSkin` → `CommanderArchetype`, 4 `VoicePersona`, normalisasi `ChessPronunciationDictionary` ID/EN, cooldown & anti-ulang `CommentaryGate`, default `uiVolume`/`voicePersona`, dan gating `GAME_WON`/`GAME_LOST`/`OPENING_PHASE`/`ENDGAME_STARTED`).
- **`ExampleRobolectricTest` (1 test)** & **`ExampleUnitTest` (1 test)**.
- **Build & Kompilasi:** `compile_applet` dan `./gradlew assembleDebug` berhasil tanpa error (`versionCode 12`, `versionName 12.0`, ukuran APK debug `25 MB` di `releases/BZONE-CHESS-v12.0-debug.apk`; seluruh APK versi sebelumnya `v1.0`–`v10.1` tetap tersimpan).

### Matriks Verifikasi Jujur (Build/Unit Test vs Perangkat Fisik)

| Area | Status di Lingkungan Ini |
| :--- | :--- |
| Mesin catur, AI, opening book, puzzle, PGN/FEN, skin enum | **Terverifikasi** (`51` unit test `ChessEngineTest` lulus) |
| Keluarga Robot/Commander, `VoicePersona`, `ChessPronunciationDictionary`, `CommentaryGate` | **Terverifikasi** (unit test lulus) |
| Kompilasi Kotlin/Compose/GLES2 & pengemasan APK debug V12.0 | **Terverifikasi** (`compile_applet` + `assembleDebug` sukses, `25 MB`) |
| Render visual 3D (9 keluarga robot, 6 arketipe commander, 6 material GLSL, floor AO) | **Belum diuji di perangkat fisik** (tidak ada emulator/ADB) |
| Sentuhan kamera (fling inertia, double-tap reset, multi-touch, lock orbit) | **Belum diuji di perangkat fisik** |
| Audio ambient, `uiVolume`, cooldown `AudioTrack`, pelafalan TTS ID/EN & `glReadPixels` Mode Foto | **Belum diuji di perangkat fisik** |
| Pengukuran FPS/RAM/baterai (`Performance`/`Balanced`/`Ultra`) & panggilan Gemini online | **Belum diuji di perangkat fisik** |

---

## Keterbatasan & Catatan Kejujuran Teknis

- **Tidak ada Emulator / ADB di lingkungan build:** Validasi interaktif grafis OpenGL ES 2.0, sentuhan kamera, audio ambient, pelafalan TTS, tangkapan `glReadPixels` Mode Foto, serta panggilan langsung **Gemini API** harus diuji langsung pada perangkat Android fisik oleh pengguna.
- **Asal Aset 3D:** Seluruh model bidak, karakter, meja, dan 16 latar venue dibuat secara **prosedural di kode GLES2** — tidak ada model 3D pihak ketiga yang dibundel sehingga tidak ada risiko lisensi/atribusi tersembunyi.
- **Keamanan API Key Pribadi (BYOK):** Jangan bagikan API key Gemini pribadi Anda kepada orang lain atau memasukkannya ke repositori publik.
- **Evaluator Neural belum dibundel:** Evaluasi lokal tetap menggunakan **BZONE Classical Evaluator V7.5–V10.1** (belum ada bobot model neural yang dibundel).
- **Skala Rating AI Internal:** Angka rating pada `BzoneAiLevel` adalah skala internal BZONE, bukan rating FIDE resmi.
- **APK Debug vs Release:** APK yang disertakan adalah build `debug` (menggunakan `debug.keystore`). Build `release` memerlukan keystore eksternal (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) serta konfigurasi reCAPTCHA App Check rilis pada Firebase.

---

## Build & Test Dari Source

```bash
# Jalankan seluruh Unit & Robolectric Tests (53 test)
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build Release APK (membutuhkan env var KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew assembleRelease
```

**Spesifikasi:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr` • `versionCode: 12` • `versionName: 12.0`

---

<div align="center">
  BZONE CHESS V12.0 — Dibangun untuk catur offline-first, 3D prosedural beragam, audio/TTS natural & transparansi lisensi penuh.
</div>
