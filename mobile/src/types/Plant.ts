export interface PlantList {
  id: string;
  personalName: string;
  locationId: string;
  plantSpeciesId: string;
  lastWateredDate: string;
  plantNotes: string | null;
  creationDateTime: string;
  updateDateTime: string;
  createdBy: string;
  updatedBy: string;
}