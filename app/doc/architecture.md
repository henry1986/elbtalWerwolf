# Architektur & Code-Style

Dieses Dokument definiert die verbindlichen Richtlinien für die Entwicklung der ElbtalWerwolf App.

## Grundprinzipien

- **Immutability First:** 
    - Alle Datenklassen (`data class`) MÜSSEN ausnahmslos unveränderlich sein. 
    - Verwende ausschließlich `val` für Eigenschaften.
    - Sammlungen in Datenklassen sollten ebenfalls unveränderlich sein (z.B. `List` statt `MutableList`).

- **Zustandsänderungen:** 
    - Änderungen am Zustand werden ausschließlich über die `.copy()`-Funktion der Datenklassen realisiert.
    - Beispiel: `state.copy(players = newPlayers)`

- **State Management:** 
    - Verwende ein sauberes Unidirectional Data Flow (UDF) Pattern mit ViewModels. 
    - Das UI beobachtet den State und sendet Events/Aktionen an das ViewModel.
    - Das UI darf den State niemals direkt manipulieren.

- **Kapselung (Visibility):**
    - **Private First:** Verwende, wenn möglich, `private` anstelle von `public`. 
    - Interne Details eines ViewModels oder Modells sollten nach außen hin nicht sichtbar sein.
