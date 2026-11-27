# PicClip — Troubleshooting

## Detection stopped working after hours/days
Realme UI / ColorOS background management is the usual cause. On the phone:
Settings → Apps → PicClip → Battery usage → "Don't optimize"; and enable Auto-launch/Auto-start for PicClip. Then re-toggle detection in PicClip.

## Watcher doesn't come back after reboot
Make sure detection was ON before reboot. Some ColorOS builds block autostart until the app has been opened once after install/update.

## Paste in app X shows nothing
That app may not support pasting images from the clipboard. Try WhatsApp or Telegram first (both do). Text fields that only accept text will ignore image clips — platform behavior, not a bug.

## "Copied" but pasting an old history image fails
The original file may have been deleted from shared storage. PicClip keeps the path, not a byte copy (by design, to avoid duplicating storage). Deleting such entries is safe.

## The system clipboard emptied itself
Android 13+ auto-clears old clips. PicClip history is the durable copy; re-copy from History.

## Only some screenshots are detected
Check PicClip has FULL photos access, not "selected photos" (Android 14+). PicClip warns in-app when this happens.

## The screenshot is not in my keyboard app's clipboard panel
Third-party keyboards record only what they choose to; many list text only. PicClip puts a standard image clip on the system clipboard (the stock keyboard panel and Telegram both read it). Use PicClip's History tab to re-copy images, or paste directly into the app.
