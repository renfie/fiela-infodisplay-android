# Änderungsprotokoll

[English](CHANGELOG.md)

## 0.1.3 — 2026-12-15
- Eindeutige App-Kennung, eingebettete Frames bei weiterhin gesperrter Fremd-Hauptnavigation, Medien-Autoplay konfigurierbar.
- Optionale lokale Medienlautstärke und Wiederherstellung; Lautstärketasten soweit vom System zugestellt; WebView-Version in Einstellungen.
- Clientzertifikat und TLS-Schutz unverändert. Android-/Twitch-Praxistest ausstehend.

## 0.1.2 — 2026-12-11
- Freundlicher hellblauer Einstellungshintergrund, weiße gruppierte Karten und bessere Kontraste.
- Feste Speichern-Schaltfläche oberhalb der Tastatur; Fertig-Taste speichert und schließt die Tastatur.
- Berücksichtigung von Systemleisten und Tastatur auf neueren Android-Versionen; Größenanpassung auf älteren Geräten.
- Signierte Releases auf main; Debug-Builds ausschließlich auf developer.
- Zweisprachige Dokumentation aktualisiert. Bestehende Einstellungen, Bildschirmschoner und Zertifikatsverhalten bleiben unverändert.

## 0.1.0 — 2026-12-11
- Doppeltipp beendet den interaktiven Bildschirmschoner; Zurück-Taste behandelt.
- Standardpfad-Hinweis und Schaltfläche entfernt; URL bleibt unverändert.
- Verbindungstest im Vordergrund mit Zertifikatsauswahl anhand der Serveranfrage, Gültigkeitsprüfung und HTTP-/TLS-Diagnose.
- Nummerierter Release-Quellstand; Produktionssignatur und Geräteprüfung noch ausstehend.

## 0.1.0-alpha.3 — 2026-12-11
- Build-Korrekturen: gültige Launcher-Ressourcen und ausgeschriebene Prozentangaben in beiden Sprachen; Lint bleibt aktiviert.
- Native Offline-Anzeige mit Uhrzeit, Datum, Server-Herkunft ohne Schlüssel, Wiederverbindungs-Countdown und Lade-Timeout.
- Regelmäßige Erreichbarkeitsprüfung ohne Neuladen erreichbarer Seiten.
- Optionale proportionale 1920 × 1080-Kioskfläche, lokale Querformatdrehung, natives Layout, Desktop-Kennung und Zoom.
- Neues geometrisches Wolf-/Display-App-Symbol mit adaptivem Launcher-Icon.
- OLED-Einbrennschutz und Client-Zertifikate bleiben erhalten.
- Darstellungs-, Erreichbarkeits- und mTLS-Tests auf echten Geräten ausstehend.

## 0.1.0-alpha.2 — 2026-12-11
- Optionaler OLED-Einbrennschutz durch minütliche Pixelverschiebung ohne Seiten-Neuladen, standardmäßig aktiv.
- Hinweise zur Anzeige-URL und Schaltfläche für den Standardpfad /infodisplay/ unter Beibehaltung von Query und Fragment.
- Scrollbalken und Overscroll-Effekte der WebView ausgeblendet.
- Versionsanzeige in den Einstellungen.
- Zweisprachige Dokumentation aktualisiert. Tatsächlicher Anzeigepfad, Szenenwechsel und mTLS noch am Gerät zu prüfen.

## 0.1.0-alpha.1 — 2026-12-11
- Nativer Vollbild-Bildschirmschoner via DreamService/WebView auf Basis des MIT-lizenzierten Ursprungsprojekts.
- Einstellbare HTTP-/HTTPS-Anzeigeadresse, Helligkeit und optionale Touch-Bedienung.
- Deutsche und englische Einstellungen sowie Dokumentation.
- Android-KeyChain-Auswahl für Client-Zertifikate (mTLS), beschränkt auf konfigurierten Host und Port; TLS-Prüfung bleibt aktiv.
- Wiederverbindung nach Ladefehlern der Hauptseite und HTTP 5xx; verständliche Fehleranzeigen.
- Gradle-Wrapper und automatischer Debug-APK-Build inklusive Lint im developer-Zweig.
- Erste Alpha; CI- und Samsung-Gerätetest ausstehend, kein signiertes Release.
