import { fireEvent, render } from "@testing-library/react-native";
import DataWarnings from "../src/components/DataWarnings";
import { useAppData } from "../src/context/AppDataContext";
import { validImageCredit } from "../src/hooks/useImageCredit";

jest.mock("../src/context/AppDataContext", () => ({ useAppData: jest.fn() }));

const baseData: ReturnType<typeof useAppData> = { data: null, warnings: [], watering: [], translations: {}, loading: false, refreshing: false, error: null, refresh: jest.fn(), ensureFresh: jest.fn() };

it("zeigt Lade-Warnungen aufklappbar mit übersetztem Text und Kontext", async () => {
  jest.mocked(useAppData).mockReturnValue({
    ...baseData,
    warnings: [{ code: "FILE_LOAD_ERROR", context: "plants.json" }],
    translations: { "userCode.FILE_LOAD_ERROR": "Datei konnte nicht geladen werden" },
  });
  const screen = await render(<DataWarnings />);
  expect(screen.queryByText(/plants.json/)).toBeNull();
  await fireEvent.press(screen.getByText(/Datenwarnungen/));
  expect(screen.getByText(/Datei konnte nicht geladen werden.*plants.json/)).toBeTruthy();
});

it("zeigt ohne Warnungen keinen Hinweis", async () => {
  jest.mocked(useAppData).mockReturnValue({
    ...baseData,
  });
  const screen = await render(<DataWarnings />);
  expect(screen.queryByText(/Datenwarnungen/)).toBeNull();
});

it("akzeptiert nur vollständige Bildnachweise mit Weblinks", () => {
  const credit = { author: "Author", license: "CC BY 4.0",
    source: "https://example.org/photo", licenseUrl: "https://creativecommons.org/licenses/by/4.0/" };
  expect(validImageCredit(credit)).toBe(true);
  expect(validImageCredit({ ...credit, source: "" })).toBe(false);
  expect(validImageCredit({ ...credit, licenseUrl: "javascript:alert(1)" })).toBe(false);
  expect(validImageCredit(null)).toBe(false);
});

