/**
 * Zeigt Licht- und Temperaturstufe, Notizen und zugeordnete Pflanzen eines Standorts.
 * Die Änderungsnachweise stehen am Ende.
 */
import { Pressable, StyleSheet, Text, View } from "react-native";
import { router, useLocalSearchParams } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import AuditDetails from "@/components/AuditDetails";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { colors, globalStyles } from "@/styles/globalStyle";

const LocationDetail = () => {
  const { id } = useLocalSearchParams<{ id?: string }>();
  const { data, translations: t, loading, error, refresh } = usePlantOverview();
  const location = data?.locations.find(entry => entry.id === id);
  const plants = data?.plants.filter(plant => plant.locationId === id) ?? [];
  return (
    <AreaScreen title={location?.locationName ?? t["ui.mobile.nav.locations"] ?? "Standorte"}
      subtitle={location?.spotName} loading={loading} error={error} refresh={refresh} back={() => router.back()}>
      {location ? (
        <>
          <View style={globalStyles.card}>
            <Text style={globalStyles.sectionHeading}>{t["ui.location.title.assessment"] ?? "Standortbewertung"}</Text>
            <Text style={styles.line}>{t["ui.location.label.lightLevel"] ?? "Lichtstufe"}: {t["lightLevel." + location.lightLevel] ?? location.lightLevel ?? "–"}</Text>
            <Text style={styles.line}>{t["ui.location.label.temperatureLevel"] ?? "Temperaturstufe"}: {t["temperatureLevel." + location.temperatureLevel] ?? location.temperatureLevel ?? "–"}</Text>
          </View>
          <View style={globalStyles.card}>
            <Text style={globalStyles.sectionHeading}>{t["ui.location.label.notes"] ?? "Standortnotizen"}</Text>
            <Text style={styles.line}>{location.locationNotes?.trim() || "–"}</Text>
          </View>
          <View style={globalStyles.card}>
            <Text style={globalStyles.sectionHeading}>{t["ui.location.assignedPlants"] ?? "Erfasste Pflanzen"}</Text>
            {plants.length === 0 && <Text style={styles.line}>{t["ui.mobile.empty"] ?? "Keine Einträge vorhanden."}</Text>}
            {plants.map(plant => (
              <Pressable key={plant.id} accessibilityRole="button"
                onPress={() => router.push({ pathname: "/plant-details", params: { id: plant.id } })}>
                <Text style={styles.link}>{plant.personalName} ›</Text>
              </Pressable>
            ))}
          </View>
          <View style={globalStyles.card}>
            <AuditDetails record={location} translations={t} />
          </View>
        </>
      ) : !loading && !error ? <Text>{t["ui.mobile.empty"] ?? "Keine Einträge vorhanden."}</Text> : null}
    </AreaScreen>
  );
};
const styles = StyleSheet.create({
  line: { color: colors.secondaryText, fontSize: 15, marginTop: 6 },
  link: { color: colors.primary, fontSize: 15, marginTop: 8 },
});
export default LocationDetail;
