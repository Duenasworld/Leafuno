/**
 * Zeigt den Giessstatus und die letzten sowie empfohlenen Giessdaten einer Pflanze.
 * Die Farbe wird aus dem Status abgeleitet.
 */
import { StyleSheet, Text, View } from "react-native";
import { colors, globalStyles } from "../../styles/globalStyle";
import { formatPlantDate, wateringPresentation } from "../../utils/wateringPresentation";
import type { WateringStateResult } from "../../types/WateringStateResult";
import type { PlantList } from "../../types/Plant";

interface Props {
  plant: PlantList;
  watering?: WateringStateResult;
  translations: Record<string, string>;
}

/** Shows the current watering status and dates. */
const WateringSection = ({ plant, watering, translations }: Props) => {
  const status = wateringPresentation(watering?.reason ?? "UNKNOWN", translations);
  return (
    <View style={styles.section}>
      <Text style={globalStyles.sectionHeading}>{translations["ui.mobile.section.watering"] ?? "Bewässerung"}</Text>
      <View style={[styles.banner, { backgroundColor: status.background }]}>
        <Text style={[styles.status, { color: status.color }]}>{status.label}</Text>
      </View>
      <Text style={styles.label}>
        {translations["ui.plant.label.lastWatered"] ?? "Zuletzt gegossen"}: {formatPlantDate(plant.lastWateredDate)}
      </Text>
      <View style={styles.dateRow}>
        <Text style={styles.label}>{translations["ui.plant.watering.nextDate"] ?? "Nächstes Giessdatum"}:</Text>
        <Text style={styles.label}>{formatPlantDate(watering?.nextWateringDate)}</Text>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  section: { paddingHorizontal: 20, paddingTop: 16 },
  banner: { marginTop: 8, alignSelf: "stretch", borderRadius: 4, paddingHorizontal: 8, paddingVertical: 4, alignItems: "center" },
  status: { fontSize: 16, fontWeight: "bold", textAlign: "center" },
  dateRow: { flexDirection: "row", flexWrap: "wrap", columnGap: 4 },
  label: { fontSize: 13, color: colors.text, marginTop: 6 },
});

export default WateringSection;