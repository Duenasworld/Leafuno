/**
 * Prüft die sichtbaren Inhalte und Aktionen einer Pflanzenkarte.
 */
import { fireEvent, render } from "@testing-library/react-native";
import PlantCard from "../src/components/PlantCard";

const props = {
  name: "Peterli",
  species: "Köstliches Fensterblatt",
  room: "Wohnzimmer",
  reason: "DUE_TODAY" as const,
  translations: { "wateringStateReason.DUE_TODAY": "Heute giessen" },
  onPress: jest.fn(),
};

describe("PlantCard", () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it("zeigt Name, Art, Standort und Giessstatus", async () => {
    const screen = await render(<PlantCard {...props} />);
    expect(screen.getByText("Peterli")).toBeTruthy();
    expect(screen.getByText(/Köstliches Fensterblatt.*Wohnzimmer/)).toBeTruthy();
    expect(screen.getByText("Heute giessen")).toBeTruthy();
  });

  it("ruft beim Antippen die Detailaktion auf", async () => {
    const screen = await render(<PlantCard {...props} />);
    await fireEvent.press(screen.getByText("Peterli"));
    expect(props.onPress).toHaveBeenCalledTimes(1);
  });

  it("zeigt die Giessaktion nur, wenn sie übergeben wird", async () => {
    const screen = await render(<PlantCard {...props} />);
    expect(screen.queryByText("Gegossen")).toBeNull();
  });

  it("ruft die optionale Giessaktion auf", async () => {
    const onQuickWater = jest.fn();
    const screen = await render(<PlantCard {...props} onQuickWater={onQuickWater} />);
    await fireEvent.press(screen.getByText("Gegossen"), { stopPropagation: jest.fn() });
    expect(onQuickWater).toHaveBeenCalledTimes(1);
    expect(props.onPress).not.toHaveBeenCalled();
  });
});
