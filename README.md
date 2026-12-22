# Verkaufsautomat

Mehrschichtige, threadsichere Java-Anwendung zur Verwaltung eines Verkaufsautomaten mit begrenzter Kapazität für Kuchen und Hersteller\*innen. Das Projekt umfasst eine entkoppelte Geschäftslogik, ein event-basiertes CLI, eine JavaFX-GUI, Persistenz (JOS/JBP), Client-Server-Netzwerkbetrieb (TCP/UDP) sowie drei Nebenläufigkeitssimulationen.

---

## Features

* **Geschäftslogik (GL):** Verwaltung von Hersteller\*innen (eindeutige Namen) und Kuchen (`Kremkuchen`, `Obstkuchen`, `Obsttorte`) mit automatischer Fachnummern- und Einfügedatumsvergabe, Kapazitätsprüfung, Haltbarkeitsberechnung, Inspektionsdatum und Allergenverwaltung (`Gluten`, `Erdnuss`, `Haselnuss`, `Sesamsamen`).
* **Event-basiertes CLI:** Zustandsbasierte Konsole (Einfüge-, Anzeige-, Änderungs-, Lösch- und Persistenzmodus) mit zwei Beobachtern (Observer):
  1. Warnung bei Überschreitung von **90 % der Kapazität**.
  2. Benachrichtigung bei **Änderung der vorhandenen Allergene**.
* **Alternativ konfiguriertes CLI:** Separater Einstiegspunkt, bei dem rein über die Listener-/Handler-Konfiguration zwei Funktionen (*hier konkret eintragen, z. B. Löschen von Hersteller\*innen und Auflisten der Allergene*) deaktiviert sind und nur ein Beobachter aktiv ist.
* **JavaFX-GUI:** Skalierbare Oberfläche mit vollständiger CRUD-Funktionalität, Sortierung nach Fachnummer, Hersteller\*in, Inspektionsdatum und verbleibender Haltbarkeit, Tausch der Fachnummer per **Drag & Drop** sowie nicht-blockierendem (nebenläufigem) Einfügen.
* **Persistenz (I/O):** Speichern und Laden des Zustands der Geschäftslogik über **JOS** (Java Object Serialization) oder **JBP** (JavaBeans Persistence).
* **Netzwerk (TCP & UDP):** Trennung von CLI und Geschäftslogik in eigene Prozesse mit Unterstützung mehrerer konkurrierender Clients. Bei UDP werden Paketverlust und geänderte Paketreihenfolge abgefangen.
* **Simulationen:** Drei mehrthreadige Simulationen zum Nachweis der Thread-Sicherheit der Geschäftslogik.

---

## Voraussetzungen & Einrichtung

* **IDE:** IntelliJ IDEA (reines IntelliJ-Projekt mit `.idea` und `*.iml`, ohne Gradle/Maven)
* **JDK:** JDK 25
* **Bibliotheken:**
  * Java-Standardbibliothek
  * JUnit 5 & Mockito (im Projektordner `artifacts/`)
  * Globale Library `JavaFX` (Einrichtung gemäß `gui/JavaFX.md`)

### Projekt bauen & starten
1. Projekt in IntelliJ IDEA öffnen.
2. Über `Build > Rebuild Project` kompilieren (inkl. Tests).
3. Die gewünschte Startklasse direkt aus `belegProg3/src` (Default-Package) ausführen.

---

## Architektur & Module

Die Anwendung folgt einer zyklenfreien Schichtenarchitektur über IntelliJ-Module:

* `belegProg3` – Verbindet alle Module und enthält sämtliche `main`-Methoden im Default-Package.
* `contract` – Gemeinsame Interfaces für die verwalteten Objekte.
* `domainLogic` – Thread-sichere Geschäftslogik.
* `cli` – Zustandsbasierte Konsolenoberfläche inkl. Event-Handling und Observer.
* *Weitere Module (GUI, Simulation, I/O, Net)* – Sauber nach Zuständigkeit getrennt.

Produktivcode liegt jeweils in `src` (*Sources*), Unit-Tests liegen getrennt in `tst` (*Test Sources*).

---

## Startvarianten

Alle Einstiegspunkte befinden sich im Default-Package von `belegProg3/src`:

| Variante | Programmargumente | Beschreibung |
| :--- | :--- | :--- |
| **CLI (lokal)** | `[Kapazität]` | Startet das CLI mit lokaler Geschäftslogik |
| **CLI (Netzwerk)** | `[TCP\|UDP]` | Verbindet das CLI als Client mit einem laufenden Server |
| **CLI (alternativ)** | `[Kapazität]` | Reduzierte Konfiguration (weniger Funktionen, 1 Observer) |
| **GUI** | *(keine)* | Startet die JavaFX-Anwendung |
| **Server** | `[TCP\|UDP] [Kapazität]` | Startet den Server mit gemeinsamer Geschäftslogik |
| **Simulation 1** | `[Kapazität]` | 1 Produzent & 1 Konsument (ohne `wait/notify`) |
| **Simulation 2** | `[Kapazität] [n]` | _n_ Produzenten & _n_ Konsumenten inkl. Observer-Ausgabe |
| **Simulation 3** | `[Kapazität] [n] [Intervall ms]` | Produzenten, Konsumenten, Updater & periodische Ausgabe (`wait/notify`) |

---

## CLI-Bedienung

Jeder Befehl wird mit `Enter` bestätigt.

### Modus-Wechsel
| Befehl | Modus |
| :--- | :--- |
| `:c` | Einfügemodus (Create) |
| `:r` | Anzeigemodus (Read) |
| `:u` | Änderungsmodus (Update) |
| `:d` | Löschmodus (Delete) |
| `:p` | Persistenzmodus (Persistence) |
| `:x` | Anwendung beenden |

### Befehle je Modus
* **`:c` Einfügen:**
  * `[H-Name]` – Hersteller\*in anlegen
  * `[Sorte] [H-Name] [Preis] [Nährwert] [Haltbarkeit] [Allergene oder ,] [[Obstsorte]] [[Kremsorte]]` – Kuchen einfügen  
    *Beispiele:*
    ```text
    Kremkuchen Alice 4,50 386 36 Gluten,Erdnuss Butter
    Obsttorte Bob 7,50 632 24 Gluten Apfel Sahne
    ```
* **`:r` Anzeigen:**
  * `hersteller` – Alle Hersteller\*innen mit Anzahl ihrer Kuchen
  * `kuchen [[Kuchensorte]]` – Alle Kuchen (optional gefiltert) mit Fachnummer, Inspektionsdatum und verbleibender Haltbarkeit in Sekunden
  * `allergene [i|e]` – Enthaltene (`i`) bzw. nicht enthaltene (`e`) Allergene
* **`:u` Ändern:**
  * `[Fachnummer]` – Inspektionsdatum auf den aktuellen Zeitpunkt setzen
* **`:d` Löschen:**
  * `[H-Name]` – Hersteller\*in löschen
  * `[Fachnummer]` – Kuchen entfernen
* **`:p` Persistenz:**
  * `save [JOS|JBP]` – Zustand im Ausführungsverzeichnis speichern
  * `load [JOS|JBP]` – Zustand aus dem Ausführungsverzeichnis laden

---

## Tests

Alle Tests sind als JUnit-5-Tests (teilweise mit Mockito) in den `tst`-Ordnern der jeweiligen Module umgesetzt und können direkt über IntelliJ IDEA (*Run All Tests* / *Run with Coverage*) ausgeführt werden.