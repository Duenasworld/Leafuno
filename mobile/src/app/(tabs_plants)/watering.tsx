/**
 * Zeigt fällige Pflanzen und einen nach Datum gruppierten Giesskalender.
 * Pflegehinweise stammen aus dem Artenkatalog.
 */
import { useMemo, useState } from "react";
import { ActivityIndicator, FlatList, Pressable, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { router } from "expo-router";
import LeafunoHeader from "../../components/LeafunoHeader";
import WateringBadge from "../../components/WateringBadge";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { colors, globalStyles } from "@/styles/globalStyle";
import { formatPlantDate, wateringPresentation } from "@/utils/wateringPresentation";
import { buildInventoryIndex } from "@/utils/inventoryIndex";
import type { WateringStateResult } from "@/types/WateringStateResult";

/** Only overdue and today's plants need attention in this view. */
const WateringScreen = () => {
  const { data, watering, translations, loading, refreshing, error, refresh } = usePlantOverview();
  const index = useMemo(() => data ? buildInventoryIndex(data, watering) : null, [data, watering]);
  const [view, setView] = useState<"due" | "calendar">("due");
  const due = watering
    .filter((entry) => entry.reason === "OVERDUE" || entry.reason === "DUE_TODAY")
    .sort((a, b) => (a.nextWateringDate ?? "").localeCompare(b.nextWateringDate ?? ""));

  const today = new Date();
  const todayKey = [today.getFullYear(), String(today.getMonth() + 1).padStart(2, "0"),
    String(today.getDate()).padStart(2, "0")].join("-");
  const upcoming = watering
    .filter(entry => entry.nextWateringDate && (entry.reason === "OVERDUE" || entry.nextWateringDate.slice(0, 10) >= todayKey))
    .sort((a, b) => (a.nextWateringDate ?? "").localeCompare(b.nextWateringDate ?? ""));
  const days = [...new Set(upcoming.map(entry => entry.nextWateringDate!.slice(0, 10)))];

  const renderPlant = ({ item }: { item: WateringStateResult }) => {
    const location = index?.locations.get(item.plant.locationId);
    const species = index?.species.get(item.plant.plantSpeciesId);
    const place = [location?.locationName, location?.spotName].filter(Boolean).join(" · ");
    return (
      <Pressable
        style={globalStyles.card}
        accessibilityRole="button"
        onPress={() => router.push({ pathname: "/plant-details", params: { id: item.plant.id } })}
      >
        <WateringBadge reason={item.reason} translations={translations} />
        <Text style={[globalStyles.name, styles.name]}>{item.plant.personalName}</Text>
        <Text style={styles.secondary}>{place || translations["ui.mobile.unknownLocation"] || "Standort unbekannt"}</Text>
        <View style={styles.divider} />
        <View style={styles.dateRow}>
          <Text style={styles.secondary}>{translations["ui.plant.watering.recommendedDate"] ?? "Empfohlenes Giessdatum"}:</Text>
          <Text style={styles.secondary}>{formatPlantDate(item.nextWateringDate)}</Text>
        </View>
        {(species?.wateringCheckAlternative || species?.careNote) && (
          <View style={styles.guidance}>
            {!!species?.wateringCheckAlternative && (
              <Text style={styles.guidanceText}>{translations["ui.plant.watering.check"] ?? "Vor dem Giessen prüfen"}: {species.wateringCheckAlternative}</Text>
            )}
            {!!species?.careNote && (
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
      <Text style={globalStyles.headline}>{translations["ui.mobile.nav.watering"] ?? "Giessplan"}</Text>
      <View style={styles.switcher}>
        {(["due", "calendar"] as const).map(option => (
          <Pressable key={option} accessibilityRole="button" accessibilityState={{ selected: view === option }}
            onPress={() => setView(option)} style={[styles.tab, view === option && styles.selectedTab]}>
            <Text style={[styles.tabText, view === option && styles.selectedText]}>
              {option === "due" ? translations["ui.watering.view.due"] ?? "Fällig"
                : translations["ui.watering.view.calendar"] ?? "Kalender"}
            </Text>
          </Pressable>
        ))}
      </View>
      {!loading && !error && view === "due" && (
        <Text style={styles.intro}>{translations["wateringStateReason.DUE_TODAY"] ?? "Heute giessen"} · {due.length} {translations["ui.mobile.filter.due"] ?? "fällig"}</Text>
      )}
      {loading && <ActivityIndicator color={colors.primary} />}
      {!!error && (
        <View style={globalStyles.card}>
          <Text style={globalStyles.error}>{error}</Text>
          <Text style={styles.retry} onPress={refresh}>{translations["ui.mobile.retry"] ?? "Erneut versuchen"}</Text>
        </View>
      )}
      {!loading && !error && view === "due" && (
        <FlatList
          data={due}
          keyExtractor={(item) => item.plant.id}
          renderItem={renderPlant}
          refreshing={refreshing}
          onRefresh={refresh}
          contentContainerStyle={styles.list}
          ListEmptyComponent={<Text style={styles.secondary}>{translations["ui.mobile.nothingDue"] ?? "Heute muss keine Pflanze gegossen werden."}</Text>}
        />
      )}
      {!loading && !error && view === "calendar" && (
        <FlatList
          data={days}
          keyExtractor={day => day}
          refreshing={refreshing}
          onRefresh={refresh}
          contentContainerStyle={styles.list}
          ListEmptyComponent={<Text style={styles.secondary}>{translations["ui.watering.view.empty"] ?? "Keine kommenden Giessdaten vorhanden."}</Text>}
          renderItem={({ item: day }) => {
            const entries = upcoming.filter(entry => entry.nextWateringDate?.slice(0, 10) === day);
            const priority = ["OVERDUE", "DUE_TODAY", "DUE_SOON", "NOT_DUE", "UNKNOWN"] as const;
            const reason = priority.find(status => entries.some(entry => entry.reason === status)) ?? "UNKNOWN";
            const status = wateringPresentation(reason, translations);
            return (
              <View style={globalStyles.card}>
                <View style={[styles.dayHeading, { backgroundColor: status.background }]}>
                  <Text style={[globalStyles.name, { color: status.color }]}>{formatPlantDate(day)}</Text>
                </View>
                {entries.map(entry => (
                  <Pressable key={entry.plant.id} accessibilityRole="button"
                    onPress={() => router.push({ pathname: "/plant-details", params: { id: entry.plant.id } })}>
                    <Text style={styles.calendarPlant}>{entry.plant.personalName}</Text>
                  </Pressable>
                ))}
              </View>
            );
          }}
        />
      )}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  switcher: { flexDirection: "row", gap: 8, marginBottom: 14 },
  tab: { paddingHorizontal: 14, paddingVertical: 8, borderWidth: 1, borderColor: colors.border, borderRadius: 8 },
  selectedTab: { backgroundColor: colors.primary, borderColor: colors.primary },
  tabText: { color: colors.text, fontWeight: "600" },
  selectedText: { color: colors.surface },
  dayHeading: { paddingHorizontal: 10, paddingVertical: 6, borderRadius: 4 },
  calendarPlant: { color: colors.text, marginTop: 8 },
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
