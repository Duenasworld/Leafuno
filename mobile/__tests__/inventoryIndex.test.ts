/**
 * Prüft Standort- und Statusfilter sowie die Zuordnung der Nachschlagetabellen.
 */
import type { PlantList } from "../src/types/Plant";
import { buildInventoryIndex, matchesPlantFilter } from "../src/utils/inventoryIndex";

const plant: PlantList = {
  id: "p1", personalName: "Peterli", locationId: "room1", plantSpeciesId: "monstera",
  lastWateredDate: "2026-12-01", plantNotes: null, creationDateTime: "",
  updateDateTime: "", createdBy: "", updatedBy: "",
};

describe("Pflanzenfilter", () => {
  it("fasst heute und überfällig unter fällig zusammen", () => {
    expect(matchesPlantFilter(plant, "DUE_TODAY", "due", [])).toBe(true);
    expect(matchesPlantFilter(plant, "OVERDUE", "due", [])).toBe(true);
    expect(matchesPlantFilter(plant, "DUE_SOON", "due", [])).toBe(false);
  });
  it("kombiniert Status und mehrere Standorte", () => {
    expect(matchesPlantFilter(plant, "DUE_SOON", "soon", ["room2", "room1"])).toBe(true);
    expect(matchesPlantFilter(plant, "DUE_SOON", "soon", ["room2"])).toBe(false);
    expect(matchesPlantFilter(plant, "UNKNOWN", "all", [])).toBe(true);
  });
});

it("zählt Pflanzen pro Standort und indexiert den Giessstatus", () => {
  const watering = [{ plant, reason: "DUE_TODAY" as const, nextWateringDate: "2026-12-19" }];
  const index = buildInventoryIndex({ plants: [plant], locations: [], species: [] }, watering);
  expect(index.counts.get("room1")).toBe(1);
  expect(index.watering.get("p1")).toEqual(watering[0]);
});
