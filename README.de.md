# Fiela InfoDisplay Android

[English](README.md) | [Änderungen](CHANGELOG.de.md) | [Changelog](CHANGELOG.md)

Nativer Android-Bildschirmschoner (DreamService) für den vorhandenen Fiela-InfoDisplay-Server. Version 0.1.3. Geräteprüfung von Touch-Bedienung und mTLS steht noch aus.

## Twitch und Medien
Die App meldet sich auch im Desktop-Modus als FielaInfoDisplay. Eingebettete HTTPS-Frames sind möglich; Navigation der Hauptseite und Clientzertifikat bleiben auf die konfigurierte Herkunft beschränkt. Für InfoDisplay PHP 1.8.3 empfohlen. Medien-Autoplay ist standardmäßig erlaubt, Lautstärke beim Start optional (Standard aus). Die vorherige Lautstärke wird auf Wunsch wiederhergestellt, sofern sie nicht extern geändert wurde. Android kann Lautstärketasten vor der App abfangen; Twitch kann weiterhin eine Benutzeraktion verlangen. WebView-Version in Einstellungen ab Android 8. Gerätetest ausstehend.

## Einrichtung
1. Die signierte APK unter [Releases](https://github.com/renfie/fiela-infodisplay-android/releases) herunterladen und installieren. Testbuilds bleiben im Entwicklerzweig über Actions verfügbar.
2. Die tatsächliche Anzeige-URL eintragen, nicht die API- oder Admin-Adresse. HTTP im vertrauenswürdigen Heimnetz und HTTPS werden unterstützt. Keine fest hinterlegte Serveradresse oder Zugangsdaten.
3. Über die feste Schaltfläche oberhalb der Tastatur oder die Fertig-Taste der Tastatur speichern und Android-Bildschirmschoner öffnen, Fiela InfoDisplay auswählen. Falls vorhanden, Start beim Laden einstellen.
4. Strom anschließen und automatischen Bildschirm-Timeout abwarten. Bei deaktivierter Touch-Bedienung beendet Berührung die Anzeige; ansonsten Doppeltipp, Zurück oder Ein/Aus verwenden.

Mindestanforderung laut Projektkonfiguration Android 5. Die Funktion auf echten Geräten, insbesondere Samsung One UI und Android 12, ist noch zu testen. Manuelles Ausschalten startet den Bildschirmschoner gegebenenfalls nicht.

## Anzeige-URL und OLED-Einbrennschutz
Die vollständige Kiosk-Anzeigeadresse einschließlich eines eventuell benötigten Anzeige-Schlüssels verwenden. Die Adresse wird nicht umgeschrieben. Anzeige-Schlüssel nicht in Issues oder Protokollen veröffentlichen.

Die optionale Pixelverschiebung (standardmäßig aktiv) bewegt die gesamte Anzeige jede Minute innerhalb eines Sicherheitsrands von 6 dp, ohne die Webseite neu zu laden. Für eine randlose Darstellung abschalten. Scrollbalken werden ausgeblendet; Layout und Szenenwechsel bleiben Aufgabe des Servers. Der Schutz vermindert das OLED-Einbrennrisiko, garantiert aber keine vollständige Vermeidung. Niedrige Helligkeit und Display-Pausen sind weiterhin wichtig.

## Darstellungsmodi und Offline-Anzeige
Der standardmäßig aktive 16:9-Kioskmodus vermisst die WebView mit einer virtuellen Fläche von 1920 × 1080 CSS-Pixeln (dichteangepasst) und skaliert sie proportional auf das Display. Im Hochformat kann die Fläche lokal ins Querformat gedreht werden, ohne die Systemausrichtung zu erzwingen. Für das native responsive Layout den Kioskmodus ausschalten. Desktop-Browser-Kennung und Zoom von 80–120 % sind optional. Bei 100 % bleibt die Fläche vollständig sichtbar, gegebenenfalls mit schwarzen Balken; höhere Zoomstufen können Ränder abschneiden. Der tatsächliche Viewport hängt auch von der Webseite und WebView ab.

Die Offline-Anzeige enthält lokale Uhrzeit, Datum, Server-Herkunft (ohne Anzeige-Schlüssel), Fehlergrund und bei Netzwerk-/5xx-Fehlern einen 15-Sekunden-Countdown. Alle 20 Sekunden wird die geladene Seite per HEAD-Anfrage in derselben WebView-TLS-Sitzung geprüft. Bei Fehlern erfolgt ein neuer Ladeversuch. TLS-Vertrauensfehler und fehlende Client-Zertifikate erfordern eine Korrektur in den Einstellungen. Server und Szenen bleiben unverändert.

## Externer Zugriff mit Client-Zertifikat (mTLS)
Persönliches PKCS#12-Zertifikat (.p12/.pfx) mit privatem Schlüssel über Androids Systemeinstellungen im Benutzer-Zertifikatsspeicher installieren. HTTPS-Anzeigeadresse in der App speichern, Client-Zertifikat auswählen und den Android-KeyChain-Dialog bestätigen. Die Auswahl ist an HTTPS-Host und Port gebunden und wird bei Adresswechsel auf eine andere Herkunft gelöscht. Die App speichert weder privaten Schlüssel noch Zertifikatsdatei. Bei fehlendem Zertifikat die Anzeige verlassen und die Auswahl in der App nachholen. Über Verbindung / Client-Zertifikat testen kann Android anhand der tatsächlichen TLS-Anfrage ein Zertifikat auswählen; HTTP- und TLS-Fehler werden angezeigt. Nach Erneuerung des Zertifikats Auswahl löschen und erneut testen.

Die TLS-Serverprüfung bleibt aktiv. Hostname und Vertrauenskette müssen stimmen; eine private CA kann zusätzliche Vertrauenskonfiguration erfordern, die diese Version noch nicht bietet. Weiterleitungen auf andere Herkünfte werden blockiert. HTTP nur in vertrauenswürdigen Netzen verwenden.

## Entwicklung
- developer: Debug-APK über GitHub Actions
- main: ausschließlich signierte Releases
- Der Workflow Signed Android release auf main veröffentlicht eine APK und SHA-256-Prüfsumme nur mit konfiguriertem eigenem Signaturschlüssel; Actions-Debug-APKs sind nicht produktiv signiert.
- Szenen und Inhalte verbleiben auf dem Server. Wiederverbindung nach Netzwerkfehlern beim Laden der Hauptseite und HTTP 5xx; Live-Verbindungen einer bereits geladenen Seite verwaltet die Webseite. Zentrale Geräteverwaltung folgt separat.

## Release-Signatur
Unter den Actions-Secrets des Repositorys `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` und `ANDROID_KEY_PASSWORD` hinterlegen. Einen eigenen gesicherten Signaturschlüssel verwenden und nie einchecken. Der Release-Workflow auf main startet bei Versionsänderungen oder manuell; fehlende Secrets führen zu einer eindeutigen Fehlermeldung. Bei der ersten produktiv signierten Installation muss gegebenenfalls die Debug-App deinstalliert werden. Einstellungen vorher notieren.

## Lizenz
MIT. Technische Grundlage: [ExtTrace/web-screensaver-android](https://github.com/ExtTrace/web-screensaver-android). Siehe LICENSE und THIRD_PARTY_NOTICES.md.
