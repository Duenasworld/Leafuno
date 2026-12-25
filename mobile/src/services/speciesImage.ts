/**
 * Erstellt die Bildadresse einer Art aus ihrer ID.
 * Die Versionsangabe in der URL sorgt nach einem Bildwechsel für eine neue Cache-Adresse.
 */
import { API_URL } from "@/services/api";

// Increment when species images are replaced to invalidate cached thumbnails.
const IMAGE_VERSION = "2";

export const speciesImageUrl = (speciesId: string) =>
  API_URL + "/species-images/" + encodeURIComponent(speciesId) + ".webp?v=" + IMAGE_VERSION;
