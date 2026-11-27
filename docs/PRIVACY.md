# PicClip — Privacy

PicClip is local-first. Concretely:

- **No internet permission.** The manifest does not request `android.permission.INTERNET`. The app cannot phone home even if it wanted to.
- **No servers, no accounts, no analytics, no ads, no third-party SDKs.** Dependencies are AndroidX/Room/Compose only.
- **The system clipboard is the OS's**, not ours. PicClip history is a separate local Room database.
- **What is stored**: items copied through PicClip (text/link content or image file path + timestamp + pin flag). Nothing else.
- **What is never stored**: passwords (we can't see the clipboard except when foreground anyway), keystrokes, screen content.
- **Logs**: content of clips is never logged.
- **Retention**: user-configurable (forever / 7d / 30d) + size cap; pinned items survive pruning.
- **Delete everything**: Settings → Delete all PicClip data wipes the database and preferences.
- **Permissions** are listed with per-permission justification in docs/TECHNICAL_FEASIBILITY.md §5.
- **When photos access is used**: to find new screenshots in the media store, and to serve an image you chose to copy. Nothing is uploaded because nothing can be.
