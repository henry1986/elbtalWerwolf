# Firebase Multiplayer & Web-App Dokumentation

Dieses Dokument beschreibt die Architektur und Vorgehensweise für die Echtzeit-Synchronisation zwischen der Android-App (Spielleiter) und der Web-App (Spieler).

---

## 🏗️ Systemarchitektur

Das Spiel verwendet ein **Hybrid-Multiplayer-Modell** mit **Firebase Firestore** als Echtzeit-Brücke:

```
+-----------------------------------+
|  Android-App (Spielleiter)        | <--- ViewModel (Kotlin)
+-----------------------------------+
                 |
                 v (Echtzeit-Updates)
+-----------------------------------+
|  Firebase Cloud Firestore         |
+-----------------------------------+
                 ^
                 | (Echtzeit-Updates & Beitritte)
+-----------------------------------+
|  Web-App (Spieler auf Smartphones)| <--- Vanilla HTML/JS (CDN SDK)
+-----------------------------------+
```

### 1. Datenstruktur in Firestore

* **`/lobbies/{lobbyId}`** (Dokument für die Spielrunde, z.B. `1234`)
  * `id`: `String` (4-stelliger Code)
  * `phase`: `"SETUP" | "NIGHT" | "DAY" | "LYNCHING"`
  * `nightCount`: `Int`
  * `createdAt`: `Timestamp`
* **`/lobbies/{lobbyId}/players/{playerId}`** (Subcollection für angemeldete Spieler)
  * `name`: `String`
  * `roleId`: `String?` (z.B. `"WERWOLF"`, `"SEHERIN"`, wird vom Spielleiter gesetzt)
  * `status`: `"LEBENDIG" | "GEIST" | "TOT"`
  * `joinedAt`: `Timestamp`

---

## 📱 Android-App (Spielleiter)

* **[`FirebaseService.kt`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/data/FirebaseService.kt)**: Kapselt die Firestore-Kommunikation. Verwaltet Authentifizierung (Google und E-Mail/Passwort), Raumerstellung, Abonnieren von Spielerbeitritten und Zuweisen von Rollen.
* **[`GameViewModel.kt`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/viewmodel/GameViewModel.kt)**: Bindet die Firebase-Events in den Lebenszyklus des Spiels ein (z. B. Starten des Spiels schreibt Rollen, Statusänderungen werden live synchronisiert, Authentifizierungs-Status verwalten).
* **[`ParticipantScreen.kt`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/ui/screens/ParticipantScreen.kt)**: Ermöglicht das Erstellen/Schließen einer Firebase-Lobby über eine UI-Karte im oberen Bereich.
* **[`LoginScreen.kt`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/ui/screens/LoginScreen.kt)**: Der Login-Screen, der vor dem Hauptmenü geladen wird. Bietet sowohl Google Sign-In als auch E-Mail/Passwort-Registrierung/Anmeldung als Fallback für Emulatoren.

---

## 🔐 Spielleiter-Authentifizierung & Sicherheit

Um Missbrauch zu verhindern und Lobbies eindeutig ihrem Ersteller zuzuordnen, muss sich der Spielleiter in der Android-App authentifizieren:

1. **Google Sign-In (Primär):** Ermöglicht einen schnellen, sicheren Single Sign-On (SSO) auf physischen Geräten.
2. **E-Mail & Passwort (Fallback):** Dient als entwicklungsfreundliche Alternative für Emulatoren (da Google Play Services dort oft Telefonverifizierungs-Schleifen auslösen).
3. **Sicherheitsregeln & Besitzrechte:**
   * Jeder erstellten Lobby wird die `ownerUid` des Spielleiters hinzugefügt.
   * Firestore-Sicherheitsregeln können so validieren, dass nur der authentifizierte Besitzer (`request.auth.uid == resource.data.ownerUid`) Lobbies bearbeiten oder löschen darf.
   * Spieler auf der Web-App benötigen keine Authentifizierung (sie agieren anonym in Lobbies).

---

## 🌐 Web-App (Spieler)

Die Web-App befindet sich im Ordner **[`webapp/`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/webapp)**.
Da auf dem System kein Node.js installiert ist, ist dies eine **Vanilla HTML5/CSS/JS-Anwendung**, um Overhead zu vermeiden.

* **[`index.html`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/webapp/index.html)**: Beinhaltet den Login-Screen, den Warteraum (Lobby), den Spielbildschirm sowie die Liste aktiver offener Räume.
* **[`style.css`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/webapp/style.css)**: Implementiert das dunkle Werwolf-Theme sowie den 3D-Karten-Flip-Effekt.
* **[`app.js`](file:///home/mheinrich/AntigravityProjects/elbtalWerwolf/webapp/app.js)**: Regelt die Anmeldung und abonniert Änderungen der Lobby und des eigenen Spielerprofils über die Firebase CDN-Bibliotheken.

### ⚡ Komfort- und Resilienz-Funktionen der Web-App
1. **Sitzungs-Persistenz:** Spieler- und Lobby-IDs werden im `localStorage` gespeichert. Lädt ein Spieler die Seite neu, wird er automatisch wieder in die aktive Spielrunde eingebucht, ohne seinen Namen oder Code neu einzugeben.
2. **Direkt-Links / URL-Parameter:** Die Lobby- und Spieler-IDs werden an die URL angehängt (`?lobby=CODE&player=ID`). Dies ermöglicht das direkte Lesezeichen-Speichern oder Teilen von Links.
3. **Offene Räume (Public Lobbies):** Befindet sich der Spielleiter im Raum-Setup und hat die Sichtbarkeit der Lobby auf **Offen (PUBLIC)** gestellt, listet die Web-App diesen Raum unter *„Aktive offene Räume“* auf. Spieler können durch einen Klick dem Raum direkt beitreten (nur der Name muss noch ausgefüllt werden).
4. **Beitritts-Sperre (Locking):** Ist eine Lobby gesperrt, verweigert die Web-App den Beitritt mit einer entsprechenden Fehlermeldung.

### 👁️ Rollen-Sichtbarkeit (Sicherheit)
Auf dem Spielbildschirm ist die Rolle standardmäßig verdeckt. Spieler müssen die Karte **gedrückt halten (Touch & Hold)**, um ihre Rolle einzusehen. Sobald sie loslassen, wird die Rolle wieder unsichtbar, um Spicken zu verhindern.

---

## 🛠️ Lokales Testen & Weiterarbeiten

1. **Firebase Credentials**: 
   * Stelle sicher, dass die Datei `google-services.json` im Ordner `app/` liegt.
   * Wenn du auf einem neuen Rechner arbeitest, kopiere die Datei aus dem Backup-Pfad `/mnt/samsung/backup/google-services.json` in das `app/`-Verzeichnis.
2. **Web-App Hosten (Lokal)**:
   Starte einen lokalen Webserver im `webapp/`-Ordner:
   ```bash
   python3 -m http.server 8000
   ```
   Rufe [http://localhost:8000](http://localhost:8000) im Browser auf.
3. **Web-App Hosten (Produktion via Firebase Hosting)**:
   Die Web-App kann weltweit über Firebase Hosting bereitgestellt werden:
   * Deployen (autonom via isoliertem Service Account):
     ```bash
     GOOGLE_APPLICATION_CREDENTIALS=service-account.json npx firebase-tools deploy --only hosting
     ```
   * URL: [https://elbtalwerwolf.web.app](https://elbtalwerwolf.web.app)
4. **Spielablauf**:
   * Öffne die Android-App, gehe auf "Teilnehmer" und tippe auf "Lobby Erstellen".
   * Tritt mit dem angezeigten Code in der Web-App (lokal oder online) bei.

