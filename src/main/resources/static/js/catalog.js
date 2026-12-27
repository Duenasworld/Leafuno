/** Artenkatalog: Liste links, Details der gewählten Art rechts. */
import {element, button, link, photoCredit, speciesPhoto, text} from "./view.js";

const dialog = document.getElementById("catalog");
const list = document.getElementById("species-list");
const details = document.getElementById("species-details");

/** Öffnet den Katalog mit allen Pflanzenarten. */
export function openCatalog(speciesList) {
    list.replaceChildren(...speciesList.map(species => {
        const names = element("span", "", "",
            element("strong", "", species.name),
            element("em", "", species.botanicalName));

        const row = button("species-row", "", () => {
            list.querySelectorAll("button").forEach(
                other => other.setAttribute("aria-pressed", String(other === row)));
            showSpecies(species);
        }, speciesPhoto(species.speciesId, "photo-small"), names);

        row.setAttribute("aria-pressed", "false");
        return row;
    }));

    details.replaceChildren(element("p", "hint", text("ui.catalog.hint.choose")));
    dialog.showModal();
}

document.getElementById("catalog-close")
    .addEventListener("click", () => dialog.close());

/** Zeigt die Angaben zu einer Pflanzenart. */
function showSpecies(species) {
    const synonyms = species.synonyms.map(synonym => synonym.name).join(", ");

    details.replaceChildren(
        speciesPhoto(species.speciesId, "photo-large"),
        element("h3", "", species.name),
        element("p", "hint", species.botanicalName),
        ...line("ui.catalog.label.family", species.family),
        ...line("ui.catalog.label.synonyms", synonyms),
        element("p", "", species.description ?? ""),
        element("hr"),
        ...line("ui.catalog.label.light", level("lightLevel", species.lightLevel)),
        ...line("ui.catalog.label.temperature",
            level("temperatureLevel", species.temperatureLevel)),
        ...line("ui.catalog.label.location", species.idealLocationDetail),
        ...line("ui.catalog.label.temperatureRange", species.preferredTemperatureRange),
        element("hr"),
        ...line("ui.catalog.label.interval", species.baseIntervalDays),
        ...line("ui.catalog.label.practice", species.wateringIntervalPractice),
        ...line("ui.catalog.label.check", species.wateringCheckAlternative),
        ...line("ui.catalog.label.care", species.careNote),
        element("hr"),
        sources(species.sources),
        photoCredit(species.speciesId)
    );

    details.scrollTop = 0;

    // Auf dem Handy stehen die Details unter der Liste
    if (matchMedia("(max-width: 700px)").matches) {
        details.scrollIntoView();
    }
}

/** Erstellt eine Textzeile. Fehlende Angaben werden weggelassen. */
function line(key, value) {
    return value ? [element("p", "", text(key, String(value)))] : [];
}

function level(group, value) {
    return value ? text(`${group}.${value}`) : null;
}

function sources(sourceList) {
    const node = element("p", "", text("ui.catalog.label.sources", ""));

    sourceList.forEach((source, index) =>
        node.append(index > 0 ? ", " : "", link(source.name, source.url)));
    return node;
}
