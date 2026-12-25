/**
 * Lädt Pflanzen, Standorte, Arten und berechnete Giesszustände vom Backend.
 * Prüft, ob die erwarteten Listen in der Antwort vorhanden sind.
 */
import { API_URL } from "@/services/api";
import type { BackendResponse, WateringResponse } from "@/types/PlantDetails";

/** Load the inventory and its calculated watering states from the same backend. */
export const loadInventory = async () => {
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
  if (!Array.isArray(inventory?.plants) || !Array.isArray(inventory?.locations) ||
      !Array.isArray(inventory?.species) || !Array.isArray(watering?.results)) {
    throw new Error("Ungültige Backend-Antwort.");
  }
  return { inventory, watering: watering.results };
};
