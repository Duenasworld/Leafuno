import { useCallback, useState } from "react";
import { useFocusEffect } from "expo-router";
import { API_URL } from "../services/api";
import { loadTranslations } from "../services/translations";
import type { BackendResponse, WateringResponse } from "../types/PlantDetails";
import type { WateringStateResult } from "../types/WateringStateResult";

/** Refresh on focus so watering changes appear when returning to the list. */
export const usePlantOverview = () => {
  const [data, setData] = useState<BackendResponse | null>(null);
  const [watering, setWatering] = useState<WateringStateResult[]>([]);
  const [translations, setTranslations] = useState<Record<string, string>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [revision, setRevision] = useState(0);
  const refresh = useCallback(() => setRevision((value) => value + 1), []);

  useFocusEffect(useCallback(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        if (!API_URL) throw new Error("API-Adresse fehlt.");
        const [inventoryResponse, wateringResponse] = await Promise.all([
          fetch(API_URL + "/"), fetch(API_URL + "/watering-states"),
        ]);
        if (!inventoryResponse.ok || !wateringResponse.ok) throw new Error("Daten konnten nicht geladen werden.");
        const inventory: BackendResponse = await inventoryResponse.json();
        const states: WateringResponse = await wateringResponse.json();
        if (!Array.isArray(inventory?.plants) || !Array.isArray(inventory?.locations) ||
            !Array.isArray(inventory?.species) || !Array.isArray(states?.results)) {
          throw new Error("Ungültige Backend-Antwort.");
        }
        const texts = await loadTranslations().catch(() => ({}));
        if (active) {
          setData(inventory);
          setWatering(states.results);
          setTranslations(texts);
        }
      } catch (err) {
        if (active) setError(err instanceof Error ? err.message : "Laden fehlgeschlagen.");
      } finally {
        if (active) setLoading(false);
      }
    };
    void load();
    return () => { active = false; };
  }, [revision]));

  return { data, watering, translations, loading, error, refresh };
};
