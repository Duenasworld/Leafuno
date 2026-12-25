/**
 * Ermittelt die ausgewählte Pflanze aus dem gemeinsamen Inventar.
 * Die beiden Standortbewertungen werden für diese ID separat vom Backend geladen.
 */
import { useEffect, useState } from "react";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { API_URL } from "@/services/api";
import type { AssessmentResult } from "@/types/PlantDetails";

interface Assessments {
  id: string;
  light: AssessmentResult | null;
  temperature: AssessmentResult | null;
  error: boolean;
}

export const usePlantDetails = (id?: string) => {
  const { data, watering, translations, error, loading } = usePlantOverview();
  const [assessments, setAssessments] = useState<Assessments | null>(null);
  useEffect(() => {
    let active = true;
    if (!id) return;
    const load = async () => {
      try {
        if (!API_URL) {
          if (active) setAssessments({ id, light: null, temperature: null, error: true });
          return;
        }
        const base = API_URL + "/plants/" + encodeURIComponent(id);
        const [lightResponse, temperatureResponse] = await Promise.all([
          fetch(base + "/light-assessment"), fetch(base + "/temperature-assessment"),
        ]);
        if (!lightResponse.ok || !temperatureResponse.ok) {
          if (active) setAssessments({ id, light: null, temperature: null, error: true });
          return;
        }
        const [light, temperature]: [AssessmentResult, AssessmentResult] = await Promise.all([
          lightResponse.json(), temperatureResponse.json(),
        ]);
        if (active) setAssessments({ id, light, temperature, error: false });
      } catch {
        if (active) setAssessments({ id, light: null, temperature: null, error: true });
      }
    };
    void load();
    return () => { active = false; };
  }, [id]);

  const assessment = assessments?.id === id ? assessments : null;
  const plant = data?.plants.find(entry => entry.id === id);
  const location = data?.locations.find(entry => entry.id === plant?.locationId);
  const species = data?.species.find(entry => entry.speciesId === plant?.plantSpeciesId);
  return { plant, location, species, watering: watering.find(entry => entry.plant.id === id),
    translations, error, light: assessment?.light ?? null, temperature: assessment?.temperature ?? null,
    assessmentError: assessment?.error ?? false, loaded: !loading && data !== null };
};

