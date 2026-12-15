# Changelog

[Deutsch](CHANGELOG.de.md)

## 0.1.3 — 2026-12-15
- Explicit app marker, embedded frames with external top-level navigation still blocked, configurable media autoplay.
- Optional local media volume and restoration; volume keys when delivered by Android; WebView version in settings.
- Client certificate and TLS protections unchanged. Android/Twitch device tests pending.

## 0.1.2 — 2026-12-11
- Friendlier light blue settings background, grouped white cards and improved contrast.
- Fixed Save button above the keyboard; Done also saves and dismisses the keyboard.
- Handle system bar and keyboard insets on modern Android; retain resize behavior on older versions.
- Signed release builds on main; debug builds restricted to developer.
- Updated bilingual documentation. Existing settings, screensaver and certificate behavior unchanged.

## 0.1.0 — 2026-12-11
- Double-tap to dismiss an interactive dream; Back handling.
- Remove standard path hint and helper; URLs remain unchanged.
- Foreground connection test with server-requested certificate selection, key validity check and HTTP/TLS diagnostics.
- Numbered release source; production signing and device verification still outstanding.

## 0.1.0-alpha.3 — 2026-12-11
- Build fixes: valid launcher resources and literal percentage text in both languages; Lint remains enabled.
- Native offline screen with clock, date, safe server origin, retry countdown and load timeout.
- Periodic same-origin reachability probe without reloading successful pages.
- Optional 1920 × 1080 proportional kiosk canvas, local landscape rotation, native layout, desktop identification and zoom.
- New geometric wolf/display icon with adaptive launcher variant.
- Existing OLED protection and client certificate handling retained.
- Real-device rendering, reachability and mTLS require verification.

## 0.1.0-alpha.2 — 2026-12-11
- Optional OLED pixel shifting every minute, without refreshing the webpage; enabled by default.
- Display URL guidance and explicit standard /infodisplay/ path helper, preserving query and fragment.
- Hide WebView scrollbars and overscroll effects.
- Show app version in settings.
- Updated bilingual documentation. Actual display route, scene playback and mTLS still require device verification.

## 0.1.0-alpha.1 — 2026-12-11
- Native fullscreen DreamService/WebView client, adapted from the MIT-licensed upstream.
- Configurable HTTP/HTTPS display URL, brightness and optional touch interaction.
- German and English settings and documentation.
- Android KeyChain client certificate selection for external HTTPS (mTLS), restricted to configured host and port; TLS validation remains enabled.
- Retry after main-page connection failures and HTTP 5xx; readable error screens.
- Gradle wrapper and developer debug APK CI with lint.
- Initial alpha; CI and Samsung hardware validation pending, no signed release.
