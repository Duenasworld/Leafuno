/**
 * Web-Ansicht von Leafuno: zeigt Pflanzen, Standorte und Giessbedarf.
 * Sie rechnet nichts selbst. Giessstatus und Bewertungen kommen vom Backend.
 */
import {language, LoadError, loadImageCredits, loadInventory, loadTexts} from "./api.js";
import {openCatalog} from "./catalog.js";
import {
    assessment, button, element, formatDate, formatLocation, photoCredit,
    setCredits, setTexts, speciesPhoto, text, wateringBadge
} from "./view.js";

// Gleiche Filterregel wie WateringFilter in JavaFX
const FILTERS = {
    all: () => true,
    due: plant => ["OVERDUE", "DUE_TODAY"].includes(plant.wateringReason),
    soon: plant => plant.wateringReason === "DUE_SOON"
};

const byId = id => document.getElementById(id);

// Aktueller Datenstand und Auswahl
let inventory = {plants: [], locations: [], species: [], warnings: 0};
let selectedView = null;            // "today" oder "stock"
let selectedLocationId = null;
let selectedFilter = "all";
let selectedPlantId = null;
let textsLoaded = false;

// ---------- Laden ----------

/** Lädt alle Daten neu. Bei einem Fehler erscheint ein Hinweis. */
async function load() {
    byId("reload-button").disabled = true;
    byId("retry-button").disabled = true;

    try {
        if (!textsLoaded) {
            setTexts(await loadTexts());
            setCredits(await loadImageCredits());
            textsLoaded = true;
            showFixedTexts();
        }

        inventory = await loadInventory();

        showMessage(inventory.warnings > 0 ? text("ui.mobile.warning.title") : "");
        byId("content").hidden = false;
        render();

    } catch (error) {
        console.error(error);

        showMessage(errorText(error), true);
        byId("content").hidden = true;

    } finally {
        byId("reload-button").disabled = false;
        byId("retry-button").disabled = false;
    }
}

/** Wählt je nach Fehler einen verständlichen Text. */
function errorText(error) {
    const noConnection = error instanceof LoadError && error.status === 0;

    // Beim ersten Laden können auch die Übersetzungen fehlen
    if (!textsLoaded) {
        return noConnection
            ? "Keine Verbindung zu Leafuno. Läuft die Desktop-App?"
            : "Daten konnten nicht geladen werden.";
    }

    if (noConnection) {
        return text("ui.web.error.connection");
    }

    // Bekannte Fehler: gleiche Texte wie in JavaFX
    if (error instanceof LoadError && error.errorCodes.length > 0) {
        return error.errorCodes.map(code => text(`userCode.${code}`)).join(" · ");
    }
    return text("ui.mobile.error.load");
}

/** Zeigt eine Meldung an. Ein leerer Text blendet sie aus. */
function showMessage(message, canRetry = false) {
    byId("message").hidden = message === "";
    byId("message-text").textContent = message;
    byId("retry-button").hidden = !canRetry;
}

/** Setzt alle Texte, die sich nach dem Laden nicht mehr ändern. */
function showFixedTexts() {
    document.documentElement.lang = language;

    document.querySelectorAll("[data-text]").forEach(
        node => node.textContent = text(node.dataset.text));

    byId("search").placeholder = text("ui.main.search.prompt");
    byId("search").setAttribute("aria-label", text("ui.main.search.prompt"));
    byId("catalog-button").textContent = text("ui.main.button.speciesCatalog");
    byId("reload-button").textContent = text("ui.web.reload");
    byId("retry-button").textContent = text("ui.mobile.retry");
    byId("catalog-button").hidden = false;
    byId("reload-button").hidden = false;
}

// ---------- Anzeigen ----------

function render() {
    // Nach dem Neuladen kann der gewählte Standort gelöscht sein
    if (!inventory.locations.some(location => location.id === selectedLocationId)) {
        selectedLocationId = null;
    }

    // Beim ersten Laden mit «Heute giessen» beginnen, wenn etwas fällig ist
    selectedView ??= inventory.plants.some(FILTERS.due) ? "today" : "stock";

    renderView();
    renderLocations();
    renderToday();
    renderPlants();
    renderDetails();
}

/** Zeigt «Heute giessen» oder den Bestand, nie beide gleichzeitig. */
function renderView() {
    const entry = (view, label, count) => {
        const node = button("view-button", `${label} (${count})`, () => showView(view));
        node.setAttribute("aria-pressed", String(view === selectedView));
        return node;
    };

    byId("view-buttons").replaceChildren(
        entry("today", text("wateringStateReason.DUE_TODAY"),
            inventory.plants.filter(FILTERS.due).length),
        entry("stock", text("ui.main.heading.myPlants"), inventory.plants.length));

    byId("today-list").hidden = selectedView !== "today";
    byId("stock-view").hidden = selectedView !== "stock";
    byId("content").classList.toggle("today-selected", selectedView === "today");
}

function showView(view) {
    selectedView = view;
    renderView();
    renderLocations();
}

/** Linke Spalte: Standorte mit Anzahl Pflanzen. */
function renderLocations() {
    const entry = (id, label, count) => {
        const node = button("location", `${label} (${count})`, () => {
            // Der Standortfilter gehört zum Bestand
            selectedLocationId = id;
            showView("stock");
            renderPlants();
        });
        node.setAttribute("aria-pressed", 
            String(selectedView === "stock" && id === selectedLocationId));
        return node;
    };

    byId("location-list").replaceChildren(
        entry(null, text("ui.mobile.filter.allLocations"), inventory.plants.length),
        ...inventory.locations.map(location =>
            entry(location.id, formatLocation(location), plantsAt(location.id).length)));
}

/** «Heute giessen»: fällige Pflanzen aller Standorte, dringendste zuerst. */
function renderToday() {
    const duePlants = inventory.plants
        .filter(FILTERS.due)
        .sort((first, second) => (first.nextWateringDate ?? "")
            .localeCompare(second.nextWateringDate ?? ""));

    byId("today-list").replaceChildren(...(duePlants.length > 0
        ? duePlants.map(plant => plantCard(plant, true))
        : [element("p", "hint", text("ui.mobile.nothingDue"))]));
}

/** Mittlere Spalte: Pflanzen nach Standort gruppiert. */
function renderPlants() {
    const query = byId("search").value.trim().toLowerCase();
    const matchingPlants = inventory.plants
        .filter(plant => selectedLocationId === null
            || plant.locationId === selectedLocationId)
        .filter(plant => matchesSearch(plant, query));
    const shownPlants = matchingPlants.filter(FILTERS[selectedFilter]);

    const selectedLocation = inventory.locations
        .find(location => location.id === selectedLocationId);
    byId("plants-title").textContent = selectedLocation
        ? formatLocation(selectedLocation)
        : text("ui.main.heading.myPlants");

    // Filter mit Anzahl, wie in JavaFX
    byId("filters").replaceChildren(...Object.keys(FILTERS).map(name => {
        const count = matchingPlants.filter(FILTERS[name]).length;
        const chip = button("filter-chip", text(`ui.main.filter.${name}`, String(count)),
            () => {
                selectedFilter = name;
                renderPlants();
            });
        chip.setAttribute("aria-pressed", String(name === selectedFilter));
        return chip;
    }));

    // Eine Gruppe pro Standort, am Schluss Pflanzen ohne bekannten Standort
    const groups = [...inventory.locations, undefined]
        .map(location => ({
            location,
            plants: shownPlants.filter(plant => plant.location === location)
        }))
        .filter(group => group.plants.length > 0);

    byId("plant-groups").replaceChildren(...(groups.length > 0
        ? groups.map(locationGroup)
        : [element("p", "hint", emptyText(matchingPlants, query))]));
}

function emptyText(matchingPlants, query) {
    if (matchingPlants.length > 0) {
        return text("ui.main.filter.empty");
    }
    return text(query ? "ui.main.search.noResults" : "ui.main.plants.empty");
}

/** Standort mit Licht und Temperatur, darunter seine Pflanzen. */
function locationGroup({location, plants}) {
    const levels = location
        ? [
            text("ui.main.detail.light", text(`lightLevel.${location.lightLevel}`)),
            text("ui.main.detail.temperature",
                text(`temperatureLevel.${location.temperatureLevel}`))
        ].join(" · ")
        : "";

    return element("section", "location-group", "",
        element("h3", "", formatLocation(location)),
        element("p", "hint", levels),
        element("div", "card-list", "",
            ...plants.map(plant => plantCard(plant, false))));
}

/** Pflanzenkarte. Mit Prüfhinweis nur bei «Heute giessen». */
function plantCard(plant, showCheck) {
    const info = element("span", "plant-card-info", "",
        element("span", "plant-card-header", "",
            element("strong", "", plant.personalName),
            wateringBadge(plant.wateringReason)),
        element("span", "hint", speciesName(plant)),
        element("span", "hint",
            text("ui.main.watering.next", formatDate(plant.nextWateringDate))));

    if (showCheck) {
        info.append(element("span", "hint", formatLocation(plant.location)));

        if (plant.species?.wateringCheckAlternative) {
            info.append(element("span", "check", text("ui.catalog.label.check",
                plant.species.wateringCheckAlternative)));
        }
    }

    // Licht und Temperatur auf einen Blick, die Begründung steht in den Details
    info.append(element("span", "ratings", "",
        rating("ui.main.detail.light", plant.light),
        rating("ui.main.detail.temperature", plant.temperature)));

    const card = button("plant-card", "", () => {
        selectedPlantId = plant.id;
        markSelectedCards();
        renderDetails();
        openDetailsOnPhone();
    }, speciesPhoto(plant.plantSpeciesId, "photo-small"), info);

    card.dataset.plantId = plant.id;
    card.setAttribute("aria-pressed", String(plant.id === selectedPlantId));
    return card;
}

function rating(labelKey, result) {
    const suitability = result?.suitability ?? "NOT_ASSESSED";

    return element("span", `rating rating-${suitability}`,
        text(labelKey, text(`suitability.${suitability}`)));
}

function markSelectedCards() {
    document.querySelectorAll("[data-plant-id]").forEach(card =>
        card.setAttribute("aria-pressed", String(card.dataset.plantId === selectedPlantId)));
}

/** Rechte Spalte: Details der gewählten Pflanze. */
function renderDetails() {
    const plant = inventory.plants.find(item => item.id === selectedPlantId);

    if (!plant) {
        selectedPlantId = null;
        closeDetailsOnPhone();
        byId("details").replaceChildren(
            element("h2", "", text("ui.main.heading.details")),
            element("p", "hint", text("ui.main.hint.choosePlantDetails")));
        return;
    }

    byId("details").replaceChildren(
        button("button-back", `← ${text("ui.mobile.back")}`, closeDetailsOnPhone),
        element("h2", "", text("ui.main.heading.details")),
        speciesPhoto(plant.plantSpeciesId, "photo-large"),
        photoCredit(plant.plantSpeciesId),
        element("h3", "", plant.personalName),
        element("p", "hint", text("ui.main.detail.species", speciesName(plant))),
        element("p", "hint",
            text("ui.main.detail.location", formatLocation(plant.location))),
        element("p", "notes", plant.plantNotes ?? ""),
        element("hr"),
        element("h3", "", text("ui.main.heading.watering")),
        wateringBadge(plant.wateringReason),
        element("p", "", plant.lastWateredDate
            ? text("ui.main.watering.last", formatDate(plant.lastWateredDate))
            : text("ui.main.watering.none")),
        element("p", "", text("ui.main.watering.next", formatDate(plant.nextWateringDate))),
        element("hr"),
        element("h3", "", text("ui.main.heading.assessment")),
        assessment("ui.main.detail.light", plant.light),
        assessment("ui.main.detail.temperature", plant.temperature));
}

// Auf dem Handy liegen die Details über der Liste

function openDetailsOnPhone() {
    document.body.classList.add("details-open");
    byId("details").scrollTop = 0;

    if (matchMedia("(max-width: 700px)").matches) {
        byId("details").querySelector(".button-back").focus();
    }
}

function closeDetailsOnPhone() {
    document.body.classList.remove("details-open");
}

// ---------- Hilfsfunktionen ----------

function plantsAt(locationId) {
    return inventory.plants.filter(plant => plant.locationId === locationId);
}

function speciesName(plant) {
    return plant.species?.name ?? text("reason.PLANT_SPECIES_NOT_FOUND");
}

/** Sucht in Pflanzenname, Art, botanischem Namen und Standort. */
function matchesSearch(plant, query) {
    return [plant.personalName, plant.species?.name,
        plant.species?.botanicalName, formatLocation(plant.location)]
        .some(value => value?.toLowerCase().includes(query));
}

// ---------- Start ----------

byId("search").addEventListener("input", renderPlants);
byId("reload-button").addEventListener("click", load);
byId("retry-button").addEventListener("click", load);
byId("catalog-button").addEventListener("click", () => openCatalog(inventory.species));

load();
