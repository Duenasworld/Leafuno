/**
 * Zeigt die Pflanzenliste mit Status- und Standortfiltern.
 * Verknüpft jede Karte mit der Detailansicht der Pflanze.
 */
import LocationFilter from "@/components/LocationFilter";
import { useMemo, useState } from "react";
import { ActivityIndicator, FlatList, Pressable, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { router } from "expo-router";
import LeafunoHeader from "../../components/LeafunoHeader";
import PlantCard from "../../components/PlantCard";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { colors, globalStyles } from "@/styles/globalStyle";
import { buildInventoryIndex, matchesPlantFilter, type PlantFilter } from "@/utils/inventoryIndex";
import type { PlantList } from "@/types/Plant";

type Filter = PlantFilter;

const PlantScreen = () => {
  const { data, watering, translations, loading, refreshing, error, refresh } = usePlantOverview();
  const [filter, setFilter] = useState<Filter>("all");
  const [locationIds, setLocationIds] = useState<string[]>([]);
  const plants = data?.plants ?? [];
  const index = useMemo(() => data ? buildInventoryIndex(data, watering) : null, [data, watering]);
  const states = index?.watering;
  const dueCount = plants.filter(plant => {
    const reason = states?.get(plant.id)?.reason;
    return reason === "OVERDUE" || reason === "DUE_TODAY";
  }).length;
  const soonCount = plants.filter(plant => states?.get(plant.id)?.reason === "DUE_SOON").length;
  const rooms = (data?.locations ?? []).map(room => ({
    ...room, count: index?.counts.get(room.id) ?? 0,
  })).filter(room => room.count > 0);
  const visible = plants.filter(plant => matchesPlantFilter(
    plant, states?.get(plant.id)?.reason, filter, locationIds,
  ));
  const filters: { key: Filter; label: string; count: number }[] = [
    { key: "all", label: translations["ui.mobile.filter.all"] ?? "Alle", count: plants.length },
    { key: "due", label: translations["ui.mobile.filter.due"] ?? "Fällig", count: dueCount },
    { key: "soon", label: translations["ui.mobile.filter.soon"] ?? "Bald", count: soonCount },
  ];
  const renderPlant = ({ item }: { item: PlantList }) => {
    const species = index?.species.get(item.plantSpeciesId);
    const location = index?.locations.get(item.locationId);
    return (
      <PlantCard name={item.personalName} species={species?.name} speciesId={item.plantSpeciesId}
        room={location?.locationName ?? translations["ui.mobile.unknownLocation"] ?? "Standort unbekannt"}
        reason={states?.get(item.id)?.reason ?? "UNKNOWN"} translations={translations}
        onPress={() => router.push({ pathname: "/plant-details", params: { id: item.id } })}
      />
    );
  };

  return (
    <SafeAreaView style={globalStyles.container} edges={["top"]}>
      <LeafunoHeader />
      <Text style={styles.heading}>{translations["ui.main.heading.myPlants"] ?? "Meine Pflanzen"}</Text>
      {!loading && !error && (
        <>
          <Text style={styles.summary}>
            {plants.length} {translations["ui.mobile.summary.plants"] ?? "Pflanzen insgesamt"} · {dueCount} {translations["ui.mobile.summary.due"] ?? "fällig"}
          </Text>
          <View style={styles.filters}>
            {filters.map((entry) => (
              <Pressable key={entry.key} accessibilityRole="button" accessibilityState={{ selected: filter === entry.key }}
                onPress={() => setFilter(entry.key)} style={[styles.filter, filter === entry.key && styles.selected]}>
                <Text style={[styles.filterText, filter === entry.key && styles.selectedText]}>{entry.label} ({entry.count})</Text>
              </Pressable>
            ))}
          </View>
          <LocationFilter locations={rooms} selected={locationIds} onChange={setLocationIds} translations={translations} />
        </>
      )}
      {loading && <ActivityIndicator color={colors.primary} />}
      {!!error && (
        <View style={globalStyles.card}>
          <Text style={globalStyles.error}>{error}</Text>
          <Text style={styles.retry} onPress={refresh}>{translations["ui.mobile.retry"] ?? "Erneut versuchen"}</Text>
        </View>
      )}
      {!loading && !error && (
        <FlatList data={visible} keyExtractor={(item) => item.id} renderItem={renderPlant}
          onRefresh={refresh} refreshing={refreshing} contentContainerStyle={styles.list}
          ListEmptyComponent={<Text style={styles.summary}>{translations["ui.mobile.filter.empty"] ?? "Keine passenden Pflanzen."}</Text>}
        />
      )}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  heading: { fontSize: 24, fontWeight: "700", color: colors.text, marginTop: 16 },
  summary: { fontSize: 14, color: colors.secondaryText, marginTop: 4 },
  filters: { flexDirection: "row", flexWrap: "wrap", gap: 6, marginVertical: 12 },
  filter: { backgroundColor: colors.surface, borderWidth: 1, borderColor: colors.border, borderRadius: 16, paddingHorizontal: 10, paddingVertical: 5 },
  selected: { backgroundColor: colors.primary, borderColor: colors.primary },
  filterText: { fontSize: 13, color: colors.text, fontWeight: "500" },
  selectedText: { color: colors.surface },
  list: { paddingBottom: 16 },
  retry: { color: colors.primary, fontWeight: "600", marginTop: 8 },
});
export default PlantScreen;