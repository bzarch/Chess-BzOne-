<div align="center">

<img src="app/src/main/res/drawable/ic_bzone_chess_fg.jpg" alt="BZONE CHESS Icon" width="128" height="128" />

# BZONE CHESS — Liquid Glass Edition

### *Offline Strategy Arena*

A **100% offline** Android chess app crafted with **Kotlin**, **Jetpack Compose**, **OpenGL ES 2.0**, and a sleek iOS-inspired **Liquid Glass** interface.  
No internet permission • No cloud • No API keys • No accounts • No ads.

<p>
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7C3AED?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-22D3EE?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/3D-OpenGL%20ES%202.0-8B5CF6?style=for-the-badge" alt="OpenGL ES 2.0" />
  <img src="https://img.shields.io/badge/Offline-100%25%20Local-10B981?style=for-the-badge" alt="100% Offline" />
</p>

<p>
  <a href="releases/BZONE-CHESS-v1.0-debug.apk">
    <img src="https://img.shields.io/badge/Download%20APK-v1.0%20Debug%20(22%20MB)-06B6D4?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" />
  </a>
</p>

</div>

---

## ✨ Highlights

| Feature | Details |
| --- | --- |
| **Liquid Glass UI** | Translucent dark obsidian & navy panels, cyan/violet refraction borders, floating glass dock, smooth transitions, bilingual **Bahasa Indonesia / English** |
| **Dual 2D & 3D Boards** | Instant mid-game switch sharing one `GameState` — crisp vector 2D (glide animations, drag-and-drop, Atomic shockwave) & smooth `TextureView` OpenGL ES 2.0 3D (orbit, pinch-zoom, top-down toggle, ray-cast picking) |
| **Customizable Skins** | **10 Board Skins** & **6 Piece Skins** with procedural textures (glass, wood, marble, stone, neon grid), metallic/crystal shaders, and a **live in-match skin picker** |
| **21 Game Modes** | Classic, Variants (including 10×8 Capablanca), original BZONE Arena modes, plus Boss Rush, Survival & Custom Arena |
| **Offline Smart AI** | Negamax + Alpha-Beta pruning, iterative deepening, transposition table, **Quiescence Search**, **Killer Moves**, **Opening Book**, 6 difficulties & 6 personalities |
| **Training & Tools** | Interactive **Opening Trainer** (8 ECO lines), **14 Tactical Puzzles** (incl. multi-step Mate in 2 + Daily Challenge), Undo/Redo, AI Coach hints, **PGN/FEN import & export**, post-match analysis |
| **Local Progress & Audio** | Room database (history, saved game, profile, XP, levels, achievements), DataStore settings, procedural PCM sound effects, ambient loop & haptics |

---

## 📥 Download & Install APK

Download the ready-to-install debug APK directly from this repository:

- **[`releases/BZONE-CHESS-v1.0-debug.apk`](releases/BZONE-CHESS-v1.0-debug.apk)** (~22 MB)

**How to install on Android:**
1. Tap the download link above and save `BZONE-CHESS-v1.0-debug.apk` to your device.
2. Open the APK file from your Downloads folder.
3. If prompted, allow **Install unknown apps** for your browser or file manager.
4. Launch **BZONE CHESS** and play offline immediately!

> Only requires `android.permission.VIBRATE` for optional haptic feedback. No internet permission is declared in `AndroidManifest.xml`.

---

## 🎨 Skins & Visual Customization

Switch skins anytime in **Settings** or live during a match via the **Palette** button in the top bar — synced across **2D** and **3D**!

### 10 Board Skins
| Skin | Surface Style |
| --- | --- |
| **Obsidian** | Dark obsidian navy glass with electric cyan accents |
| **Emerald** | Classic tournament green & ivory marble |
| **Royal Gold** | Deep espresso marble trimmed in gold |
| **Walnut Wood** | Warm walnut grain & maple squares |
| **Cyber Neon** | Deep violet neon grid |
| **Frost Glass** | Icy blue frosted glass |
| **Crimson** | Imperial ruby marble & rose trim |
| **Marble** | Arctic white & slate luxury marble |
| **Sakura** | Deep plum night with soft rose quartz |
| **Stone** | Ancient carved kingdom stone |

### 6 Piece Skins
`Neo Glass` • `Classic` • `Metal` • `Crystal` • `Gold Set` • `Holo Neon`

---

## 🎮 21 Game Modes

- **Classic (5):** Standard Chess, Blitz (3+2), Rapid (10+0), Local Multiplayer (pass-and-play with optional auto-rotate), AI vs AI Arena (pause/resume & speed toggle) — plus custom time controls (`Off`, `1+0`, `3+2`, `5+3`, `10+0`, `15+10`).
- **Variants (9):** Chess 960, King of the Hill, Three-Check, Crazyhouse, Atomic Chess, Antichess, Horde, Racing Kings, Capablanca Chess (10×8 with Archbishop & Chancellor).
- **BZONE Arena (7):** BZONE Power Chess (Quantum Swap & King Ward), Mystery Chess, Fog of War, Evolution Chess, Boss Rush (4 stages), Survival Chess (escalating waves), Custom Arena (board editor & FEN loader).

---

## 🧠 Opening Trainer & Puzzle Arena

### 8 ECO Opening Lines (Interactive Step-by-Step)
- `C50` Italian Game • `C60` Ruy Lopez (Spanish) • `B20` Sicilian Defense • `D06` Queen's Gambit
- `D02` London System • `C00` French Defense • `B10` Caro-Kann Defense • `C45` Scotch Game

### 14 Curated Offline Puzzles
Includes Checkmate (back-rank, Scholar's finale, multi-step **Mate in 2** with automatic opponent reply), Fork, Pin, Skewer, Discovered Attack, Double Attack, Endgame, Tactical Combination, and a date-seeded **Daily Challenge** rotation.

---

## 🏗️ Project Architecture

```text
app/src/main/java/com/example/
├── core/
│   ├── model/         # Immutable GameState, ChessPiece, GameMode, Skins, Settings, Puzzles
│   └── ui/            # Liquid Glass design system & bilingual ID / EN string tables
├── engine/            # ChessEngine (8×8 & 10×8 rules, variants), FenCodec, PgnCodec
├── ai/                # BzoneAiEngine (Negamax, Alpha-Beta, Quiescence, Killer Moves) & OpeningBook
├── renderer2d/        # Vector 2D board, procedural skin textures, animations, drag-and-drop
├── renderer3d/        # Lifecycle-aware TextureView OpenGL ES 2.0 renderer & custom shaders
├── storage/           # Room DB (history, saves, profile, achievements) & DataStore settings
├── puzzle/            # Offline puzzle catalog & Daily Challenge rotation
├── audio/             # Procedural PCM AudioTrack SFX, ambient loop & haptics
└── ui/
    ├── components/    # Reusable Board/Piece skin carousels & live SkinPickerSheet
    ├── screens/       # Home, PlayHub, Match, Puzzle, OpeningTrainer, Analysis, CustomArena, Stats, Settings
    └── theme/         # Obsidian/Cyan/Violet Material 3 theme & bundled fonts
```

---

## 🛠️ Build & Test From Source

```bash
# Build Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Run Unit Tests (engine, variants, Opening Book, Mate in 2 puzzles, AI, skins)
./gradlew :app:testDebugUnitTest

# Build Release APK (requires KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD env vars)
./gradlew assembleRelease
```

**Specs:** `compileSdk 37` • `minSdk 24` • `targetSdk 37` • `applicationId: com.aistudio.bzonechess.kxmqvr`

---

<div align="center">
  Built with ❤️ for offline chess strategy.
</div>
