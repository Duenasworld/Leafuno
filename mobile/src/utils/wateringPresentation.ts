/**
 * Ordnet Giesszuständen Farben und übersetzte Texte zu.
 * Formatiert ISO-Datumswerte für die Anzeige.
 */
import type { WateringStateReason } from "@/types/WateringStateResult";

const palette: Record<WateringStateReason, { color: string; background: string; fallback: string }> = {
  OVERDUE: { color: "#A42620", background: "#F8DEDC", fallback: "Giessen überfällig" },
  DUE_TODAY: { color: "#753700", background: "#FFD29A", fallback: "Heute giessen" },
  DUE_SOON: { color: "#795D00", background: "#FFF1BD", fallback: "Bald giessen" },
  NOT_DUE: { color: "#21643D", background: "#DDEDE3", fallback: "Nicht giessen" },
  UNKNOWN: { color: "#58675F", background: "#ECEEEB", fallback: "Giessstatus unbekannt" },
};

export const wateringPresentation = (reason: WateringStateReason, translations: Record<string, string>) => {
  const entry = palette[reason] ?? palette.UNKNOWN;
  return { ...entry, label: translations["wateringStateReason." + reason] ?? entry.fallback };
};

export const formatPlantDate = (value?: string | null) => {
  if (!value) return "–";
  const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(value);
  return match ? match[3] + "." + match[2] + "." + match[1] : value;
};
