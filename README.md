<p align="center"><img src="app/src/main/res/drawable-nodpi/arrow_logo.png" width="136" alt="ARROW Luxe logo" /></p>

# ARROW

**Adaptive Reasoning & Real-Time Operations Workspace**

A voice-driven Android assistant with a clean orange interface, designed for supported hands-free phone actions.

## Download ARROW

<p align="center">
  <a href="https://github.com/bujji-boss/ARROW/releases/download/v1.2-orange/ARROW-1.2-Orange-GitHub-Android10.apk"><img src="docs/badges/download.svg" width="114" alt="Download: signed APK, 16.8 MB" /></a>
  <a href="https://github.com/bujji-boss/ARROW/releases/tag/v1.2-orange"><img src="docs/badges/version.svg" width="114" alt="Version: ARROW 1.2 Orange" /></a>
  <img src="docs/badges/android.svg" width="114" alt="Android: 10+ (API 29), ARM64" />
</p>

<p align="center">
  <a href="https://github.com/bujji-boss/ARROW/releases/download/v1.2-orange/ARROW-1.2-Orange-GitHub-Android10.apk"><img src="docs/badges/download-button.svg" width="304" alt="Download ARROW APK" /></a>
</p>

[Direct APK link](https://github.com/bujji-boss/ARROW/releases/download/v1.2-orange/ARROW-1.2-Orange-GitHub-Android10.apk) · [Release notes](https://github.com/bujji-boss/ARROW/releases/tag/v1.2-orange)

Android 10 (API 29) and newer · ARM64 · experimental test build · 17 MB.

Install the signed APK, then grant microphone and Accessibility permissions yourself if you want to use voice and supported phone actions. Existing ARROW 1.1 Orange installations can update in place using the same signing identity.

## Features

- Voice commands and supported app actions
- Orange visual theme and ARROW branding
- User-controlled microphone, Accessibility and Stop controls
- Cloud AI using your own supported provider key
- Payment and security protections

Actual feature availability depends on Android, the phone and individual apps. Physical Redmi 8 runtime has not been independently verified.

## Developer information

Package: `com.arrow.personal.orange` · source version code 244. Build using JDK 17, Android SDK platform 35 and build-tools 35.0.0: `./gradlew :app:assembleRelease`. An unsigned release is produced unless a signing configuration is provided. Never share your provider keys or signing credentials.

The signed 1.2 test APK was assembled from a verified earlier ARROW package. Full Gradle and real-device verification are pending. See [release changes](docs/ARROW-1.2-CHANGES.md) and [open-source credits](CREDITS.md).

## License

[GNU AGPL v3](LICENSE) · [Open-source credits](CREDITS.md) · [Third-party notices](THIRD_PARTY.md).
