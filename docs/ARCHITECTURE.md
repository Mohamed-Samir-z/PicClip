# PicClip — Architecture

## Technology decision

**Native Android: Kotlin + Jetpack Compose.**

Evaluated against React Native (+ native modules) and Kotlin Multiplatform:

| Criterion | Native Kotlin | RN + native modules | KMP |
|---|---|---|---|
| Clipboard/FGS/MediaStore integration quality | Direct, first-party | Every core API needs a custom native module anyway | Same — all logic lives in `androidMain` |
| APK size / cold start | Small / fast | Large RN runtime | Medium |
| The product IS Android plumbing | Full access | Bridge overhead on the exact APIs that matter | Same |
| Future iOS port | Rewrite UI+logic (accepted) | Shared JS shell, native rewritten anyway | Share almost nothing (clipboard APIs are platform-specific) |
| Team/maintenance reality | One language, one toolkit | Two runtimes to debug | Build complexity |

Since the shared layer would share ~nothing, cross-platform buys ~nothing. Native wins. iOS remains a future, separate evaluation with its own constraints.

## Module map (single-Gradle-module app, internal layering)

```
com.picclip.app
├── PicClipApplication        notification channels
├── MainActivity              Compose host, permission requests, foreground clipboard capture
├── clipboard/
│   └── ClipboardEngine       the ONLY class that touches ClipboardManager
├── watch/
│   ├── ScreenshotWatcherService   specialUse FGS, owns the ContentObserver
│   ├── ScreenshotRepository       MediaStore queries (no UI deps)
│   ├── ScreenshotHeuristics       pure Kotlin rules — unit-tested in CI
│   └── BootReceiver               restarts watcher after reboot
├── tile/
│   └── CopyLatestTileService      Quick Settings fallback (zero background needed)
├── data/                        Room: ClipEntry / ClipDao / ClipDatabase
├── settings/SettingsStore     SharedPreferences wrapper (typed)
├── ui/                        Compose screens + theme
└── util/Thumbnails            downscaled bitmap decode for previews
```

## Design rules

- **ClipboardEngine is a single gate**: every clipboard read/write goes through it, so platform quirks are fixed in one place. Reads happen only while foreground, by platform rule.
- **Screenshot logic is split**: `Heuristics` (pure, testable), `Repository` (Android I/O), `Service` (lifecycle). This is what makes the core testable without a device.
- **History (Room) is separate from the system clipboard**: re-copying an old entry writes it back to the system clipboard via the engine.
- **No internet permission**: nothing in the dependency tree may add it.
- Pruning: pinned entries survive both size-limit and retention pruning.
