# WorkingprofileAndroid

Native Android-App, die ein **Android-Arbeitsprofil als Sandbox für die offizielle WhatsApp-Business-App** einrichtet und WhatsApp Business aus dem persönlichen Profil heraus starten kann.

## Funktionsumfang

- Einrichtung eines verwalteten Android-Arbeitsprofils über den Systemdialog
- Aktivierung des Play Stores und der erforderlichen Google-Systemdienste im neuen Profil
- Installation der offiziellen WhatsApp-Business-App über den Play Store im Arbeitsprofil
- Start von WhatsApp Business oder der Sandbox-App über `LauncherApps`
- Deutsche Oberfläche mit Status, Einrichtungsschritten und Konto-Warnung

Nachrichten lesen und Textantworten schreiben erledigt ausschließlich die offizielle WhatsApp-Business-App. Diese App enthält keinen WhatsApp-Client und keine eigene Chat-Oberfläche.

## Wichtiger Hinweis zum selben Konto

Vor der Registrierung der bisherigen Nummer in der Sandbox muss in der vorhandenen WhatsApp-Business-Installation ein Backup erstellt werden.

Die Registrierung im Arbeitsprofil kann die bisherige primäre Installation abmelden. Der lokale Chatverlauf wird nicht automatisch von einer Installation in die andere kopiert. Ob ein vorhandenes Backup im Arbeitsprofil wiederhergestellt werden kann, hängt von der WhatsApp-Version, dem verwendeten Google-Konto und den damaligen Backup-Einstellungen ab. Ein paralleler Betrieb desselben Kontos auf beiden Installationen ist nicht zugesichert.

## Voraussetzungen

- Android 11 oder neuer
- Geräteunterstützung für verwaltete Profile (`FEATURE_MANAGED_USERS`)
- Play Store und ein im Arbeitsprofil zulässiges Google-Konto
- Offizielle App `com.whatsapp.w4b` aus dem Play Store
- Internetverbindung für Provisioning, Play Store und WhatsApp

Manche Hersteller oder Geräteverwaltungssysteme deaktivieren die Erstellung zusätzlicher Arbeitsprofile. Ein bereits vorhandenes Arbeitsprofil eines anderen Device Policy Controllers kann nicht übernommen werden.

## Build

Vorausgesetzt werden JDK 17 und Android SDK 35.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Die Debug-APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`. Für die Installation auf ein verbundenes Gerät:

```bash
./gradlew installDebug
```

## APK aus GitHub Actions herunterladen

Der Workflow `.github/workflows/android-build.yml` läuft bei Pull Requests, bei Pushes auf `main` und über einen manuellen Start. Nach einem erfolgreichen Lauf findest du die APK so:

1. Im Repository **Actions** öffnen und den Workflow **Android Build** auswählen.
2. Den gewünschten erfolgreichen Lauf öffnen.
3. Unter **Artifacts** die Datei `app-debug.apk` herunterladen. Dafür ist eine GitHub-Anmeldung erforderlich.

Das Artifact ist eine Debug-APK zum Testen und nicht für eine Veröffentlichung im Play Store bestimmt. Es bleibt 14 Tage verfügbar.

## Einrichtung auf dem Gerät

1. App im persönlichen Profil installieren und öffnen.
2. In der bisherigen WhatsApp-Business-App ein Backup erstellen.
3. **Sandbox einrichten** auswählen und dem Android-Systemdialog folgen.
4. Die App anschließend über **Arbeitsprofil öffnen** oder direkt im Arbeitsprofil öffnen. Das funktioniert unabhängig davon, ob der Launcher einen Arbeits-Tab anzeigt.
5. **WhatsApp Business installieren** auswählen und den Anmeldeschritten im Play Store folgen.
6. Die offizielle WhatsApp-Business-App installieren und die gewünschte Nummer registrieren.
7. Nachrichten in WhatsApp Business lesen und dort mit Text antworten.

Ist das Arbeitsprofil pausiert, aktiviere es in den Arbeitsprofil-Einstellungen oder im Arbeits-Tab des Launchers. Danach kann die App über **Status aktualisieren** den neuen Zustand erkennen.

## Datenschutz und Berechtigungen

Das Manifest fordert keine Laufzeitberechtigungen und insbesondere keinen Zugriff auf Telefonspeicher, Kontakte, SMS, Benachrichtigungen oder Bedienungshilfen an. Es besitzt auch keine Internetberechtigung; Netzwerkzugriffe erfolgen durch den Play Store und WhatsApp Business selbst.

Die Device-Admin-Komponente wird von Android benötigt, damit die App das Arbeitsprofil erstellen und als Profile Owner verwalten kann. Es werden keine Geräteverwaltungsrichtlinien wie Sperren, Kamera deaktivieren oder Daten löschen deklariert. Als Profile Owner besitzt die App innerhalb des Arbeitsprofils dennoch privilegierte Systemrechte; der Quelltext sollte deshalb vor der Installation geprüft werden.

## Grenzen

- Keine Übernahme oder Synchronisation eines lokalen WhatsApp-Chatverlaufs durch diese App
- Kein gleichzeitiger Betrieb desselben WhatsApp-Kontos auf beiden Installationen zugesichert
- Keine Umgehung von WhatsApp-Registrierungs-, Sicherheits- oder Nutzungsregeln
- Keine Verwendung inoffizieller WhatsApp-APIs, modifizierter APKs oder Accessibility-Auslese
- Herstellerabhängige Provisioning-Einschränkungen möglich

## Technische Grundlage

- [Android Enterprise: Device Policy Controller erstellen](https://developer.android.com/work/dpc/build-dpc)
- [Android-Referenz: `LauncherApps`](https://developer.android.com/reference/android/content/pm/LauncherApps)
- [Android-Referenz: `DevicePolicyManager`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)
