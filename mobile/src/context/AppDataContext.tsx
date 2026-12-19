/**
 * Teilt Inventar und Übersetzungen zwischen den Ansichten der App.
 * Gleichzeitige Anfragen werden zusammengefasst. Manuelles Aktualisieren umgeht die Gültigkeitsdauer.
 */
import { createContext, useCallback, useContext, useEffect, useRef, useState, type ReactNode } from "react";
import { loadInventory } from "@/services/inventory";
import { loadTranslations } from "@/services/translations";
import type { ApplicationWarning, BackendResponse } from "@/types/PlantDetails";
import type { WateringStateResult } from "@/types/WateringStateResult";

const MAX_AGE_MS = 30_000;
interface AppData {
  data: BackendResponse | null;
  warnings: ApplicationWarning[];
  watering: WateringStateResult[];
  translations: Record<string, string>;
  loading: boolean;
  refreshing: boolean;
  error: string | null;
  refresh: () => void;
  ensureFresh: () => void;
}
const Context = createContext<AppData | null>(null);

export const AppDataProvider = ({ children }: { children: ReactNode }) => {
  const [data, setData] = useState<BackendResponse | null>(null);
  const [watering, setWatering] = useState<WateringStateResult[]>([]);
  const [translations, setTranslations] = useState<Record<string, string>>({});
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const lastSuccess = useRef(0);
  const inFlight = useRef(false);
  const mounted = useRef(true);

  const load = useCallback(async (force: boolean) => {
    if (inFlight.current || (!force && Date.now() - lastSuccess.current < MAX_AGE_MS)) return;
    inFlight.current = true;
    setRefreshing(true);
    setError(null);
    try {
      const textsPromise = loadTranslations().catch(() => null);
      const inventory = await loadInventory().catch(async err => {
        const texts = await textsPromise;
        if (mounted.current && texts) setTranslations(texts);
        throw err;
      });
      const texts = await textsPromise;
      if (!mounted.current) return;
      setData(inventory.inventory);
      setWatering(inventory.watering);
      if (texts) setTranslations(texts);
      lastSuccess.current = Date.now();
    } catch {
      if (mounted.current) {
        lastSuccess.current = 0;
        setError("loadFailed");
      }
    } finally {
      inFlight.current = false;
      if (mounted.current) { setLoading(false); setRefreshing(false); }
    }
  }, []);
  const refresh = useCallback(() => { void load(true); }, [load]);
  const ensureFresh = useCallback(() => { void load(false); }, [load]);

  useEffect(() => {
    mounted.current = true;
    ensureFresh();
    return () => { mounted.current = false; };
  }, [ensureFresh]);

  return <Context.Provider value={{ data, warnings: data?.warnings ?? [], watering, translations, loading, refreshing, error: error ? translations["ui.mobile.error.load"] ?? "Daten konnten nicht geladen werden." : null, refresh, ensureFresh }}>
    {children}
  </Context.Provider>;
};

export const useAppData = () => {
  const context = useContext(Context);
  if (!context) throw new Error("AppDataProvider fehlt.");
  return context;
};
