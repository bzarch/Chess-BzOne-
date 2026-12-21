# BZONE CHESS — Liquid Glass Edition

**Offline Strategy Arena** — A 100% offline Android chess application built with Kotlin, Jetpack Compose, OpenGL ES 2.0, Room, and DataStore. Zero internet permission, zero cloud dependencies, zero API keys, zero ads.

## Architecture & Modules

Organized cleanly inside `app/src/main/java/com/example/`:

- `core/model` — Immutable single-source-of-truth models (`GameState`, `ChessPiece`, `ChessMove`, `GameMode`, `BoardTheme`, `PlayerSettings`, `PuzzleItem`, `AchievementDef`) shared across 2D, 3D, AI, and storage.
- `core/ui` — Reusable iOS-inspired Liquid Glass design system (`LiquidGlassCard`, `LiquidGlassButton`, `FloatingGlassDock`, `GlassBottomSheet`, `GlassModal`, `GlassSegmentedControl`, `GlassSlider`, `GlassToggle`, `GlassProgressBar`, `GlassNavigationBar`) and bilingual `ID` / `EN` string tables.
- `engine` — Modular chess engine supporting Standard Chess, castling (including Chess960), en passant, promotion, threefold repetition, 50-move rule, insufficient material, SAN notation, FEN codec, and PGN import/export.
- `ai` — Offline Negamax + Alpha-Beta pruning AI engine with iterative deepening, transposition table, 6 difficulty tiers, 6 personalities, variant-aware heuristics, AI Coach hint explanations, and post-match evaluation/blunder analysis.
- `renderer2d` — Sharp geometric vector 2D board (supporting 8×8 and 10×8 Capablanca), 6 themes, Fog of War shroud, Mystery Chess disguises, King of the Hill markers, Evolution badges, and Coach arrow overlays.
- `renderer3d` — Real-time OpenGL ES 2.0 3D chess board with sculpted low-poly lathed pieces, Phong + rim lighting, contact shadows, touch orbit camera, pinch zoom, top-down toggle, and ray-cast square picking.
- `storage` — Local Room database (match history, saved ongoing game, player profile, XP, achievements, solved puzzles) and DataStore Preferences (graphics, gameplay, audio, accessibility, language).
- `puzzle` — Curated offline tactical puzzle catalog (Checkmate, Fork, Pin, Skewer, Discovered Attack, Double Attack, Endgame, Tactical Combination) with Daily Challenge.
- `audio` — Offline procedural PCM sound synthesis via `AudioTrack` and haptic vibration feedback.

## Supported Modes

- **Classic Chess:** Standard, Blitz 3+2, Rapid 10+0, Local Multiplayer (pass-and-play), AI vs AI Arena.
- **Variants:** Chess 960, King of the Hill, Three-Check, Crazyhouse, Atomic Chess, Antichess, Horde, Racing Kings, Capablanca (10×8).
- **BZONE Arena:** BZONE Power Chess (Quantum Swap & King Ward), Mystery Chess, Fog of War, Evolution Chess, Boss Rush, Survival Chess, Custom Arena.
- **Training:** Puzzle Arena, Daily Challenge, AI Coach, Post-Match Evaluation Graph & Analysis.

## Build Instructions

### Debug APK
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK
Configure signing keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run:
```bash
./gradlew assembleRelease
```

### Run Unit Tests
```bash
./gradlew :app:testDebugUnitTest
```
