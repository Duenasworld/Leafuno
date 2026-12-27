/**
 * Hilfsfunktionen für die Anzeige.
 * Texte werden immer mit textContent gesetzt, nie mit innerHTML.
 */
import {language} from "./api.js";

// Gleiche Farben wie in JavaFX (StatusStyles)
const WATERING_CLASS = {
    OVERDUE: "status-bad",
    DUE_TODAY: "status-warn",
    DUE_SOON: "status-info",
    NOT_DUE: "status-ok",
    UNKNOWN: "status-na"
};

const SUITABILITY_CLASS = {
    SUITABLE: "status-ok",
    PARTIALLY_SUITABLE: "status-warn",
    NOT_SUITABLE: "status-bad",
    NOT_ASSESSED: "status-na"
};

let texts = {};
let credits = {};

export function setTexts(newTexts) {
    texts = newTexts;
}

export function setCredits(newCredits) {
    credits = newCredits;
}

/** Holt einen Anzeigetext und ersetzt den Platzhalter {0}. */
export function text(key, value) {
    const message = texts[key] ?? key;

    return value === undefined
        ? message
        : message.replaceAll("''", "'").replace("{0}", () => value);
}

/** Erstellt ein HTML-Element mit CSS-Klasse, Text und Unterelementen. */
export function element(tag, className = "", content = "", ...children) {
    const node = document.createElement(tag);
    node.className = className;
    node.textContent = content;
    node.append(...children);
    return node;
}

/** Erstellt einen Button. */
export function button(className, content, onClick, ...children) {
    const node = element("button", className, content, ...children);
    node.type = "button";
    node.addEventListener("click", onClick);
    return node;
}

/** Zeigt ein Datum wie 2026-12-25 in der Sprache des Browsers an. */
export function formatDate(isoDate) {
    if (!isoDate) {
        return "–";
    }

    const [year, month, day] = isoDate.split("-").map(Number);
    return new Date(year, month - 1, day)
        .toLocaleDateString(language, {dateStyle: "medium"});
}

/** Zeigt Standort und Platz an, zum Beispiel «Küche – Fenster». */
export function formatLocation(location) {
    return location
        ? [location.locationName, location.spotName].filter(Boolean).join(" – ")
        : text("ui.mobile.unknownLocation");
}

/** Farbiger Giessstatus, immer auch als Text. */
export function wateringBadge(reason) {
    return element("span", `status ${WATERING_CLASS[reason] ?? "status-na"}`,
        text(`wateringStateReason.${reason}`));
}

/** Farbige Bewertung mit Begründung für Licht oder Temperatur. */
export function assessment(labelKey, result) {
    if (!result) {
        return element("p", "hint", text("ui.mobile.assessmentError"));
    }

    return element("div", "assessment", "",
        element("span", `status ${SUITABILITY_CLASS[result.suitability] ?? "status-na"}`,
            text(labelKey, text(`suitability.${result.suitability}`))),
        element("p", "", text(`reason.${result.reason}`)));
}

/** Foto der Pflanzenart. Ohne Bildnachweis erscheint das Leafuno-Icon. */
export function speciesPhoto(speciesId, className) {
    const image = element("img", className);
    const placeholder = "/img/leafuno-icon.png";

    image.alt = "";
    image.src = credits[speciesId]
        ? `/species-images/${encodeURIComponent(speciesId)}.webp`
        : placeholder;
    image.addEventListener("error", () => image.src = placeholder, {once: true});
    return image;
}

/** Bildnachweis mit Fotograf, Quelle und Lizenz. */
export function photoCredit(speciesId) {
    const credit = credits[speciesId];
    const node = element("p", "image-credit");

    if (credit) {
        const change = credit.changes.includes("brightened")
            ? "ui.image.changes.brightened"
            : "ui.image.changes.resized";

        node.append(
            `${text("ui.image.photo")}: ${credit.author} · `,
            link(credit.license, credit.licenseUrl), " · ",
            link(text("ui.image.source"), credit.source),
            ` · ${text(change)}`);
    }
    return node;
}

/** Erstellt einen Link. Nur Webadressen sind erlaubt. */
export function link(label, url) {
    if (!/^https?:\/\//.test(url ?? "")) {
        return element("span", "", label);
    }

    const node = element("a", "", label);
    node.href = url;
    node.target = "_blank";
    node.rel = "noopener noreferrer";
    return node;
}
