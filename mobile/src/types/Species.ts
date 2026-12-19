/**
 * Beschreibt die Daten einer Pflanzenart inklusive botanischem Namen, Pflegehinweisen, Synonymen, Quellen und Änderungsnachweisen.
 */
import type { PlantSpeciesSynonyms } from "@/types/PlantSpeciesSynonyms";
import type { PlantSpeciesSource } from "@/types/PlantSpeciesSource";

export interface PlantSpecies {
  speciesId: string;
  name: string;
  botanicalName: string;
  synonyms: PlantSpeciesSynonyms[];
  family: string | null;
  lightLevel: string;
  temperatureLevel: string;
  humidityLevel: string | null;
  baseIntervalDays: number;
  idealLocationDetail: string | null;
  preferredTemperatureRange: string | null;
  wateringIntervalPractice: string | null;
  wateringCheckAlternative: string | null;
  description: string | null;
  careNote: string | null;
  creationDateTime: string;
  updateDateTime: string;
  createdBy: string;
  updatedBy: string;
  sources: PlantSpeciesSource[];
}