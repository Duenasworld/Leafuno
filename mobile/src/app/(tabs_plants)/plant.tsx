import { useMemo, useState } from "react";
import { ActivityIndicator, FlatList, Pressable, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { router } from "expo-router";
import LeafunoHeader from "../../components/LeafunoHeader";
import PlantCard from "../../components/PlantCard";
import { usePlantOverview } from "../../hooks/usePlantOverview";
import { colors, globalStyles } from "../../styles/globalStyle";
import type { PlantList } from "../../types/Plant";

type Filter = { type: "all" | "due" | "soon" } | { type: "room"; id: string };

const PlantScreen = () => {
  const { data, watering, translations, loading, error, refresh } = usePlantOverview();
  const [filter, setFilter] = useState<Filter>({ type: "all" });
  const plants = data?.plants ?? [];
  const states = useMemo(() => new Map(watering.map((entry) => [entry.plant.id, entry])), [watering]);
  const isDue = (plant: PlantList) => {
    const reason = states.get(plant.id)?.reason;
    return reason === "OVERDUE" || reason === "DUE_TODAY";
  };
  const dueCount = plants.filter(isDue).length;
  const soonCount = plants.filter((plant) => states.get(plant.id)?.reason === "DUE_SOON").length;
  const rooms = (data?.locations ?? []).map((room) => ({
    ...room, count: plants.filter((plant) => plant.locationId === room.id).length,
  })).filter((room) => room.count > 0);
  const visible = plants.filter((plant) => {
    if (filter.type === "due") return isDue(plant);
    if (filter.type === "soon") return states.get(plant.id)?.reason === "DUE_SOON";
    if (filter.type === "room") return plant.locationId === filter.id;
    return true;
  });
  const filters: { key: string; filter: Filter; label: string; count: number }[] = [
    { key: "all", filter: { type: "all" }, label: translations["ui.mobile.filter.all"] ?? "Alle", count: plants.length },
    { key: "due", filter: { type: "due" }, label: translations["ui.mobile.filter.due"] ?? "Fällig", count: dueCount },
    { key: "soon", filter: { type: "soon" }, label: translations["ui.mobile.filter.soon"] ?? "Bald", count: soonCount },
    ...rooms.map((room) => ({ key: "room:" + room.id, filter: { type: "room" as const, id: room.id }, label: room.locationName, count: room.count })),
  ];
  const activeKey = filter.type === "room" ? "room:" + filter.id : filter.type;
  const renderPlant = ({ item }: { item: PlantList }) => {
    const species = data?.species.find((entry) => entry.speciesId === item.plantSpeciesId);
    const location = data?.locations.find((entry) => entry.id === item.locationId);
    return (
      <PlantCard name={item.personalName} species={species?.name} speciesId={item.plantSpeciesId}
        room={location?.locationName ?? translations["ui.plant.label.location"] ?? "Standort unbekannt"}
        reason={states.get(item.id)?.reason ?? "UNKNOWN"} translations={translations}
        onPress={() => router.push({ pathname: "/(tabs_plants)/details", params: { id: item.id } })}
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
              <Pressable key={entry.key} accessibilityRole="button" accessibilityState={{ selected: activeKey === entry.key }}
                onPress={() => setFilter(entry.filter)} style={[styles.filter, activeKey === entry.key && styles.selected]}>
                <Text style={[styles.filterText, activeKey === entry.key && styles.selectedText]}>{entry.label} ({entry.count})</Text>
              </Pressable>
            ))}
          </View>
        </>
      )}
      {loading && <ActivityIndicator color={colors.primary} />}
      {error && (
        <View style={globalStyles.card}>
          <Text style={globalStyles.error}>{error}</Text>
          <Text style={styles.retry} onPress={refresh}>Erneut versuchen</Text>
        </View>
      )}
      {!loading && !error && (
        <FlatList data={visible} keyExtractor={(item) => item.id} renderItem={renderPlant}
          onRefresh={refresh} refreshing={loading} contentContainerStyle={styles.list}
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