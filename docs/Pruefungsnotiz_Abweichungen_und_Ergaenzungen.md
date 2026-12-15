# Leafuno – Prüfungsnotiz: Abweichungen und ergänzte Kriterien

**Arbeitsstand:** 15.12.2026  
**Zweck:** Diese Notiz hält Entscheidungen fest, bei denen die Implementierung von einer früheren Spezifikationsfassung abweicht, über deren Mindestumfang hinausgeht oder eine zuvor offene Regel konkretisiert. Sie ist eine Arbeitsgrundlage für die spätere Prüfungsdokumentation. Die jeweils aktuelle TechSpec bleibt für den verbindlichen Soll-Stand massgeblich.

## 1. Zusammenfassung

| Thema | Früherer bzw. ursprünglicher Stand | Umgesetzte Entscheidung | Status |
|---|---|---|---|
| IDs von Pflanzen und Standorten | Fortlaufende Nummer aus dem höchsten vorhandenen Wert plus eins | UUIDs als technische IDs | Entscheidung dokumentieren und TechSpec-Abgleich sicherstellen |
| Pflanzenartenkatalog | Schreiben in den aktiven Artenkatalog war als Platzhalter beschrieben | Default-Katalog wird beim ersten Start in eine Benutzerdatei übernommen; danach ist diese die aktive Quelle | Über die frühere Soll-Beschreibung hinaus umgesetzt |
| Katalog zurücksetzen | Kein eigener Reset-Ablauf beschrieben | Explizite Reset-Option mit Bestätigung und Schutz vor dem Entfernen verwendeter Arten | Ergänztes Kriterium |
| Standortbezeichnung | Raumname und genaue Bereichsbezeichnung wurden zunächst nicht eindeutig als Pflicht/optional behandelt | Standort-/Raumname erforderlich, Spotbezeichnung optional | Fachliche Präzisierung; TechSpec-Abgleich vor Abgabe prüfen |
| Giessberechnung | Formel und Implementierung enthalten Faktoren und Rundung | Faktorquelle und Rundungsregel waren in der Diskussion noch offen | Vor Prüfungsdokumentation fachlich festlegen |

## 2. IDs: UUID statt fortlaufender Nummer

**Frühere Regel:** In TechSpec-Kapitel 3.4 war vorgesehen, IDs fortlaufend aus dem höchsten vorhandenen Wert plus eins zu bilden.

**Umgesetzte Entscheidung:** Pflanzen und Standorte erhalten UUIDs als technische IDs.

**Begründung:** Wird der Datensatz mit der höchsten Nummer gelöscht, lässt sich der letzte vergebene Wert aus dem verbleibenden Bestand nicht mehr zuverlässig ableiten. Eine zusätzliche, dauerhaft gepflegte Zählervariable wäre nötig. UUIDs vermeiden diese Abhängigkeit vom aktuellen Bestand und erleichtern später getrennte oder parallele Datenquellen. Die ID ist eine technische Referenz; für Menschen ist der Pflanzenname aussagekräftiger und sollte in der Oberfläche im Vordergrund stehen.

**Auswirkung:** Die ID ist nicht fortlaufend und nicht als Anzeige- oder Sortierreihenfolge gedacht. Bestehende gespeicherte Datensätze müssen bei einem Wechsel auf UUIDs erhalten oder kontrolliert migriert werden.

**Prüfpunkt:** In der endgültigen TechSpec muss dieselbe UUID-Regel stehen wie im Code. Falls ältere Fassungen noch die Aufzähllogik nennen, wird diese Abweichung in der Abgabe als bewusste Architekturentscheidung begründet.

## 3. Aktiver Artenkatalog

**Früherer Stand:** SFA-01 beschrieb eigene Pflanzenarten, während das Schreiben in den aktiven Artenkatalog in der Spezifikation noch als Platzhalter bezeichnet war.

**Umgesetzte Ergänzung:**

- Beim ersten Start wird der mitgelieferte Artenkatalog in die Benutzerdaten kopiert, sofern dort noch keine Katalogdatei vorhanden ist.
- Bei späteren Starts wird die Benutzerdatei verwendet; der Default-Katalog wird nicht bei jedem Start erneut darübergelegt.
- Eine vorhandene, aber beschädigte Benutzerdatei wird nicht stillschweigend durch die Defaults ersetzt.
- Arten können über Anwendungslogik erstellt und geändert werden. Beim Ändern bleiben ID und Erstellungsmetadaten erhalten.
- Eine Art kann nicht gelöscht werden, solange Pflanzen auf sie verweisen.
- Die Oberfläche bietet einen bestätigungspflichtigen Reset auf den Default-Katalog. Der Reset wird blockiert, wenn dadurch eine von einer Pflanze verwendete eigene Art entfernt würde.

**Begründung:** Änderungen an eigenen Arten bleiben zwischen Programmstarts erhalten. Der Default-Katalog dient als Startvorlage und kann weiterhin als Wiederherstellungsoption verwendet werden. Die Referenzprüfung schützt Pflanzen vor verwaisten Arten-IDs.

**Zusätzlicher Umfang:** Der Reset-Ablauf und der Schutz vor dem Zurücksetzen bei noch verwendeten eigenen Arten sind ergänzte Kriterien. Die ursprünglichen Muss-Anforderungen enthalten dafür keine eigene Requirement-ID; sie sollten in der Prüfungsdokumentation als zusätzlich umgesetzte Funktion aufgeführt werden.

**Prüfpunkt:** SFA-01 fordert auch, dass eine eigene Art in der JavaFX-Oberfläche erfasst und beim Anlegen einer Pflanze auswählbar ist. Backend-Create/Update allein belegt diesen vollständigen UI-Ablauf nicht. Vor Abgabe ist zu prüfen und zu dokumentieren, ob die Eingabemasken dafür bereits angeschlossen sind.

## 4. Standort: Name und Bereich

Die fachliche Entscheidung lautet: Der Standortname (im aktuellen Modell `locationName`; ursprünglich als `roomName` bezeichnet) ist Pflicht. Eine genauere Spot-/Bereichsbezeichnung ist optional. Das entspricht dem Beispiel eines Wohnzimmers, in dem mehrere Bereiche unterschiedliche Licht- oder Temperaturbedingungen haben können.

Dies ist als Präzisierung der Eingaberegel zu behandeln. In der Prüfungsdokumentation sollte auf die endgültige TechSpec-Fassung verwiesen werden, damit alte Formulierungen mit zwei Pflichtnamen nicht weitergetragen werden.

## 5. Noch offene fachliche Entscheidung: Giesshinweis

In der Diskussion wurde festgehalten, dass es keine allgemeingültige, wissenschaftlich verbindliche Formel aus Grundintervall, Licht- und Temperaturfaktor gibt. Licht und Temperatur beeinflussen Wasserverbrauch und Austrocknung, aber auch Luftfeuchtigkeit, Saison, Topf, Substrat, Pflanzengrösse und Mikroklima spielen eine Rolle. Ein berechnetes Datum sollte deshalb als Orientierung dienen und eine Prüfung der Substratfeuchte nicht ersetzen.

Vor einer abschliessenden Abweichungsbeschreibung ist noch zu bestätigen:

- ob die Licht- und Temperaturfaktoren aus den Standortstufen, dem Vergleich zwischen Pflanzenbedarf und Standort oder einer Kombination berechnet werden;
- ob der Artenkatalog ein neutrales Grundintervall liefert oder art- und umgebungsspezifische Werte;
- welche Rundungsregel gilt. Die Spezifikation enthielt ein Beispiel, in dem 8.1 auf 8 gerundet wird; der damalige Code verwendete `Math.ceil` und ergäbe 9.

Bis diese Punkte entschieden und gegen den aktuellen Code geprüft sind, gelten sie als offene Abweichungs-/Entscheidungspunkte und nicht als abgeschlossene Umsetzung.

## 6. Einheitliche Benennung im Artenkatalog

Die Bezeichnungen verwenden dieselbe fachliche Grundlage `PlantSpecies` und unterscheiden danach, welche Aufgabe die Klasse hat:

- `PlantSpeciesService` lädt den aktiven Katalog und stellt Arten für Lesezugriffe bereit.
- `PlantSpeciesManagementService` koordiniert die schreibenden Katalog-Anwendungsfälle: Erstellen, Ändern, Löschen mit Referenzprüfung und Zurücksetzen.
- `JsonPlantSpeciesDefaultRepository` bezeichnet die mitgelieferte Quelle; `JsonPlantSpeciesRepository` bezeichnet den aktiven, editierbaren Katalog.

Der aktive Katalog wird im Code ohne zusätzlichen Quellenzusatz `PlantSpeciesRepository` genannt; nur die unveränderliche Startquelle trägt den Zusatz `Default`. Die Services unterscheiden Lese- und Initialisierungsabläufe (`PlantSpeciesService`) von schreibenden Verwaltungsabläufen (`PlantSpeciesManagementService`). So bleibt die Namensgebung knapp und beschreibt bei jeder Klasse ihre konkrete Rolle. In den deutschen Erläuterungen verwenden wir durchgehend **Artenkatalog**, **aktiver Katalog** und **Default-Katalog**.

Die Rollen sind damit konsistent, auch wenn Service- und Repository-Namen unterschiedliche Zusätze tragen: Services benennen den Anwendungsfall, Repositories die Datenquelle.

## 7. Nachweis vor Abgabe

Für jeden Punkt sollten in der endgültigen Prüfungsdokumentation festgehalten werden:

1. Requirement-ID und Wortlaut aus der aktuellen TechSpec;
2. betroffene Klasse beziehungsweise Oberfläche;
3. begründete Abweichung oder ergänztes Kriterium;
4. zugehöriger Test oder manueller Nachweis;
5. offener Status, falls die Umsetzung oder der Nachweis noch fehlt.

Diese Notiz ersetzt weder die TechSpec noch Testprotokolle. Sie bündelt die bislang besprochenen Entscheidungen und offenen Prüfstellen.




