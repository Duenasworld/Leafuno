/**
 * Beschreibt die berechnete Giessbewertung einer Pflanze mit Statusgrund und empfohlenem Datum.
 * Das Datum kann bei unbekanntem Status fehlen.
 */
import type { PlantList } from "@/types/Plant";

export type WateringStateReason =
  | 'OVERDUE'
  | 'DUE_TODAY'
  | 'DUE_SOON'
  | 'NOT_DUE'
  | 'UNKNOWN';

export interface WateringStateResult {
  plant: PlantList;
  reason: WateringStateReason;
  nextWateringDate: string | null;
}