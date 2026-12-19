/**
 * Shares the attribution manifest between image views. Failed requests can be retried
 * when another view opens. Images without a usable credit are not displayed.
 */
import { useEffect, useState } from "react";
import { API_URL } from "@/services/api";
import type { ImageCredit } from "@/types/ImageCredit";

let manifest: Promise<Record<string, ImageCredit>> | null = null;

const loadManifest = () => {
  if (!manifest) {
    manifest = (async () => {
      if (!API_URL) return {};
      const response = await fetch(API_URL + "/species-images/credits.json");
      if (!response.ok) throw new Error("Image credits unavailable");
      return await response.json() as Record<string, ImageCredit>;
    })().catch(() => { manifest = null; return {}; });
  }
  return manifest;
};

export const validImageCredit = (credit?: ImageCredit | null): credit is ImageCredit =>
  !!credit && typeof credit.author === "string" && !!credit.author.trim() &&
  typeof credit.license === "string" && !!credit.license.trim() &&
  typeof credit.source === "string" && /^https?:\/\//i.test(credit.source) &&
  typeof credit.licenseUrl === "string" && /^https?:\/\//i.test(credit.licenseUrl);

export const useImageCredit = (speciesId?: string) => {
  const [result, setResult] = useState<{ id: string; credit: ImageCredit | null } | null>(null);
  useEffect(() => {
    let active = true;
    if (speciesId) {
      void loadManifest().then(credits => {
        const credit = credits?.[speciesId];
        if (active) setResult({ id: speciesId, credit: validImageCredit(credit) ? credit : null });
      });
    }
    return () => { active = false; };
  }, [speciesId]);
  return result?.id === speciesId ? result?.credit : null;
};
