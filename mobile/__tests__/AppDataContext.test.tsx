/**
 * Prüft den gemeinsamen Datenstand und das manuelle Aktualisieren.
 */
import { fireEvent, render, waitFor } from "@testing-library/react-native";
import { Pressable, Text } from "react-native";
import { AppDataProvider, useAppData } from "../src/context/AppDataContext";
import { loadInventory } from "../src/services/inventory";
import { loadTranslations } from "../src/services/translations";

jest.mock("../src/services/inventory", () => ({ loadInventory: jest.fn() }));
jest.mock("../src/services/translations", () => ({ loadTranslations: jest.fn() }));

const Consumer = () => {
  const { data, refresh, ensureFresh } = useAppData();
  return <>
    <Text>{data ? "loaded" : "loading"}</Text>
    <Pressable onPress={ensureFresh}><Text>check</Text></Pressable>
    <Pressable onPress={refresh}><Text>refresh</Text></Pressable>
  </>;
};

beforeEach(() => {
  jest.clearAllMocks();
  jest.mocked(loadInventory).mockResolvedValue({
    inventory: { plants: [], locations: [], species: [] }, watering: [],
  });
  jest.mocked(loadTranslations).mockResolvedValue({});
});

it("teilt geladene Daten und lädt frische Daten nur bei Bedarf erneut", async () => {
  const screen = await render(<AppDataProvider><Consumer /><Consumer /></AppDataProvider>);
  await waitFor(() => expect(screen.getAllByText("loaded")).toHaveLength(2));
  expect(loadInventory).toHaveBeenCalledTimes(1);
  await fireEvent.press(screen.getAllByText("check")[0]);
  expect(loadInventory).toHaveBeenCalledTimes(1);
  await fireEvent.press(screen.getAllByText("refresh")[0]);
  await waitFor(() => expect(loadInventory).toHaveBeenCalledTimes(2));
});

it("zeigt bei einem Ladefehler einen Fehlerzustand", async () => {
  jest.mocked(loadInventory).mockRejectedValueOnce(new Error("network"));
  const ErrorConsumer = () => {
    const { error } = useAppData();
    return <Text>{error ?? "no error"}</Text>;
  };
  const screen = await render(<AppDataProvider><ErrorConsumer /></AppDataProvider>);
  await waitFor(() => expect(screen.getByText("Daten konnten nicht geladen werden.")).toBeTruthy());
});
