# PicClip

**Smart Universal Clipboard** — a local-first Android clipboard manager for images, screenshots, text, and links.

Take a screenshot. Walk into any app. Paste. No gallery trip, no attachment picker.

<!-- TODO: add screenshot -->

## The problem
On a computer you copy anything and Ctrl+V it anywhere. On phones, re-using a fresh screenshot means: open gallery → find it → share/attach → pick the app. PicClip makes phone copy-paste feel like the desktop again, within what Android actually allows.

## Features (v0.1.0)
- **Screenshot → clipboard, automatically**: opt-in watcher detects new screenshots and copies them, ready to paste into WhatsApp, Telegram, etc.
- **Quick Settings tile**: tap "Copy latest shot" — the zero-background fallback.
- **Clipboard engine**: copy text, links, and images (proper `ClipData` + `FileProvider`, so pasting apps get real image content).
- **Local history**: items you copied, with re-copy, pin, delete, retention rules, and full wipe.
- **Honest by design**: records what it copies itself and what it sees while open — Android (10+) does not allow background clipboard reads, and PicClip says so instead of pretending.
- **Arabic + English UI** with correct RTL, light/dark theme.
- **Private by construction**: no internet permission, no servers, no analytics. See [docs/PRIVACY.md](docs/PRIVACY.md).

## Install
1. Download the APK from the [latest release](../../releases) (v0.x builds are debug-signed test builds).
2. Install it (allow "install from this source" when Android asks).
3. Open PicClip, grant photos access, switch on detection.

## Requirements
- Android 10 (API 29) or newer. Developed and tested-for first on **Android 16 (Realme Note RMX3930)**.

## Build
```bash
./gradlew :app:assembleDebug
```
Full details: [docs/BUILD_GUIDE.md](docs/BUILD_GUIDE.md). CI builds and tests every push (see Actions).

## Docs
- [Project overview](docs/PROJECT_OVERVIEW.md) · [PRD](docs/PRD.md) · [Roadmap](docs/ROADMAP.md)
- [Technical feasibility](docs/TECHNICAL_FEASIBILITY.md) — the platform research behind every mechanism, with official sources
- [Architecture](docs/ARCHITECTURE.md) · [Testing log](docs/TESTING.md) · [Troubleshooting](docs/TROUBLESHOOTING.md)

## Known limitations
- Apps can only *read* the clipboard while on screen (Android 10+), so passive capture of copies made in other apps is impossible. PicClip records what it copies itself plus foreground captures.
- Realme UI / ColorOS may stop background work until PicClip is whitelisted (auto-launch + battery "don't optimize"); the in-app Help walks through it.
- Pasting depends on the receiving app supporting image paste.

## Project status
Early access (v0.1.0): core loop implemented and CI-verified for build + unit tests. On-device verification on the target phone is tracked in [docs/TESTING.md](docs/TESTING.md) and happens next.

## License
Copyright © 2026 Mohamed Samir. All rights reserved for now — a license will be chosen by the owner before any wider distribution. See [LICENSE](LICENSE).

## المشروع بالعربي
PicClip تطبيق أندرويد يخلي نسخ الصور زي نسخ النصوص: خد لقطة شاشة، وافتح أي تطبيق، والصق على طول. كل حاجة بتشتغل محليًا على موبايلك: مفيش إنترنت، مفيش سيرفرات، مفيش تتبع. التفاصيل التقنية موجودة في مجلد docs.

## Known overlap
On the owner's device the stock keyboard already suggests the latest screenshot for pasting, even without PicClip. PicClip adds history, search and re-copy, plus support for keyboards without this. Tested on one device only.

## Status
Parked at v0.2.0 (2026-11-27). No further features planned. Verified on one device only (Realme, Android stock keyboard): screenshot detection and paste into Telegram and the stock keyboard panel. Not verified: WhatsApp insert, long-term battery survival, reboot, other devices and keyboards. Some third-party keyboards ignore image clips.
