# Changelog

All notable changes to PicClip are documented here. Format: [Semantic Versioning](https://semver.org).

## [0.1.0] - 2026-11-27
First test build. Goal: prove the core loop (screenshot → clipboard → paste) on Android 16.

### Added
- Screenshot watcher: `specialUse` foreground service + MediaStore `ContentObserver`, opt-in, with boot restart.
- Auto-copy of new screenshots to the system clipboard (background writes are platform-allowed; see docs/TECHNICAL_FEASIBILITY.md).
- Clipboard engine: copy text, links, images (FileProvider-backed `ClipData` so receiving apps can paste real images).
- Quick Settings tile "Copy latest shot".
- Local Room history: re-copy, pin, delete, clear, retention (forever/7d/30d), size cap.
- Foreground clipboard capture (records clipboard content while the app is open, honestly labeled).
- Arabic + English UI, RTL support, light/dark/system theme.
- Permissions flow with partial-photo-access (Android 14+) detection and warning.
- Unit tests for screenshot heuristics; CI builds the debug APK on every push.

### Known limitations
- History cannot capture copies made in other apps while PicClip is in the background (platform restriction, documented).
- On-device verification on the Realme Note RMX3930 is pending; see docs/TESTING.md.
- Theme changes apply on next app launch.

## [0.1.1] - 2026-11-27
### Fixed
- Install failure on Realme UI / Android 16 ("package appears to be invalid"): v0.1.0 shipped a debuggable APK, which Realme's package installer rejects. Now shipping a signed, non-debuggable release build (owner-held key, CI secrets, never committed).

## [0.2.0] - 2026-11-27
### Added
- First-run onboarding: welcome, permissions step, battery-optimization exemption step (opens system settings).
- History search (filters text, links, and image file names).
- Battery-optimization exemption shortcut in Settings with explanation.
- Home shows the last detected screenshot time, so background survival is visible.

### Device test results (Realme RMX3930, Android 16)
- v0.1.1 installs cleanly; screenshot detection + auto-copy + Telegram paste confirmed working by the owner.
- WhatsApp: paste chip appears with the screenshot attached; explicit insert confirmation pending.
- Device finding: some third-party keyboards (e.g. a gold Arabic keyboard app) show only text in their clipboard panel; the stock keyboard shows PicClip images. Keyboard limitation, documented in docs/TESTING.md and TROUBLESHOOTING.md.
