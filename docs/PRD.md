# PicClip — Product Requirements (v1 scope)

## Persona
Android power user (the project's owner is the first) who moves images between apps all day: screenshots, memes, references, links.

## Must (v1)
1. Screenshot → clipboard → paste, with at most one tap, no gallery trip. (v0.1.0)
2. Manual "copy latest screenshot" from app + Quick Settings tile. (v0.1.0)
3. Local history of items copied via PicClip (+ foreground captures), with re-copy, pin, delete, clear. (v0.1.0 basic)
4. Settings: detection toggle, auto-copy toggle, retention, theme, wipe. (v0.1.0 basic)
5. Arabic + English UI, correct RTL. (v0.1.0)
6. Privacy: local-only, delete-everything, no sensitive logging. (v0.1.0)

## Should (post-v0.1.0, tracked in ROADMAP)
- Search in history.
- Storage management screen (sizes, cleanup).
- Per-item share/open actions.
- Onboarding flow for permissions + OEM battery whitelist steps with screenshots.

## Could
- Optional PicClip keyboard (IME) for full passive history — off by default, explicit consent, only if it adds real value.
- iOS evaluation (separate project decision).

## Explicit non-goals
- Cloud sync, accounts, servers.
- Reading the clipboard in the background (impossible by platform design; we do not pretend otherwise).
- Accessibility-service tricks.
