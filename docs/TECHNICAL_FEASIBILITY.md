# PicClip — Technical Feasibility Report

Date: 2026-11-27 · Target test device: Realme Note RMX3930, Android 16 · Written before any feature code, as required by the project brief.

The two core questions of this project are different problems and are treated separately, exactly as the brief demands:

1. **Copying an image to the system clipboard** so it can be pasted into other apps.
2. **Detecting a new screenshot automatically** while PicClip is not on screen.

---

## 1. Copying images to the clipboard — FEASIBLE (high confidence)

### Finding
Writing to the clipboard is **allowed from a background app/service on Android 10 through 16**. It is *reading* the clipboard that is restricted to focused apps and the default IME.

### Evidence (source code, not secondary articles)
`ClipboardService.java` (AOSP, `android14-release`), method `clipboardAccessAllowed(...)`:

```java
case AppOpsManager.OP_WRITE_CLIPBOARD:
    // Writing is allowed without focus.
    allowed = true;
    break;
```

The read branch, by contrast, requires `isUidFocused`, the default IME, content-capture or autofill service, etc.
Source: https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android14-release/services/core/java/com/android/server/clipboard/ClipboardService.java

Corroborating doc: Android 10 privacy changes — "unless your app is the default input method editor (IME) or is the app that currently has focus, your app can't access clipboard data" (this text is about *reading*):
https://developer.android.com/about/versions/10/privacy/changes

Note: a popular Stack Overflow answer claims background *writes* are blocked too. The AOSP source above contradicts it for stock Android; OEM modifications are the remaining risk (see §7). Confidence: high on stock/ColorOS-family, to be confirmed on the Realme device.

### UX side effects
- Android 13+ shows the system clipboard preview overlay whenever content is placed on the clipboard. This is free feedback for the auto-copy flow.
- Android 12+ shows a toast when another app *reads* the clipboard.
- Android 13+ auto-clears old clipboard content after a while; PicClip history mitigates this for items copied through PicClip.
Source: https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling

---

## 2. Pasting the image into WhatsApp / Telegram — FEASIBLE (high confidence)

### Finding
When an app copies a `content://` URI to the clipboard and another (focused) app reads the clip to paste it, **the system automatically grants the pasting app read access to that URI**. No manual `grantUriPermission` to every installed package is needed.

### Evidence (source code)
Same `ClipboardService.java`: `getPrimaryClip(...)` → `addActiveOwnerLocked(...)` → `grantItemPermission(...)` → `UriGrantsManager.grantUriPermissionFromOwner(...)` with `FLAG_GRANT_READ_URI_PERMISSION` for the package reading the clip. If the grant fails (bad provider), the system clears the clipboard — so the provider must support grants.

Requirements on PicClip:
- Serve images through `FileProvider` with `android:grantUriPermissions="true"` (default for FileProvider).
- The screenshot file must live under a configured `<external-path>` (shared storage) so the provider can serve it in place without copying bytes.
- `ClipData.newUri(resolver, label, uri)` fills the MIME type (`image/*`) from the provider, which is what paste handlers check.

MediaStore `content://media/...` URIs are **not** used for the clip: the media provider does not accept third-party URI grants, and `checkDataOwner` at write time would throw. We map the media row to its real file path and serve it via FileProvider instead.

Framework doc: https://developer.android.com/develop/ui/views/touch-and-input/copy-paste

Receiving apps: WhatsApp and Telegram both implement paste of `image/*` clip items into chat inputs (standard `ClipData` handling). Confidence: high; final proof is the on-device test.

---

## 3. Automatic screenshot detection — FEASIBLE WITH CONDITIONS (high confidence on mechanism, medium on OEM survival)

### 3a. What does NOT work
The Android 14 `DETECT_SCREEN_CAPTURE` + `Activity.ScreenCaptureCallback` API only fires **while the app's own activity is visible**, only for hardware-button screenshots, and does not deliver the image. It cannot power "screenshot taken anywhere → copy".
Source: https://developer.android.com/about/versions/14/features/screenshot-detection
Decision: not used.

### 3b. What works
`ContentObserver` registered on `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` (notifyForDescendants = true) fires when the system writes the new screenshot to the media store. We then query the newest images, filter by:

- directory: `Pictures/Screenshots/`, `DCIM/Screenshots/` (covers realme/ColorOS, Pixel, Samsung, MIUI naming);
- file name: `Screenshot_…` patterns;
- freshness: added within a short window (default 5 min), deduplicated by media ID.

Requirements and conditions:
- **Photos permission**: `READ_MEDIA_IMAGES` (API 33+), `READ_EXTERNAL_STORAGE` ≤ API 32. On Android 14+, if the user grants "selected photos only" (`READ_MEDIA_VISUAL_USER_SELECTED`), detection cannot see screenshots — the app must ask for full access and explain why. Android 16 change: app-owned photos are pre-selected in the picker when access is limited; does not change this conclusion.
  Sources: https://developer.android.com/training/data-storage/shared/media , https://developer.android.com/about/versions/16/behavior-changes-16
- **A live process**: the observer only fires while the app process runs → a foreground service (FGS) with a persistent notification. Android 14+ requires a declared FGS type.
- **FGS type choice**: `dataSync` is capped at 6 hours/day on Android 15+ (service must stop or it crashes), so PicClip uses `specialUse`, which has no daily cap and — unlike dataSync/camera/mic/etc. — **is allowed to start from `BOOT_COMPLETED`**, so the watcher survives reboots.
  Source: https://developer.android.com/about/versions/15/behavior-changes-15
- **Battery**: the FGS is lightweight (event-driven observer, no polling loop). Measured impact expected near zero; to be confirmed on device.

### 3c. Realme UI / ColorOS risk
ColorOS/Realme UI aggressively kill background processes unless the app is whitelisted (Auto-launch + "Don't optimize" battery setting). This is the single biggest threat to the always-on experience on the target device.
Mitigations built into the product: in-app guidance, help screen with exact settings steps, boot receiver, and the Quick Settings tile as a zero-background fallback (tap tile → latest screenshot copied).
Sources: community/vendor behavior guides, e.g. https://adguard.com/kb/adguard-for-android/solving-problems/background-work/ (vendor whitelisting), to be validated on the RMX3930.

---

## 4. Reading the clipboard in the background (for passive history) — NOT FEASIBLE (certain)

Android 10+ blocks clipboard reads unless the app has focus or is the default IME (see §1 evidence). Consequences, stated honestly in the UI:

- PicClip's history contains: everything copied *through* PicClip (auto-copy, tile, in-app buttons) plus whatever is on the clipboard each time PicClip is opened (foreground capture).
- Full passive capture of every copy made in other apps is impossible without being an IME. A PicClip keyboard could do it; rejected for v1 (high privacy cost, large scope, and the brief forbids unnecessary permissions). Listed in ROADMAP as optional, off by default if ever built.

---

## 5. Permissions the app requests (and why each is justified)

| Permission | Reason |
|---|---|
| `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` (≤12) | Detect and read new screenshots |
| `READ_MEDIA_VISUAL_USER_SELECTED` (14+) | Declared so partial access degrades gracefully with an in-app warning |
| `POST_NOTIFICATIONS` (13+) | Persistent FGS notification + "copied" notice |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | The watcher service |
| `RECEIVE_BOOT_COMPLETED` | Restart watcher after reboot (specialUse allowed) |
| (none) `INTERNET` | **Not requested.** Local-first by design. |

Rejected: `DETECT_SCREEN_CAPTURE` (useless for global detection, §3a), Accessibility Services (brief forbids; no need), `SYSTEM_ALERT_WINDOW` (not needed).

---

## 6. Android version differences that matter

| Version | Change affecting PicClip |
|---|---|
| 10 (29) | Background clipboard **reads** blocked; writes still allowed |
| 12 (31) | Toast shown to user when any app reads clipboard |
| 13 (33) | Clipboard preview overlay on copy; `READ_MEDIA_IMAGES`; `POST_NOTIFICATIONS`; auto-clear of old clips |
| 14 (34) | FGS types mandatory; partial photo access; `DETECT_SCREEN_CAPTURE` (not usable here); `specialUse` available |
| 15 (35) | `dataSync` FGS 6h/day cap; FGS-from-boot restrictions (specialUse exempt) |
| 16 (36) | MediaStore version lockdown (we don't rely on it); partial-access picker pre-selects app-owned photos; no clipboard regressions |

Sources: https://developer.android.com/about/versions/16/behavior-changes-16 , https://developer.android.com/about/versions/16/behavior-changes-all , https://developer.android.com/about/versions/15/behavior-changes-15

---

## 7. Confidence levels

| Decision | Confidence | Basis |
|---|---|---|
| Background clipboard write works | High | AOSP source (explicit branch) |
| Auto URI grant to pasting app | High | AOSP source (grant path) |
| Detection via MediaStore observer | High | Documented API, widely used |
| specialUse FGS survives boot | High | Android 15 behavior doc |
| Watcher survives Realme UI long-term | Medium | OEM behavior; needs device test |
| WhatsApp/Telegram paste of image clip | High | Standard framework path; device test will confirm |
| Passive background clipboard history | Certain NO | Platform restriction |

## 8. The design this report justifies

1. `specialUse` FGS + `ContentObserver` + MediaStore query + FileProvider clipboard write = the Windows-like "screenshot → paste" loop, within platform rules.
2. Quick Settings tile as the manual, always-reliable fallback.
3. Foreground clipboard capture to enrich history honestly.
4. No internet permission, ever.

Everything above is implemented in v0.1.0 exactly as described here.
