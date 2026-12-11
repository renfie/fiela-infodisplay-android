# Changelog

[Deutsch](CHANGELOG.de.md)

## 0.1.0-alpha.1 — 2026-12-11
- Native fullscreen DreamService/WebView client, adapted from the MIT-licensed upstream.
- Configurable HTTP/HTTPS display URL, brightness and optional touch interaction.
- German and English settings and documentation.
- Android KeyChain client certificate selection for external HTTPS (mTLS), restricted to configured host and port; TLS validation remains enabled.
- Retry after main-page connection failures and HTTP 5xx; readable error screens.
- Gradle wrapper and developer debug APK CI with lint.
- Initial alpha; CI and Samsung hardware validation pending, no signed release.
