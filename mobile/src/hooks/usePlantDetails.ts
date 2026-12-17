import { useEffect, useState } from "react";
import { API_URL } from "../services/api";
import { loadTranslations } from "../services/translations";
import type { BackendResponse, WateringResponse, AssessmentResult } from "../types/PlantDetails";
import type { WateringStateResult } from "../types/WateringStateResult";

/** Loads the inventory and assessments for the selected plant. */
export const usePlantDetails = (id?: string) => {
  const [data, setData] = useState<BackendResponse | null>(null);
  const [wateringStates, setWateringStates] = useState<WateringStateResult[]>([]);
  const [translations, setTranslations] = useState<Record<string, string>>({});
  const [error, setError] = useState<string | null>(null);
  const [light, setLight] = useState<AssessmentResult | null>(null);
  const [temperature, setTemperature] = useState<AssessmentResult | null>(null);
  const [assessmentError, setAssessmentError] = useState(false);

  useEffect(() => {
    let active = true;
    setData(null);
    setError(null);
    setLight(null);
    setTemperature(null);
    setAssessmentError(false);
    if (!id) return;

    const load = async () => {
      try {
        if (!API_URL) throw new Error("API-Adresse fehlt.");

        const [inventoryResponse, wateringResponse] = await Promise.all([
          fetch(API_URL + "/"),
          fetch(API_URL + "/watering-states"),
        ]);
        if (!inventoryResponse.ok || !wateringResponse.ok) {
          throw new Error("Daten konnten nicht geladen werden.");
        }

        const inventory: BackendResponse = await inventoryResponse.json();
        const watering: WateringResponse = await wateringResponse.json();
        if (!Array.isArray(inventory?.plants) ||
            !Array.isArray(inventory?.locations) ||
            !Array.isArray(inventory?.species) ||
            !Array.isArray(watering?.results)) {
          throw new Error("Ungültige Backend-Antwort.");
        }

        // Translations have German fallbacks in the UI.
        const texts = await loadTranslations().catch(() => ({}));
        if (active) {
          setData(inventory);
          setWateringStates(watering.results);
          setTranslations(texts);
        }
      } catch (err) {
        if (active) {
          setError(err instanceof Error ? err.message : "Laden fehlgeschlagen.");
        }
      }
    };

    const loadAssessments = async () => {
      try {
        if (!API_URL) throw new Error("API-Adresse fehlt.");
        const base = API_URL + "/plants/" + encodeURIComponent(id);
        const [lightResponse, temperatureResponse] = await Promise.all([
          fetch(base + "/light-assessment"),
          fetch(base + "/temperature-assessment"),
        ]);
        if (!lightResponse.ok || !temperatureResponse.ok) {
          throw new Error("Standortbewertung nicht verfügbar.");
        }
        const lightData: AssessmentResult = await lightResponse.json();
        const temperatureData: AssessmentResult = await temperatureResponse.json();
        if (active) {
          setLight(lightData);
          setTemperature(temperatureData);
        }
      } catch {
        // A missing assessment should not hide the plant details.
        if (active) setAssessmentError(true);
      }
    };

    void load();
    void loadAssessments();
    return () => { active = false; };
  }, [id]);

  const plant = data?.plants.find((entry) => entry.id === id);
  const location = data?.locations.find((entry) => entry.id === plant?.locationId);
  const species = data?.species.find((entry) => entry.speciesId === plant?.plantSpeciesId);
  const watering = wateringStates.find((entry) => entry.plant.id === id);

  return { plant, location, species, watering, translations, error, light, temperature, assessmentError, loaded: data !== null };
};
