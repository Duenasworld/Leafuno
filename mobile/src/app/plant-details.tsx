/**
 * Setzt die Detailansicht einer anhand ihrer ID geladenen Pflanze zusammen.
 * Lade- und Fehlerzustände bleiben innerhalb des sicheren Bildschirmbereichs.
 */
import AuditDetails from "@/components/AuditDetails";
import { router, useLocalSearchParams } from "expo-router";
import { ActivityIndicator, Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";

import { colors, globalStyles } from "@/styles/globalStyle";
import { usePlantDetails } from "@/hooks/usePlantDetails";
import ErrorView from "../components/ErrorView";
import PlantHeader from "../components/plantDetails/PlantHeader";
import WateringSection from "../components/plantDetails/WateringSection";
import LocationAssessment from "../components/plantDetails/LocationAssessment";
import CareSection from "../components/plantDetails/CareSection";
import NotesSection from "../components/plantDetails/NotesSection";

/** Composes the plant detail sections. Data loading lives in usePlantDetails. */
const Details = () => {
  const { id } = useLocalSearchParams<{ id?: string }>();
  const { plant, location, species, watering, translations, error, light, temperature, assessmentError, loaded } =
    usePlantDetails(id);

  const renderContent = () => {
    if (!id) return <ErrorView message={translations["ui.mobile.noPlantSelected"] ?? "Keine Pflanze ausgewählt."} />;
    if (error) return <ErrorView message={error} />;
    if (!loaded) return <ActivityIndicator size="large" color={colors.primary} />;
    if (!plant) return <ErrorView message={translations["ui.mobile.plantNotFound"] ?? "Pflanze nicht gefunden."} />;

    return (
      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={styles.content}>
        <View style={styles.plantCard}>
          <PlantHeader key={species?.speciesId ?? id} plant={plant} species={species} location={location} translations={translations} />
          <WateringSection plant={plant} watering={watering} translations={translations} />
          <LocationAssessment light={light} temperature={temperature} notes={location?.locationNotes} error={assessmentError} translations={translations} />
        </View>
        <CareSection species={species} translations={translations} />
        <NotesSection notes={plant.plantNotes} title={translations["ui.plant.label.notes"] ?? "Eigene Notizen"} />
        <View style={globalStyles.card}>
          <AuditDetails record={plant} translations={translations} />
        </View>
      </ScrollView>
    );
  };

  return (
    <SafeAreaView style={globalStyles.container} edges={["top"]}>
      <Pressable accessibilityRole="button" onPress={() => router.canGoBack() ? router.back() : router.replace("/(tabs_plants)/plant")}>
        <Text style={globalStyles.description_small}>‹ {translations["ui.mobile.back"] ?? "Zurück"}</Text>
      </Pressable>
      <Text style={globalStyles.headline}>{translations["ui.mobile.plantDetails"] ?? "Pflanzendetails"}</Text>
      {renderContent()}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  content: { paddingBottom: 24 },
  plantCard: {
    backgroundColor: colors.surface,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: colors.border,
    overflow: "hidden",
    marginBottom: 12,
  },
});

export default Details;
