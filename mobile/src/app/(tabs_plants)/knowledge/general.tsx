/**
 * Zeigt Informationen zu Leafuno und verlinkt auf das Impressum.
 */
import Constants from "expo-constants";
import { Pressable, Text, View } from "react-native";
import { router } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import { globalStyles } from "@/styles/globalStyle";
import { usePlantOverview } from "@/hooks/usePlantOverview";

const GeneralScreen = () => {
  const { translations: t } = usePlantOverview();
  const version = Constants.expoConfig?.version ?? "–";
  return (
    <AreaScreen title={t["ui.mobile.nav.general"] ?? "Allgemeines"} back={() => router.back()}>
      <View style={globalStyles.card}>
        <Text style={globalStyles.sectionHeading}>{t["ui.about.title"] ?? "Über Leafuno"}</Text>
        <Text style={globalStyles.description_small}>
          {t["ui.about.description"] ?? "Leafuno hilft bei der Verwaltung von Pflanzen, Standorten und Giessplänen."}
        </Text>
        <Text style={globalStyles.description_small}>
          {t["ui.about.version"] ?? "Version"}: {version}
        </Text>
      </View>
      {/* Die Vision beschreibt das langfristige Ziel der Produktübersicht. */}
      <View style={globalStyles.card}>
        <Text style={globalStyles.sectionHeading}>{t["ui.about.vision.title"] ?? "Vision"}</Text>
        <Text style={globalStyles.description_small}>
          {t["ui.about.vision.description"] ?? "Leafuno soll Menschen dabei unterstützen, ihre Zimmerpflanzen gesund zu halten – auch ohne Vorwissen. Verständliche Pflegehinweise berücksichtigen die Pflanzenart und ihren Standort. Einschätzungen werden begründet und ersetzen keine sichere Diagnose."}
        </Text>
      </View>
      <View style={globalStyles.card}>
        <Pressable accessibilityRole="button" onPress={() => router.push("/(tabs_plants)/knowledge/imprint")}>
          <Text style={globalStyles.name}>{t["ui.mobile.nav.imprint"] ?? "Impressum"} ›</Text>
        </Pressable>
      </View>
    </AreaScreen>
  );
};
export default GeneralScreen;
