import { ActivityIndicator, FlatList, Pressable, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { router } from "expo-router";
import LeafunoHeader from "../../components/LeafunoHeader";
import WateringBadge from "../../components/WateringBadge";
import { usePlantOverview } from "../../hooks/usePlantOverview";
import { colors, globalStyles } from "../../styles/globalStyle";
import { formatPlantDate } from "../../utils/wateringPresentation";
import type { WateringStateResult } from "../../types/WateringStateResult";

/** Only overdue and today's plants need attention in this view. */
const WateringScreen = () => {
  const { data, watering, translations, loading, error, refresh } = usePlantOverview();
  const due = watering
    .filter((entry) => entry.reason === "OVERDUE" || entry.reason === "DUE_TODAY")
    .sort((a, b) => (a.nextWateringDate ?? "").localeCompare(b.nextWateringDate ?? ""));

  const renderPlant = ({ item }: { item: WateringStateResult }) => {
    const location = data?.locations.find((entry) => entry.id === item.plant.locationId);
    const species = data?.species.find((entry) => entry.speciesId === item.plant.plantSpeciesId);
    const place = [location?.locationName, location?.spotName].filter(Boolean).join(" · ");
    return (
      <Pressable
        style={globalStyles.card}
        accessibilityRole="button"
        onPress={() => router.push({ pathname: "/(tabs_plants)/details", params: { id: item.plant.id } })}
      >
        <WateringBadge reason={item.reason} translations={translations} />
        <Text style={[globalStyles.name, styles.name]}>{item.plant.personalName}</Text>
        <Text style={styles.secondary}>{place || "Standort unbekannt"}</Text>
        <View style={styles.divider} />
        <View style={styles.dateRow}>
          <Text style={styles.secondary}>{translations["ui.plant.watering.recommendedDate"] ?? "Empfohlenes Giessdatum"}:</Text>
          <Text style={styles.secondary}>{formatPlantDate(item.nextWateringDate)}</Text>
        </View>
        {(species?.wateringCheckAlternative || species?.careNote) && (
          <View style={styles.guidance}>
            {species?.wateringCheckAlternative && (
              <Text style={styles.guidanceText}>{translations["ui.plant.watering.check"] ?? "Vor dem Giessen prüfen"}: {species.wateringCheckAlternative}</Text>
            )}
            {species?.careNote && (
              <Text style={styles.guidanceText}>{translations["ui.plant.watering.note"] ?? "Giesshinweis"}: {species.careNote}</Text>
            )}
          </View>
        )}
      </Pressable>
    );
  };

  return (
    <SafeAreaView style={globalStyles.container} edges={["top"]}>
      <LeafunoHeader />
      <Text style={globalStyles.headline}>Giessplan</Text>
      {!loading && !error && (
        <Text style={styles.intro}>Heute giessen · {due.length} Pflanzen fällig</Text>
      )}
      {loading && <ActivityIndicator color={colors.primary} />}
      {error && (
        <View style={globalStyles.card}>
          <Text style={globalStyles.error}>{error}</Text>
          <Text style={styles.retry} onPress={refresh}>Erneut versuchen</Text>
        </View>
      )}
      {!loading && !error && (
        <FlatList
          data={due}
          keyExtractor={(item) => item.plant.id}
          renderItem={renderPlant}
          refreshing={loading}
          onRefresh={refresh}
          contentContainerStyle={styles.list}
          ListEmptyComponent={<Text style={styles.secondary}>Heute muss keine Pflanze gegossen werden.</Text>}
        />
      )}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  intro: { color: colors.secondaryText, fontSize: 16, marginBottom: 14 },
  name: { marginTop: 10 },
  secondary: { fontSize: 13, color: colors.secondaryText, marginTop: 4 },
  dateRow: { flexDirection: "row", flexWrap: "wrap", columnGap: 4 },
  divider: { borderTopWidth: 1, borderTopColor: colors.border, marginTop: 12, marginBottom: 4 },
  guidance: { borderTopWidth: 1, borderTopColor: colors.border, marginTop: 12, paddingTop: 6, gap: 6 },
  guidanceText: { fontSize: 12, color: colors.text },
  list: { paddingBottom: 16 },
  retry: { color: colors.primary, fontWeight: "bold", marginTop: 8 },
});

export default WateringScreen;
