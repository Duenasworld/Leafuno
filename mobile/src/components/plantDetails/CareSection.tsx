/**
 * Zeigt artspezifische Pflegehinweise zu Standort, Temperatur, Giessintervall und Beschreibung, sofern diese vorhanden sind.
 */
import { StyleSheet, Text, View } from "react-native";
import { colors, globalStyles } from "../../styles/globalStyle";
import type { PlantSpecies } from "../../types/Species";

interface Props {
  species?: PlantSpecies;
  translations: Record<string, string>;
}

/** Species guidance, separate from the current location assessment. */
const CareSection = ({ species, translations }: Props) => (
  <View style={globalStyles.card}>
    <Text style={globalStyles.sectionHeading}>{translations["ui.plant.care.title"] ?? "Pflanzenpflege"}</Text>
    {!!species?.idealLocationDetail && (
      <Text style={styles.line}>{translations["ui.plant.care.location"] ?? "Idealer Standort"}: {species.idealLocationDetail}</Text>
    )}
    {!!species?.preferredTemperatureRange && (
      <Text style={styles.line}>{translations["ui.plant.care.temperature"] ?? "Temperaturbereich"}: {species.preferredTemperatureRange}</Text>
    )}
    {!!species?.wateringIntervalPractice && (
      <Text style={styles.line}>{translations["ui.plant.care.interval"] ?? "Giessintervall"}: {species.wateringIntervalPractice}</Text>
    )}
    {!!species?.description && <Text style={styles.line}>{species.description}</Text>}
  </View>
);

const styles = StyleSheet.create({
  line: { color: colors.text, marginTop: 6 },
});

export default CareSection;