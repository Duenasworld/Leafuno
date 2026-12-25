/**
 * Lädt die Nachrichtentexte für die bevorzugte Gerätesprache vom Backend.
 * Nicht unterstützte Sprachen fallen auf Deutsch zurück.
 */
import { getLocales } from "expo-localization";
import { API_URL } from "@/services/api";

/** Load the backend message bundle for the device language, falling back to German. */
export const loadTranslations = async () => {
  const language = getLocales()[0]?.languageCode ?? "de";

  const supportedLanguage = ["de", "en", "fr", "it"].includes(language)
    ? language
    : "de";

  const response = await fetch(`${API_URL}/translations/${supportedLanguage}`);

  if (!response.ok) {
    throw new Error("Übersetzungen konnten nicht geladen werden.");
  }

  return (await response.json()) as Record<string, string>;
};
