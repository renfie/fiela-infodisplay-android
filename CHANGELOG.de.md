# Änderungsprotokoll

[English](CHANGELOG.md)

## 0.1.0-alpha.1 — 2026-12-11
- Nativer Vollbild-Bildschirmschoner via DreamService/WebView auf Basis des MIT-lizenzierten Ursprungsprojekts.
- Einstellbare HTTP-/HTTPS-Anzeigeadresse, Helligkeit und optionale Touch-Bedienung.
- Deutsche und englische Einstellungen sowie Dokumentation.
- Android-KeyChain-Auswahl für Client-Zertifikate (mTLS), beschränkt auf konfigurierten Host und Port; TLS-Prüfung bleibt aktiv.
- Wiederverbindung nach Ladefehlern der Hauptseite und HTTP 5xx; verständliche Fehleranzeigen.
- Gradle-Wrapper und automatischer Debug-APK-Build inklusive Lint im developer-Zweig.
- Erste Alpha; CI- und Samsung-Gerätetest ausstehend, kein signiertes Release.
