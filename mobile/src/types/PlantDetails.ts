import type { PlantList } from "./Plant";
import type { Locations } from "./Location";
import type { PlantSpecies } from "./Species";
import type { WateringStateResult } from "./WateringStateResult";

export interface BackendResponse {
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
