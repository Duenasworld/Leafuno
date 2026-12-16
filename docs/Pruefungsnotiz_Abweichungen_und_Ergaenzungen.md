# Leafuno – Prüfungsnotiz: Abweichungen und ergänzte Kriterien

**Zweck:** Nur Ergänzungen und Abweichungen festhalten, die in der TechSpec unter `docs/Leafuno_TechnischeAnforderungen.docx` noch nicht abgebildet sind. Bereits in Anhang E dokumentierte Entscheidungen werden hier nicht wiederholt.

## Ergänzende Begründung zur UUID

Bei einer ID-Vergabe nach «höchste vorhandene Nummer plus eins» kann nach dem Löschen des Datensatzes mit der höchsten Nummer eine bereits vergebene Nummer erneut entstehen. Eine fortlaufende Vergabe ohne Wiederverwendung würde einen separat gespeicherten Zähler benötigen. UUIDs vermeiden diese Abhängigkeit vom aktuellen Bestand. Technische IDs dienen der Referenzierung und bestimmen keine Anzeigereihenfolge.

## Offene Abweichungen zum aktuellen Quellstand

### FA-11 – Giessbestätigung

FA-11 sieht die Bestätigung für heute vor. `PlantWateringConfirmationInput` enthält nur Pflanzen-ID und Benutzer. In `JsonPlantRepository.updatePlantWateringDate` wird für den neuen Datensatz derzeit kein letztes Giessdatum gesetzt. Die Bestätigung muss das Datum auf heute setzen; anschliessend den Testnachweis prüfen.

### FA-14 – Stand der Test-Endpunkte

Anhang E nennt noch temporäre POST-Endpunkte für `/plant` und `/location`. Im aktuell eingesehenen `PlantReadController` sind nur GET-Mappings für `/` und `/location` vorhanden. Die in FA-14 genannten `/api`-Pfade und die Haushaltskennung `standard` sind dort nicht vorhanden. Mit dem zuständigen Kollegen den vorgesehenen Schnittstellenumfang und die Abnahme abstimmen; HTTP-Verhalten gesondert testen.
