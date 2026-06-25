# Die Werwölfe vom Elbetal

Dieses Repository enthält den Quellcode und die Dokumentation für das Spiel **Die Werwölfe vom Elbetal**, basierend auf der Spielanleitung von Anne-Marie Leiblich.

Das Projekt besteht aus zwei Hauptkomponenten:
1. **Android-App (Spielleiter-Ansicht)**: Eine Jetpack Compose Anwendung zur Verwaltung und Durchführung der Spielrunden durch den Spielleiter.
2. **Web-App (Spieler-Ansicht)**: Eine Vanilla HTML5/CSS/JS-Anwendung für Smartphones, die Echtzeit-Synchronisation (über Firebase) nutzt, damit Spieler ihre Rollen verdeckt einsehen können.

---

## 📖 Dokumentation

Die Dokumentation des Projekts ist in folgende Bereiche gegliedert:

### 🎮 Spieldesign & Regeln
*   [Spielkonzept & Rollenübersicht](doc/design/game_design.md): Detaillierte Auflistung aller guten/bösen Rollen, deren Fähigkeiten und der vorgeschlagenen Aufrufreihenfolge in der Nacht.

### 🏗️ Technische Dokumentation
*   [Architektur & Code-Style](doc/technical/architecture.md): Entwicklungsrichtlinien (Immutability, ViewModels, Sichtbarkeiten) für das Kotlin-Projekt.
*   [Firebase Multiplayer & Web-App](doc/technical/multiplayer.md): Beschreibung des Synchronisationsmodells (Firestore), der Datenstrukturen und der Funktionsweise der Web-App.

### 📝 Architecture Decision Records (ADR)
*   [ADR 001: Combined Night Action Overview](doc/adr/001-night-screen-interaction.md): Entscheidung zur flexiblen Gestaltung des Nacht-Bildschirms für den Spielleiter.

### 📈 Verlauf
*   [Changelog](CHANGELOG.md): Verlauf aller nennenswerten Änderungen am Projekt.
