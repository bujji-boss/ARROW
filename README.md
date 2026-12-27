# ARROW

**Adaptive Reasoning & Real-Time Operations Workspace**

An independently branded, orange-themed Android voice assistant, adapted from the open-source SpaceJump project for Android 10 (API 29). ARROW can interpret speech and use user-authorized Android Accessibility for supported actions. It requires the relevant Android permissions; protected screens and confirmation controls remain in place. Cloud AI requires the user’s own supported provider key. Capabilities depend on the phone, apps, and provider.

## Current test version

- ARROW 1.2 Orange · Android 10+ · ARM64
- Package: `com.arrow.personal.orange`, version code 243
- In-app **Settings → Open-source credits** links to this repository.
- This is an experimental release. APK signature, package and resource checks are separate from real-device verification; Redmi 8 runtime is not yet verified.

## Build from source

Install JDK 17, Android SDK platform 35 and build-tools 35.0.0. In the project directory, run `./gradlew :app:assembleRelease`. The source is configured to produce an unsigned release unless you supply your own signing configuration. Never share provider keys or signing credentials. The personal signed test APK is not a Google Play release.

The 1.1 and 1.2 personal test APKs were produced by rebuilding the previously compiled ARROW package with a resource/code patch. A fresh Gradle build was blocked by unavailable dependency network access; no Gradle test pass is claimed for 1.2. Source, original license and notices are supplied here to allow independent builds. Historical upstream CI scripts are preserved in `docs/upstream-ci` as documentation, not enabled workflows.

## Open-source credits and license

ARROW is an independent modification of [SpaceJump](https://github.com/ManiraM-1/spacejump) by ManiraM-1, upstream build 139 (commit `f7e933eb9c7a7de8945d551be370243a1bc91a53`). The upstream author is credited; ARROW is not the official SpaceJump app. The original reserved SpaceJump brand artwork is not included in this fork; ARROW uses distinct artwork.

Code and modifications are distributed under the [GNU Affero General Public License v3](LICENSE). See [Third-party notices](THIRD_PARTY.md) and [upstream name and artwork terms](NAME_AND_ART.md).
