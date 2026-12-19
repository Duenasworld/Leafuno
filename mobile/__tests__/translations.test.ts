/**
 * Simuliert Gerätesprachen und prüft die angeforderte Übersetzung.
 */
import { getLocales } from "expo-localization";
import { loadTranslations } from "../src/services/translations";

jest.mock("expo-localization", () => ({ getLocales: jest.fn() }));
jest.mock("../src/services/api", () => ({ API_URL: "http://test-backend" }));

const fetchMock = jest.fn();
const originalFetch = global.fetch;

beforeEach(() => {
  jest.clearAllMocks();
  global.fetch = fetchMock as typeof fetch;
  fetchMock.mockResolvedValue({
    ok: true,
    json: async () => ({ "wateringStateReason.DUE_TODAY": "translated" }),
  });
});

afterAll(() => {
  global.fetch = originalFetch;
  jest.restoreAllMocks();
});

describe("loadTranslations", () => {
  it.each([
    ["de", "de"], ["en", "en"], ["fr", "fr"], ["it", "it"],
    ["es", "de"], [null, "de"],
  ])("wählt für %s die Sprache %s", async (deviceLanguage, expected) => {
    jest.mocked(getLocales).mockReturnValue(
      [{ languageCode: deviceLanguage } as ReturnType<typeof getLocales>[number]],
    );
    const texts = await loadTranslations();
    expect(fetchMock).toHaveBeenCalledWith("http://test-backend/translations/" + expected);
    expect(texts["wateringStateReason.DUE_TODAY"]).toBe("translated");
  });

  it("meldet einen Fehler bei fehlgeschlagener Übersetzungsanfrage", async () => {
    fetchMock.mockResolvedValueOnce({ ok: false });
    await expect(loadTranslations()).rejects.toThrow();
  });
});

