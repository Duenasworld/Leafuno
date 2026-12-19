/**
 * Liefert den gemeinsamen Datenstand und prüft beim Öffnen einer Ansicht dessen Aktualität.
 */
import { useCallback } from "react";
import { useFocusEffect } from "expo-router";
import { useAppData } from "@/context/AppDataContext";

export const usePlantOverview = () => {
  const appData = useAppData();
  const { ensureFresh } = appData;
  useFocusEffect(useCallback(() => { ensureFresh(); }, [ensureFresh]));
  return appData;
};
