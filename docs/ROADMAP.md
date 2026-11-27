# PicClip — Roadmap

## v0.1.0 (this release) — prove the core
- specialUse FGS + MediaStore observer → auto-copy screenshots
- Clipboard engine (text/link/image) with FileProvider image pasting
- Quick Settings tile, boot restart, history (Room), AR/EN UI, settings
- Unit tests in CI, debug APK

## v0.2.0 — hardening on the real device (Realme Note RMX3930, Android 16)
- Fix everything the owner's device test finds (OEM killing, paste quirks per app)
- Battery-consumption measurement and report
- Onboarding: permission + battery-whitelist walkthrough
- History search, item details view

## v0.3.0 — storage & polish
- Storage management screen, temp-file cleanup verification
- Image compression option (explicit, opt-in)
- Pinned/favorites screen

## v0.4.0 — quality gate
- Instrumented tests (Firebase-free: run on owner's device via adb)
- Accessibility pass, performance pass, security review

## v1.0.0 — stable
- All v1 PRD items verified on device, docs match reality, signed release build with the owner's own key (keys never committed)

## Later (each needs an explicit owner decision)
- Optional PicClip keyboard for full clipboard capture (privacy tradeoff, off by default)
- iOS evaluation
