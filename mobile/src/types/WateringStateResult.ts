import type { PlantList } from './Plant';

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