# ARROW Android 10 compatibility notes

ARROW 1.2 Orange is an experimental Android 10/API 29+ ARM64 release. The inherited Android 10 compatibility work avoids Android 11-only APIs where possible, preserves node-tree access when screenshots are unavailable, and retains payment, excluded-app, crash and consent protections. Some screenshot-only or keyboard actions remain unavailable on Android 10. Accessibility and microphone permissions require user consent. No root or Play Protect bypass is included.

The 1.2 test APK passed signature, manifest, resource and embedded URL checks. No new Gradle test or physical Redmi 8 runtime pass is claimed. For historical compatibility changes see [technical history](docs/UPSTREAM-ANDROID10-TEST-NOTES.md), plus [release notes](https://github.com/bujji-boss/ARROW/releases/tag/v1.2-orange).
