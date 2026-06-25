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

* **[`FirebaseService.kt`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/data/FirebaseService.kt)**: Kapselt die Firestore-Kommunikation. Verwaltet anonyme Anmeldung, Raumerstellung, Abonnieren von Spielerbeitritten und Zuweisen von Rollen.
* **[`GameViewModel.kt`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/viewmodel/GameViewModel.kt)**: Bindet die Firebase-Events in den Lebenszyklus des Spiels ein (z. B. Starten des Spiels schreibt Rollen, Statusänderungen werden live synchronisiert).
* **[`ParticipantScreen.kt`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/app/src/main/java/com/github/henry1986/elbtal/ui/screens/ParticipantScreen.kt)**: Ermöglicht das Erstellen/Schließen einer Firebase-Lobby über eine UI-Karte im oberen Bereich.

---

## 🌐 Web-App (Spieler)

Die Web-App befindet sich im Ordner **[`webapp/`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/webapp)**.
Da auf dem System kein Node.js installiert ist, ist dies eine **Vanilla HTML5/CSS/JS-Anwendung**, um Overhead zu vermeiden.

* **[`index.html`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/webapp/index.html)**: Beinhaltet den Login-Screen, den Warteraum (Lobby) und den Spielbildschirm.
* **[`style.css`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/webapp/style.css)**: Implementiert das dunkle Werwolf-Theme sowie den 3D-Karten-Flip-Effekt.
* **[`app.js`](file:///home/mheinrich/Software/AntigravityProjects/elbtalWerwolf/webapp/app.js)**: Regelt die Anmeldung und abonniert Änderungen der Lobby und des eigenen Spielerprofils über die Firebase CDN-Bibliotheken.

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
   Die Web-App kann weltweit kostenlos über Firebase Hosting bereitgestellt werden:
   * Einloggen:
     ```bash
     npx firebase-tools login
     ```
   * Deployen:
     ```bash
     npx firebase-tools deploy --only hosting
     ```
   * URL: [https://elbtalwerwolf.web.app](https://elbtalwerwolf.web.app)
4. **Spielablauf**:
   * Öffne die Android-App, gehe auf "Teilnehmer" und tippe auf "Lobby Erstellen".
   * Tritt mit dem angezeigten Code in der Web-App (lokal oder online) bei.

