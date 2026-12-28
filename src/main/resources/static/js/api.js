/**
 * Lädt die Daten vom Leafuno-Backend.
 * Die Web-Ansicht liest nur: Es gibt ausschliesslich GET-Anfragen.
 */

const LANGUAGES = ["de", "en", "fr", "it"];

/** Sprache des Browsers, sonst Deutsch. */
export const language = LANGUAGES.find(
    code => navigator.language.toLowerCase().startsWith(code)) ?? "de";

/** Fehler beim Laden. Ohne Verbindung zum Backend ist der Status 0. */
export class LoadError extends Error {
    constructor(path, status, errorCodes = []) {
        super(`${path}: HTTP ${status}`);
        this.status = status;
        this.errorCodes = errorCodes;
    }
}

/** Führt eine GET-Anfrage aus und gibt das JSON zurück. */
async function getJson(path) {
    let response;

    try {
        response = await fetch(path, {cache: "no-store"});
    } catch {
        throw new LoadError(path, 0);
    }

    if (!response.ok) {
        // Das Backend liefert Fehlercodes wie FILE_LOAD_ERROR, nie technische Details
        const problem = await response.json().catch(() => null);
        throw new LoadError(path, response.status, problem?.errorCodes);
    }

    return response.json();
}

/** Lädt die Anzeigetexte in der Sprache des Browsers. */
export function loadTexts() {
    return getJson(`/translations/${language}`);
}

/** Lädt Pflanzen, Standorte, Arten, Giessstatus und Bewertungen. */
export async function loadInventory() {

    // Zuerst den Bestand laden, danach den dazu passenden Giessstatus
    const inventory = await getJson("/");
    const watering = await getJson("/watering-states");

    const wateringById = new Map(
        watering.results.map(result => [result.plant.id, result]));
    const speciesById = new Map(
        inventory.species.map(species => [species.speciesId, species]));
    const locationById = new Map(
        inventory.locations.map(location => [location.id, location]));

    // Zu jeder Pflanze Art, Standort, Giessstatus und Bewertungen ergänzen
    const plants = await Promise.all(inventory.plants.map(async plant => {
        const [light, temperature] = await Promise.all([
            loadAssessment(plant.id, "light-assessment"),
            loadAssessment(plant.id, "temperature-assessment")
        ]);
        const state = wateringById.get(plant.id);

        return {
            ...plant,
            species: speciesById.get(plant.plantSpeciesId),
            location: locationById.get(plant.locationId),
            wateringReason: state?.reason ?? "UNKNOWN",
            nextWateringDate: state?.nextWateringDate ?? null,
            light,
            temperature
        };
    }));

    return {
        plants,
        locations: inventory.locations,
        species: inventory.species,
        warnings: inventory.warnings.length + watering.warnings.length
    };
}

/** Eine fehlende Bewertung soll nicht die ganze Seite verhindern. */
async function loadAssessment(plantId, type) {
    try {
        return await getJson(`/plants/${encodeURIComponent(plantId)}/${type}`);
    } catch {
        return null;
    }
}

/** Lädt die Bildnachweise. Ohne Nachweis wird kein Foto gezeigt. */
export async function loadImageCredits() {
    try {
        return await getJson("/species-images/credits.json");
    } catch {
        return {};
    }
}
