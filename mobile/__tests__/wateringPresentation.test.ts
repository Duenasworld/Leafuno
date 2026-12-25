/**
 * Prüft die Anzeige der vom Backend gelieferten Giesszustände und Datumswerte.
 */
import { formatPlantDate, wateringPresentation } from "@/utils/wateringPresentation";

describe("wateringPresentation", () => {
  it("verwendet den übersetzten Text für den Status", () => {
    const result = wateringPresentation("OVERDUE", { "wateringStateReason.OVERDUE": "Overdue" });
    expect(result.label).toBe("Overdue");
    expect(result.color).toBe("#A42620");
  });

  it("verwendet ohne Übersetzung den Standardtext", () => {
    expect(wateringPresentation("NOT_DUE", {}).label).toBe("Nicht giessen");
    expect(wateringPresentation("DUE_SOON", {}).label).toBe("Bald giessen");
    expect(wateringPresentation("UNKNOWN", {}).label).toBe("Giessstatus unbekannt");
  });
});

describe("formatPlantDate", () => {
  it("formatiert ein ISO-Datum ohne Zeitzonenumrechnung", () => {
    expect(formatPlantDate("2026-12-19")).toBe("19.12.2026");
    expect(formatPlantDate("2026-12-19T10:30:00")).toBe("19.12.2026");
  });

  it("zeigt bei fehlendem Datum einen Strich", () => {
    expect(formatPlantDate(null)).toBe("–");
    expect(formatPlantDate(undefined)).toBe("–");
  });

  it("lässt unbekannte Formate unverändert", () => {
    expect(formatPlantDate("unbekannt")).toBe("unbekannt");
  });
});
