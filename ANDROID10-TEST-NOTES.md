# Private Android 10 compatibility test for SpaceJump build 139

This source preserves the user's upstream build 139 and targets Android 10/API 29
as the minimum; Android 11+ still uses the original modern APIs. This is an
unofficial personal test, not an official SpaceJump release; no distribution
or public branding rights are claimed. See LICENSE and NAME_AND_ART.md.

Changes:
- Use API 29 real display dimensions for accessibility, payment scans and UI
  layout, rather than API 30-only currentWindowMetrics.
- Keep the notification receiver private using the AndroidX API-compatible
  registration route, and use the API 29 foreground service type on that OS.
- Guard Android 11-only process-exit history; use a conservative local
  unclean-restart check on Android 10, keeping crash and payment shutoff.
- On Android 10, preserve the accessibility node tree when screenshot capture
  does not exist; do not fake an image or bypass consent. Screenshot-only app
  interactions remain limited on API 29. API 30+ screenshot code is unchanged.
- Keep text-entry and existing explicit Send handling; API 30-only keyboard
  enter is unavailable on API 29 and gives the existing error instead of a crash.
- Set version code 240 and a private compatibility test version name. Sign with
  the same test certificate as the earlier private manifest-only test (never the
  upstream certificate).

The original app's payment guard, password guard, consent and privacy controls
remain in place. Accessibility can still switch itself off for payment screens
and after errors: this is intentional. No root or Play Protect bypass.
The device must explicitly authorize accessibility and microphone.

Validation: 35 JVM tests for payment screen protection, split window handling,
access-off explanation and the API 29 unclean-restart rule passed. The new
Android10CompatTest.kt is intended for Robolectric API 29; it is not an actual
device test. Do not claim all original features work on Redmi 8 until observed
there.
