# ASSET_CREDITS — BZONE CHESS V14.0

Dokumen ini mencatat asal-usul, format, dan status lisensi seluruh aset visual, 3D, material, audio, dan suara yang **benar-benar dibundel** di dalam APK **BZONE CHESS V14.0**.

## 1. Aset yang Dibundel di Proyek (100% Orisinal / Sistem)

| Kategori | Implementasi Aktual | Lisensi / Status | Atribusi |
| :--- | :--- | :--- | :--- |
| **Model Bidak Catur 3D (3 Keluarga Geometri)** | Mesh prosedural GLES2 di `ChessBoard3D.kt` (*Classic Staunton, Modern Cyber, Royal Imperial*) | Orisinal kode proyek (milik repository) | Tidak diperlukan |
| **Model 30 Robot AI & 9 Keluarga Desain** | Mesh prosedural GLES2 di `HdCharacterMeshes.kt` & `StageScene3D.kt` (dengan animasi kedip mata & efek melayang *Scholar*) | Orisinal kode proyek | Tidak diperlukan |
| **Model 36 Commander & 6 Arketipe Siluet** | Mesh prosedural GLES2 di `HdCharacterMeshes.kt` & `StageScene3D.kt` (dengan pose istirahat santai non-rokok untuk `SMOKE_CIGAR`/`VAPE_PUFF` serta jabat tangan 2-segmen) | Orisinal kode proyek | Tidak diperlukan |
| **48 Latar Venue 3D & Properti Meja** | Geometri prosedural GLES2 di `StageEnvironments3D.kt` (16 V12 + 14 *World/Fantasy/Sci-Fi*) & `StageIndonesiaEnvironments3D.kt` (18 *Indonesian Lifestyle & Hangout*) + `StageScene3D.kt` | Orisinal kode proyek | Tidak diperlukan |
| **Registri Aset Modular** | `BzoneAssetRegistry.kt` — mengindeks 180+ entri aset prosedural yang aktif (12 kategori: venue, skin, papan, bidak, meja, aksesori, rambut, emote, cuaca, waktu, suara) dengan pengecekan duplikasi ID & metadata lisensi | Orisinal kode proyek | Tidak diperlukan |
| **Material & Tekstur Permukaan** | Shader GLSL ES 2.0 prosedural (`uTextureMode 0–5`: *ceramic, wood, tile/panel, brushed metal, woven fabric, stone/marble*) + atlas koordinat `Canvas`/`Bitmap` di `ChessBoard3D.kt` | Orisinal kode proyek | Tidak diperlukan |
| **Audio SFX & Ambience Offline** | Sintesis PCM real-time via `android.media.AudioTrack` di `BzoneAudio.kt` (termasuk profil akustik untuk seluruh 48 venue, tanpa file `.mp3`/`.wav` eksternal) | Orisinal kode proyek | Tidak diperlukan |
| **Komentator / Voice UX** | `android.speech.tts.TextToSpeech` bawaan perangkat + `ChessPronunciationDictionary` & `personalityDialogueLine` di `CharacterSpeaker.kt` | API Sistem Android (kualitas tergantung engine TTS perangkat pengguna) | Tidak diperlukan |
| **Ikon Launcher & UI** | `app/src/main/res/drawable/ic_bzone_chess_fg.jpg` & Material Symbols (`androidx.compose.material.icons`) | Material Icons (Apache 2.0) / aset proyek | Google Material Symbols |
| **Backend Online Cup & Admin** | Firebase Authentication (Google Sign-In via Jetpack Credential Manager) & Cloud Firestore (`newagent-hjsd`, aturan keamanan teruji & ter-deploy) | Google Firebase SDK (Apache 2.0) | Google Firebase |

## 2. Status Aset Pihak Ketiga (Katalog Referensi)

**Tidak ada** model 3D (`.glb`/`.gltf`), tekstur gambar, HDRI, animasi Mixamo, maupun file rekaman audio pihak ketiga yang diunduh atau dibundel dari *Sketchfab, Poly Haven, ambientCG, Quaternius, Kenney, Smithsonian Open Access, NASA 3D Resources, Sonniss GameAudioGDC, Freesound,* maupun *OpenGameArt* ke dalam build **V14.0**.

Seluruh sumber tersebut hanya diperlakukan sebagai **referensi riset/katalog**.

## 3. Gerbang Lisensi Untuk Impor Aset Masa Depan

Sebelum memasukkan file eksternal (`.glb`, `.gltf`, `.png`, `.ogg`, `.wav`, dll.) ke proyek:
1. Verifikasi halaman aset asli, kreator, dan versi lisensi (mis. CC0, CC-BY 4.0, MIT).
2. Pastikan izin penggunaan komersial, modifikasi, dan redistribusi dalam APK.
3. Catat tautan sumber, nama kreator, tanggal unduh, dan kewajiban atribusi di file ini.
4. Uji ukuran file, resolusi tekstur, jumlah poligon, serta kompatibilitas parser pada Android.
5. Jangan memasukkan API key rahasia (Cloud TTS / Gemini TTS) ke dalam APK atau repository publik.
