/**
 * Beschreibt die Antworten für Inventar, Giesszustände und Standortbewertungen.
 * Die Typen helfen bei der Verwendung der Backend-Daten.
 */
import type { PlantList } from "@/types/Plant";
import type { Locations } from "@/types/Location";
import type { PlantSpecies } from "@/types/Species";
import type { WateringStateResult } from "@/types/WateringStateResult";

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
