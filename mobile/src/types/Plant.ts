/**
 * Beschreibt eine Pflanze in der API-Antwort.
 * IDs verbinden sie mit Standort und Art; weitere Felder enthalten Giessdatum, Notizen und Änderungsdaten.
 */
export interface PlantList {
  id: string;
  personalName: string;
  locationId: string;
  plantSpeciesId: string;
  lastWateredDate: string;
  plantNotes: string | null;
  creationDateTime: string;
  updateDateTime: string;
  createdBy: string;
  updatedBy: string;
}