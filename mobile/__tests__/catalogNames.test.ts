/**
 * Prüft die Suche nach Arten, übersetzten Alternativnamen und botanischen Synonymen.
 */
import type { PlantSpecies } from "@/types/Species";
import { commonNames, matchesCatalogSearch } from "@/utils/catalogNames";

const species: PlantSpecies = {
  speciesId: "monstera_deliciosa",
  name: "Köstliches Fensterblatt",
  botanicalName: "Monstera deliciosa",
  synonyms: [{ name: "Philodendron pertusum" }],
  family: null,
  lightLevel: "BRIGHT",
  temperatureLevel: "NORMAL",
  humidityLevel: null,
  baseIntervalDays: 7,
  idealLocationDetail: null,
  preferredTemperatureRange: null,
  wateringIntervalPractice: null,
  wateringCheckAlternative: null,
  description: null,
  careNote: null,
  creationDateTime: "",
  updateDateTime: "",
  createdBy: "",
  updatedBy: "",
  sources: [],
};

const texts = { "ui.catalog.commonNames.monstera_deliciosa": "Swiss cheese plant | Fensterblatt" };

describe("Katalogsuche", () => {
  it("liest übersetzte Namen als einzelne Einträge", () => {
    expect(commonNames(species, texts)).toEqual(["Swiss cheese plant", "Fensterblatt"]);
    expect(commonNames(species, {})).toEqual([]);
  });

  it("findet Namen unabhängig von Grossschreibung und Akzenten", () => {
    expect(matchesCatalogSearch(species, texts, "kostliches fensterblatt")).toBe(true);
    expect(matchesCatalogSearch(species, texts, "MONSTERA")).toBe(true);
  });

  it("findet übersetzte und botanische Synonyme", () => {
    expect(matchesCatalogSearch(species, texts, "cheese plant")).toBe(true);
    expect(matchesCatalogSearch(species, texts, "philodendron pertusum")).toBe(true);
  });

  it("zeigt bei leerer Suche alle Arten und schliesst fremde Namen aus", () => {
    expect(matchesCatalogSearch(species, texts, "  ")).toBe(true);
    expect(matchesCatalogSearch(species, texts, "Aloe vera")).toBe(false);
  });
});
