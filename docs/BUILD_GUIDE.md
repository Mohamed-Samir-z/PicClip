# PicClip — Build Guide

## Requirements
- JDK 17
- Android SDK (platform 35, build-tools) — Android Studio or cmdline-tools
- No other setup; Gradle wrapper handles the rest.

## Commands
```bash
./gradlew :app:assembleDebug        # installable debug APK
./gradlew :app:testDebugUnitTest    # unit tests
./gradlew :app:assembleRelease      # release (unsigned unless a keystore is configured)
```
Debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

## CI
`.github/workflows/android-ci.yml` runs on every push/PR: unit tests → debug build → artifact upload.
Tags `v*` additionally produce a GitHub Release with the APK attached.

## Signing policy
- Debug builds use the local debug key — fine for personal testing.
- Release signing keys are NEVER committed. If/when a signed release is made, the keystore lives outside the repo (owner-held) and is injected via CI secrets at build time.
