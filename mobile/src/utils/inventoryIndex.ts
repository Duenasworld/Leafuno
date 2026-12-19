/**
 * Erstellt Nachschlagetabellen für die Pflanzenliste und filtert nach Status und Standort.
 * Die Tabellen vermeiden wiederholte lineare Suchen pro Karte.
 */
import type { BackendResponse } from "@/types/PlantDetails";
import type { PlantList } from "@/types/Plant";
import type { WateringStateResult } from "@/types/WateringStateResult";

export type PlantFilter = "all" | "due" | "soon";

export const buildInventoryIndex = (data: BackendResponse, watering: WateringStateResult[]) => {
  const counts = new Map<string, number>();
  for (const plant of data.plants) counts.set(plant.locationId, (counts.get(plant.locationId) ?? 0) + 1);
  return {
    species: new Map(data.species.map(entry => [entry.speciesId, entry])),
    locations: new Map(data.locations.map(entry => [entry.id, entry])),
    watering: new Map(watering.map(entry => [entry.plant.id, entry])),
    counts,
  };
};

export const matchesPlantFilter = (
  plant: PlantList, reason: WateringStateResult["reason"] | undefined,
  filter: PlantFilter, locationIds: string[],
) => {
  const statusMatches = filter === "due" ? reason === "OVERDUE" || reason === "DUE_TODAY"
    : filter === "soon" ? reason === "DUE_SOON" : true;
  return statusMatches && (!locationIds.length || locationIds.includes(plant.locationId));
};
