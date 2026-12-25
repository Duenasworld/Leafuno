/**
 * Liest sprachabhängige Alternativnamen aus den Übersetzungen und berücksichtigt diese sowie botanische Synonyme bei der Katalogsuche.
 */
import type { PlantSpecies } from "@/types/Species";

/** Localized common names are stored in messages as pipe-separated values. */
export const commonNames = (species: PlantSpecies, texts: Record<string, string>) =>
  (texts["ui.catalog.commonNames." + species.speciesId] ?? "")
    .split("|").map(name => name.trim()).filter(Boolean);

/** Match accents and punctuation consistently, including scientific synonyms. */
export const catalogSearchText = (value: string) =>
  value.normalize("NFD").replace(/[\u0300-\u036f]/g, "")
    .toLocaleLowerCase().replace(/[’']/g, "").trim();

export const matchesCatalogSearch = (species: PlantSpecies, texts: Record<string, string>, query: string) => {
  const words = catalogSearchText(query).split(/\s+/).filter(Boolean);
  const names = [species.name, species.botanicalName, ...commonNames(species, texts),
    ...(species.synonyms ?? []).map(s => s.name)].filter(Boolean);
  const searchable = catalogSearchText(names.join(" "));
  return words.every(word => searchable.includes(word));
};
