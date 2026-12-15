# Fiela InfoDisplay Android

[Deutsch](README.de.md) | [Changelog](CHANGELOG.md) | [Änderungen](CHANGELOG.de.md)

Native Android DreamService client for the existing Fiela InfoDisplay web server. Version 0.1.3. Device validation of touch and mutual TLS is still pending.

## Twitch and media
The app identifies itself even in desktop mode. Embedded HTTPS frames are allowed; top-level navigation and client certificates remain scoped to the configured origin. Recommended with InfoDisplay PHP 1.8.3. Media autoplay is allowed by default; setting the volume on start is opt-in. Previous volume may be restored unless changed externally. Android may intercept volume keys before the app; Twitch may still require interaction. WebView version shown on Android 8+. Device testing pending.

## Setup
1. Download the signed APK from [Releases](https://github.com/renfie/fiela-infodisplay-android/releases) and install it. Developer test builds remain available through Actions.
2. Enter the actual display page URL, not the API or admin URL. HTTP for trusted local networks and HTTPS are supported. No server URL or credentials are bundled.
3. Use the fixed Save settings button above the keyboard or the keyboard Done action to save settings, open Android screensaver settings, select Fiela InfoDisplay, and select charging if offered by the device.
4. Connect power and let the normal display timeout occur. Press Power or tap to exit in non-interactive mode; double-tap, Back or Power in interactive mode.

Android 5+ is the declared minimum; real device compatibility, especially Samsung One UI / Android 12, has not yet been verified. A manually switched-off screen may not start the screensaver.

## Display URL and OLED protection
Use the full kiosk page URL, including any required display key or fragment. The app does not rewrite the address. Never publish your display key in an issue or log.

Optional pixel shifting (enabled by default) moves the whole display every minute within a 6 dp safety margin without reloading the web page. Disable it for edge-to-edge output. Scrollbar indicators are hidden, but webpage layout and scene timing remain the server's responsibility. Pixel shifting reduces risk, not a guarantee against OLED burn-in. Use low brightness and screen-off periods.

## Display modes and offline screen
The default 16:9 kiosk mode measures the WebView at a virtual 1920 × 1080 CSS-pixel canvas (density adjusted), then fits it proportionally to the screen. Portrait devices can rotate the canvas locally, without forcing a system orientation. Disable kiosk mode for the native responsive layout. Optional desktop user agent and zoom from 80–120% are available. At 100% the canvas fits, with black bars when needed; higher zoom can crop. Actual viewport behavior depends on the website and WebView.

The offline screen shows local date/time, server origin (no display token), reason and a 15-second retry countdown on network/5xx failures. It also checks the loaded page every 20 seconds using same-origin HEAD requests in the existing WebView TLS session and retries on failure. TLS trust or missing client certificate errors require correction in settings. The server and its scene configuration are unchanged.

## External HTTPS with mutual TLS
Install a personal PKCS#12 (.p12/.pfx) client certificate including the private key in Android's user credential store using system settings. In the app save the HTTPS display URL, choose the client certificate, and approve Android's KeyChain chooser. Selection is scoped to the exact HTTPS host and port, reset when the origin changes; no private key or certificate file is stored by the app. If a certificate is needed but missing, exit and select it in settings. Use Test connection / client certificate to let Android choose a certificate based on the actual TLS request and show HTTP/TLS errors. After replacing a certificate, clear the selection and test again.

Server certificate validation is never bypassed. Use a valid hostname and a trusted server certificate; a private CA may require a separate trust configuration (not included in this version). Redirects to different origins are intentionally blocked. Do not use HTTP over untrusted networks.

## Development
- developer: debug APK builds with GitHub Actions
- main: signed releases only
- The Signed Android release workflow on main publishes an APK and SHA-256 checksum only when a dedicated signing key is configured; Actions debug APKs are not production-signed.
- Server scene configuration remains unchanged. Reconnect retries cover main-page network failures and HTTP 5xx; an already loaded page's live connection is managed by the web app. Separate device management is not included yet.

## Release signing
Configure repository Actions secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`. Use a dedicated backed-up signing key, never commit it. The main release workflow runs on a version change or manually; without secrets it fails with an explicit error. The first production-signed install may require uninstalling the debug app; record settings first.

## License
MIT. Based on [ExtTrace/web-screensaver-android](https://github.com/ExtTrace/web-screensaver-android). See LICENSE and THIRD_PARTY_NOTICES.md.
