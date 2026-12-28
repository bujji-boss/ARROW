<p align="center"><img src="app/src/main/res/drawable-nodpi/arrow_logo.png" width="136" alt="ARROW Luxe logo" /></p>

# ARROW

**Adaptive Reasoning & Real-Time Operations Workspace**

A voice-driven Android assistant with a clean orange interface and the Luxe logo, designed for supported hands-free phone actions.

## Download ARROW

**Personal Edition** — use your own supported AI provider key.

<p align="center">
  <a href="https://github.com/bujji-boss/ARROW/releases/download/v1.3-luxe/ARROW-1.3-Luxe-Android10.apk"><img src="docs/badges/download.svg" width="114" alt="Download: signed APK, 17 MB" /></a>
  <a href="https://github.com/bujji-boss/ARROW/releases/tag/v1.3-luxe"><img src="docs/badges/version.svg" width="114" alt="Version: ARROW 1.3 Luxe" /></a>
  <img src="docs/badges/android.svg" width="114" alt="Android: 10+ (API 29), ARM64" />
</p>

<p align="center">
  <a href="https://github.com/bujji-boss/ARROW/releases/download/v1.3-luxe/ARROW-1.3-Luxe-Android10.apk"><img src="docs/badges/download-button.svg" width="304" alt="Download ARROW APK" /></a>
</p>

[Direct APK link](https://github.com/bujji-boss/ARROW/releases/download/v1.3-luxe/ARROW-1.3-Luxe-Android10.apk) · [Release notes](https://github.com/bujji-boss/ARROW/releases/tag/v1.3-luxe)

Android 10 (API 29) and newer · ARM64 · experimental test build · 17 MB.

Install the signed APK, then grant microphone and Accessibility permissions yourself if you want to use voice and supported phone actions. Existing ARROW 1.2 Orange installations can update in place using the same signing identity.

## Public Beta — no personal API key

**Separate app for new users** · Version 1.3 Public Beta · Android 10+ (API 29), ARM64.

<p align="center">
  <a href="https://github.com/bujji-boss/ARROW/releases/download/v1.3-public-beta/ARROW-Public-Beta-Android10.apk"><img src="docs/badges/download-button.svg" width="304" alt="Download ARROW Public Beta" /></a>
</p>

[Download Public Beta APK](https://github.com/bujji-boss/ARROW/releases/download/v1.3-public-beta/ARROW-Public-Beta-Android10.apk) · [Release notes and verified source](https://github.com/bujji-boss/ARROW/releases/tag/v1.3-public-beta)

Sign up with email, verify the message (check Spam), accept the privacy notice and sign in. No personal API key is needed. Cloud AI requires internet and has shared free quotas; once exhausted, it stops without paid fallback. The beta installs separately; the Personal APK above is unchanged. Physical Redmi 8 runtime and full in-app control are not yet verified.

## Features

- Voice commands and supported app actions
- Orange visual theme and ARROW branding
- User-controlled microphone, Accessibility and Stop controls
- Cloud AI using your own supported provider key
- Payment and security protections

Actual feature availability depends on Android, the phone and individual apps. Physical Redmi 8 runtime has not been independently verified.

## Developer information

Package: `com.arrow.personal.orange` · version code 244. Build using JDK 17, Android SDK platform 35 and build-tools 35.0.0: `./gradlew :app:assembleRelease`. An unsigned release is produced unless a signing configuration is provided. Never share your provider keys or signing credentials.

The signed 1.3 test APK was assembled from a verified earlier ARROW package. Full Gradle and real-device verification are pending. See [release changes](docs/ARROW-1.3-CHANGES.md) and [open-source credits](CREDITS.md).

## License

[GNU AGPL v3](LICENSE) · [Open-source credits](CREDITS.md) · [Third-party notices](THIRD_PARTY.md).
