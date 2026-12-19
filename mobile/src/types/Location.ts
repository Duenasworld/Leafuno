/**
 * Beschreibt die Standortdaten des Backends inklusive Licht, Temperatur, Notizen und Änderungsnachweisen.
 * Der Platzname kann fehlen.
 */
export interface Locations {
    id: string;
    locationName: string;
    spotName: string | null;
    lightLevel: string;
    temperatureLevel: string;
    locationNotes: string | null;
    creationDateTime: string;
    updateDateTime: string;
    createdBy: string;
    updatedBy: string;
}