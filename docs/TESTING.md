# PicClip — Testing Log

Rule of this project: a feature counts as tested only where it actually ran. "Compiles" is not "works".

## v0.1.0

### Automated (CI, every push)
| Test | Where | Result |
|---|---|---|
| ScreenshotHeuristics unit tests (8 cases: dir patterns, name patterns, freshness window, negatives) | GitHub Actions, `:app:testDebugUnitTest` | See CI badge/runs |
| Debug APK builds | GitHub Actions, `:app:assembleDebug` | See CI runs |

### On-device (Realme Note RMX3930, Android 16) — PENDING OWNER TEST
The master brief's test cases, to be filled after the owner installs v0.1.0:

| # | Case | Result | Notes |
|---|---|---|---|
| 1 | Copy text in PicClip, paste elsewhere | ☐ | |
| 2 | Copy link, paste elsewhere | ☐ | |
| 3 | Copy image to clipboard | ☐ | |
| 4 | Paste image into WhatsApp | ☐ | |
| 4b | Paste image into Telegram | ☐ | |
| 5 | Take screenshot | ☐ | |
| 6 | PicClip detects it | ☐ | |
| 7 | It becomes the latest paste-able item | ☐ | |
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
