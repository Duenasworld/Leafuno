import { getLocales } from "expo-localization";
import { API_URL } from "./api";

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
