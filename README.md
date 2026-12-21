<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS V3.1 — GRANDMASTER

### *Offline Strategy Arena*

A **100% offline** Android chess app built with **Kotlin**, **Jetpack Compose**, **OpenGL ES 2.0**, and a warm matte Grandmaster studio interface with restrained **Liquid Glass** accents.  
No internet permission • No cloud • No API keys • No accounts • No ads.

<p>
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-D8C39B?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Offline-100%25%20Local-10B981?style=for-the-badge" alt="100% Offline" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v3.1-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v3.1%20Debug%20(20%20MB)-D8C39B?style=for-the-badge&logo=android&logoColor=171715" alt="Download APK" />
  </a>
</p>

</div>

---

## ✨ What's New in V3.1 — Grandmaster

- **Studio Art Direction:** Matte obsidian & espresso palette (`#171715`, `#24231F`, `#302E28`) paired with warm ivory (`#F3EBDD`), muted stone (`#B9B4AA`), and champagne brass (`#D8C39B`), with subtle Liquid Glass reserved for the 4-tab bottom dock (`Home`, `Mode`, `Puzzle`, `Profil`), sheets, modals, and camera controls.
- **Zobrist Transposition Table AI:** Deterministic 64-bit Zobrist hashing (`EXACT`, `LOWER`, `UPPER` bounds) persisted across moves for faster, stronger offline search, plus a **Live Evaluation Bar** (toggleable in Settings) and end-of-match summary analysis.
- **Refined 3D Visuals & Wooden Audio:** Smooth lerped camera transitions (reset / top-down), capture burst champagne ring FX, legal capture target rings, brass coordinate inlay ticks, sculpted **Knight** & **Queen** silhouettes, and percussive wooden PCM move/capture/castle/tap SFX.
- **Gameplay Upgrades:** **Premove queue** while the AI thinks, **Resign** (with confirmation dialog), **Offer Draw**, and an **adaptive two-column tablet/landscape layout** (`>= 700.dp`) on the match screen.
- **Offline Elo Rating & Analytics:** Room v2 migration adds persistent offline **Elo rating**, match-end Elo delta badge, Canvas **Elo trend chart**, and per-mode win-rate breakdown inside **Profil**.
- **Expanded Puzzles & Spaced Repetition:** **19 curated offline puzzles** including **Mate in 3**, **Endgame Trainer** (K+P, Lucena, Philidor), **Mate in 2**, Daily Challenge, and a **Ulangi (Spaced Repetition)** filter tracking missed puzzles.

---

## 📥 Download & Install APK

Download the ready-to-install debug APK directly from this repository:

- **[`releases/BZONE-CHESS-v3.1-debug.apk`](releases/BZONE-CHESS-v3.1-debug.apk)** (20 MB)

*(Previous build archived at [`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk).)*

**How to install on Android:**
1. Tap the download link above and save `BZONE-CHESS-v3.1-debug.apk` to your device.
2. Open the APK file from your Downloads folder.
3. If prompted, allow **Install unknown apps** for your browser or file manager.
4. Launch **BZONE CHESS** and play offline immediately.

> Only requires `android.permission.VIBRATE` for optional haptic feedback. No `INTERNET` permission is declared in `AndroidManifest.xml`.

---

## 🎨 Dual 2D/3D Boards & Skins

Switch seamlessly between **2D** and **3D** mid-game without losing position, and change skins anytime in **Settings** or live during a match:

- **10 Board Skins:** `Obsidian`, `Emerald`, `Royal Gold`, `Walnut Wood`, `Cyber Neon`, `Frost Glass`, `Crimson`, `Marble`, `Sakura`, `Stone`
- **6 Piece Skins:** `Neo Glass`, `Classic`, `Metal`, `Crystal`, `Gold Set`, `Holo Neon`
- **3D Controls:** Orbit rotation, pinch zoom, animated camera reset & top-down view, plus `Low / Medium / High` graphics quality presets and automatic 2D fallback.

---

## 🎮 21 Game Modes

- **Classic Chess (5):** Standard Chess, Blitz (3+2), Rapid (10+0), Local Multiplayer (pass-and-play with optional auto-rotate), AI vs AI Arena (pause/resume & speed toggle) — plus custom time controls (`Off`, `1+0`, `3+2`, `5+3`, `10+0`, `15+10`).
- **Chess Variants (9):** Chess 960, King of the Hill, Three-Check, Crazyhouse, Atomic Chess, Antichess, Horde, Racing Kings, Capablanca Chess (10×8 with Archbishop & Chancellor).
- **BZONE Original (7):** BZONE Power Chess (Quantum Swap & King Ward), Mystery Chess, Fog of War, Evolution Chess, Boss Rush, Survival Chess, Custom Arena (board editor & FEN loader).

---

## 🧠 Training, Puzzles & Profile

- **8 Interactive ECO Opening Lines:** Italian (`C50`), Ruy Lopez (`C60`), Sicilian (`B20`), Queen's Gambit (`D06`), London System (`D02`), French (`C00`), Caro-Kann (`B10`), Scotch (`C45`).
- **19 Curated Offline Puzzles:** Checkmate, **Mate in 3**, **Mate in 2**, Fork, Pin, Skewer, Discovered Attack, Double Attack, **Endgame Trainer** (K+P, Lucena, Philidor), Tactical Combination, Daily Challenge, and Spaced Repetition (`Ulangi`).
- **Local Profile (Room v2):** Offline Elo rating & trend chart, per-mode performance breakdown, W/L/D stats, match history, XP/levels, achievements, and local avatar customization.

---

## 🏗️ Project Architecture

```text
app/src/main/java/com/example/
├── core/
│   ├── model/         # Immutable GameState, ChessPiece, GameMode, Skins, Settings, Puzzles
│   └── ui/            # Matte Grandmaster + subtle Liquid Glass components & ID/EN strings
├── engine/            # ChessEngine (8×8 & 10×8 rules, variants), FenCodec, PgnCodec
├── ai/                # BzoneAiEngine (Negamax, Alpha-Beta, Zobrist TT, Quiescence) & OpeningBook
├── renderer2d/        # Vector 2D board, premove highlights, animations, drag-and-drop
├── renderer3d/        # Lifecycle-aware TextureView OpenGL ES 2.0 renderer & sculpted meshes
├── storage/           # Room DB v2 (MIGRATION_1_2, EloCalculator) & DataStore settings
├── puzzle/            # 19 offline puzzles (Mate in 2/3, Endgame Trainer) & Daily Challenge
├── audio/             # Procedural wooden PCM AudioTrack SFX, ambient loop & haptics
└── ui/
    ├── components/    # Skin carousels & live SkinPickerSheet
    ├── screens/       # Home, Mode, Match (adaptive tablet layout), Puzzle, OpeningTrainer, Analysis, CustomArena, Profile, Settings
    └── theme/         # Grandmaster studio Material 3 theme & bundled fonts
```

---

## 🛠️ Build & Test From Source

```bash
# Run Unit & Robolectric Tests (26 tests: engine, variants, Zobrist TT, Elo, Mate in 2/3, Endgame, AI, skins)
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build Release APK (requires KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD env vars)
./gradlew assembleRelease
```

**Specs:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr`

---

<div align="center">
  Built for 100% offline chess strategy.
</div>
