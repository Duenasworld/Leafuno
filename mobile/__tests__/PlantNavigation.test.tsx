/**
 * Prüft, ob der Artenlink der Pflanzenkarte die Detailroute mit der richtigen ID öffnet.
 */
import { fireEvent, render } from "@testing-library/react-native";
import { router } from "expo-router";
import PlantHeader from "../src/components/plantDetails/PlantHeader";
import type { PlantSpecies } from "../src/types/Species";
import type { PlantList } from "../src/types/Plant";

jest.mock("expo-router", () => ({ router: { push: jest.fn() } }));
jest.mock("../src/services/api", () => ({ API_URL: undefined }));

it("öffnet die Art aus den Pflanzendetails", async () => {
  const plant: PlantList = {
    id: "p1", personalName: "Peterli", locationId: "r1", plantSpeciesId: "s1",
    lastWateredDate: "", plantNotes: null, creationDateTime: "", updateDateTime: "",
    createdBy: "", updatedBy: "",
  };
  const species: PlantSpecies = {
    speciesId: "s1", name: "Fensterblatt", botanicalName: "Monstera deliciosa",
    synonyms: [], family: null, lightLevel: "", temperatureLevel: "", humidityLevel: null,
    baseIntervalDays: 7, idealLocationDetail: null, preferredTemperatureRange: null,
    wateringIntervalPractice: null, wateringCheckAlternative: null, description: null,
    careNote: null, creationDateTime: "", updateDateTime: "", createdBy: "", updatedBy: "", sources: [],
  };
  const screen = await render(<PlantHeader plant={plant} species={species} translations={{}} />);
  await fireEvent.press(screen.getByText(/Fensterblatt ›/));
  expect(router.push).toHaveBeenCalledWith({ pathname: "/species-details", params: { id: "s1" } });
});
