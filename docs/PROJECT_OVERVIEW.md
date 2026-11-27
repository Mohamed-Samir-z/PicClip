# PicClip — Project Overview

**PicClip = Smart Universal Clipboard.** A local-first Android clipboard manager for images, screenshots, text, and links.

Problem: on desktop you copy anything and Ctrl+V it anywhere. On phones, sharing a fresh screenshot means opening the gallery, finding it, attaching it. PicClip closes that gap: take a screenshot, it lands on the clipboard, paste it straight into WhatsApp, Telegram, or any app that accepts image paste.

Core loop (v0.1.0):
1. Take a screenshot the usual way.
2. PicClip's watcher (opt-in, visible ongoing notification) detects it and copies it to the clipboard.
3. Long-press → Paste in any app.

Everything runs on-device. No internet permission, no accounts, no analytics.

See docs/TECHNICAL_FEASIBILITY.md for the platform research behind every mechanism, docs/PRD.md for scope, docs/ROADMAP.md for what's next.
