/**
 * Beschreibt die Antworten für Inventar, Giesszustände und Standortbewertungen.
 * Die Typen helfen bei der Verwendung der Backend-Daten.
 */
import type { PlantList } from "./Plant";
import type { Locations } from "./Location";
import type { PlantSpecies } from "./Species";
import type { WateringStateResult } from "./WateringStateResult";

export interface ApplicationWarning {
  code: string;
  context?: string | null;
}

export interface BackendResponse {
  warnings?: ApplicationWarning[];
  plants: PlantList[];
  locations: Locations[];
  species: PlantSpecies[];
}

export interface WateringResponse {
  results: WateringStateResult[];
}

export interface AssessmentResult {
  suitability: string;
  reason: string;
}
