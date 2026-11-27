# PicClip — Testing Log

Rule of this project: a feature counts as tested only where it actually ran. "Compiles" is not "works".

## v0.1.0

### Automated (CI, every push)
| Test | Where | Result |
|---|---|---|
| ScreenshotHeuristics unit tests (8 cases: dir patterns, name patterns, freshness window, negatives) | GitHub Actions, `:app:testDebugUnitTest` | See CI badge/runs |
| Debug APK builds | GitHub Actions, `:app:assembleDebug` | See CI runs |

### On-device (Realme Note RMX3930, Android 16) — REAL RESULTS
v0.1.1 (signed release) installed 2026-11-27. First owner test session:

| # | Case | Result | Notes |
|---|---|---|---|
| 0 | Install the APK | ✅ PASS (v0.1.1) | v0.1.0 FAILED: debuggable build rejected by Realme installer ("package appears to be invalid"); fixed in v0.1.1 by shipping a signed release build |
| 1 | Copy text in PicClip, paste elsewhere | ☐ | |
| 2 | Copy link, paste elsewhere | ☐ | |
| 3 | Copy image to clipboard | ✅ PASS | implied by case 4b |
| 4 | Paste image into WhatsApp | ❓ VERIFY | WhatsApp's paste chip ("لصق" pill above the keyboard, with the screenshot attached) appears as it always has for the owner; he reports the chip looks normal. Still needs an explicit confirmation that tapping it inserts the image into the chat |
| 4b | Paste image into Telegram | ✅ PASS | "paste of the screenshot works perfectly in Telegram" (owner, 2026-11-27 12:55) |
| 5 | Take screenshot | ✅ PASS | |
| 6 | PicClip detects it | ✅ PASS | implied by 4b (clip contained the fresh screenshot) |
| 7 | It becomes the latest paste-able item | ✅ PASS | implied by 4b |
| 7b | Stock keyboard clipboard panel shows the copied screenshot | ✅ PASS | owner screenshot 2026-11-27 12:57: screenshots copied by PicClip appear as image items in the stock keyboard's clipboard panel |
| 7c | Third-party gold Arabic keyboard clipboard tab | ⚠️ LIMITATION (not PicClip) | that keyboard's "الحافظة" tab lists text only and ignores image clips. The clip itself is correct (stock keyboard and Telegram read it). PicClip history screen remains the place to re-copy images |
| 8 | Re-copy old item from history | ☐ | |
| 9 | Delete history item | ☐ | |
| 10 | Reboot phone → watcher restarts | ☐ | |
| 11 | Kill app → reopen, state sane | ☐ | |
| 12 | Battery drain observation (24h) | ☐ | |
| 13 | Airplane mode → everything still works | ☐ | |
| 14 | Deny photos permission → graceful prompts | ☐ | |
| 15 | Large screenshot file | ☐ | |
| 16 | Burst of screenshots | ☐ | |
| 17 | Deleted source image → history copy fails gracefully | ☐ | |

### Known-untested in v0.1.0
- Everything in the table above (no device was available to the build pipeline; this file will say so until the owner runs them).
- Long-term watcher survival under Realme UI battery management.

## Known overlap (owner finding, 2026-11-27 13:02)
After PicClip was uninstalled, the owner's stock phone keyboard still suggests the latest screenshot for pasting automatically. So the core "screenshot becomes pasteable" behaviour overlaps with a built-in feature on this device (Realme/stock keyboard). PicClip's remaining value is history, search and re-copy, and working with keyboards that do not do this. Tested on one device only; other devices and keyboards not tested.
