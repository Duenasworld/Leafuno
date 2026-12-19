/**
 * Listet Standorte mit optionalem Platznamen und Anzahl zugeordneter Pflanzen auf.
 * Die Suche berücksichtigt beide Namen.
 */
import { useState } from "react";
import { Pressable, StyleSheet, Text, TextInput, View } from "react-native";
import { router } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { colors, globalStyles } from "@/styles/globalStyle";

const LocationsScreen = () => {
  const { data, translations: t, loading, error, refresh } = usePlantOverview();
  const [query, setQuery] = useState("");
  const normalize = (value: string) => value.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLocaleLowerCase();
  const search = normalize(query.trim());
  const locations = (data?.locations ?? []).filter(location =>
    normalize([location.locationName, location.spotName].filter(Boolean).join(" ")).includes(search));
  return (
    <AreaScreen title={t["ui.mobile.nav.locations"] ?? "Standorte"} loading={loading} error={error} refresh={refresh}>
      <TextInput style={styles.search} value={query} onChangeText={setQuery}
        placeholder={t["ui.mobile.filter.locationSearch"] ?? "Standort suchen …"}
        accessibilityLabel={t["ui.mobile.filter.locationSearch"] ?? "Standort suchen …"} autoCorrect={false} />
      {locations.length === 0 && <Text style={globalStyles.description_small}>{t["ui.mobile.empty"] ?? "Keine Einträge vorhanden."}</Text>}
      {locations.map(location => {
        const count = (data?.plants ?? []).filter(plant => plant.locationId === location.id).length;
        return (
          <Pressable key={location.id} accessibilityRole="button" style={styles.card}
            onPress={() => router.push({ pathname: "/(tabs_plants)/locations/detail", params: { id: location.id } })}>
            <View style={styles.info}>
              <Text style={styles.name}>{location.locationName}</Text>
              {!!location.spotName && <Text style={styles.meta}>{location.spotName}</Text>}
              <Text style={styles.meta}>{count} {t["ui.mobile.nav.plants"] ?? "Pflanzen"}</Text>
            </View>
            <Text style={styles.chevron}>›</Text>
          </Pressable>
        );
      })}
    </AreaScreen>
  );
};
const styles = StyleSheet.create({
  search: { backgroundColor: colors.surface, borderColor: colors.border, borderWidth: 1, borderRadius: 8, padding: 12, marginBottom: 12, color: colors.text },
  card: { backgroundColor: colors.surface, borderColor: colors.border, borderWidth: 1,
    borderRadius: 8, padding: 12, marginBottom: 8, flexDirection: "row", alignItems: "flex-start", gap: 10 },
  info: { flex: 1, minWidth: 0, gap: 4 },
  name: { fontSize: 16, lineHeight: 22, fontWeight: "600", color: colors.text },
  meta: { fontSize: 13, color: colors.secondaryText },
  chevron: { fontSize: 22, color: colors.primary },
});
export default LocationsScreen;
