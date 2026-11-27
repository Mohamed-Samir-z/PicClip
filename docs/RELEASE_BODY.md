## PicClip v0.1.1 — install fix + first signed build

v0.1.0 failed to install on the Realme RMX3930 ("package appears to be invalid"): it was a debuggable APK, which Realme UI's installer rejects. v0.1.1 ships a properly signed, non-debuggable release build. Signing key is owner-held (vault backup) and injected via CI secrets; never committed.

Core loop: take a screenshot → PicClip detects it and copies it → paste directly into WhatsApp/Telegram/any app that accepts image paste.

Core loop implemented: take a screenshot → PicClip detects it and copies it → paste directly into WhatsApp/Telegram/any app that accepts image paste.

**This is a test release** for the owner's device (Realme Note RMX3930, Android 16). It is not a stable release.

### What's in it
- Auto screenshot detection (opt-in watcher with ongoing notification) + auto-copy to clipboard
- Quick Settings tile: "Copy latest shot"
- Clipboard engine for text, links, images
- Local history with re-copy / pin / delete / retention
- Arabic + English UI, dark/light theme

### Install
Download `picclip-0.1.1.apk`, install, grant photos access, enable detection.

### Known limitations
- v0.1.0 has passed CI (unit tests + build) but NOT yet a real-device test; results will be logged in docs/TESTING.md.
- Background clipboard reads are impossible on Android 10+; PicClip records what it copies itself or sees while open.
- Realme UI may require battery-whitelisting PicClip for always-on detection (see in-app Help).
