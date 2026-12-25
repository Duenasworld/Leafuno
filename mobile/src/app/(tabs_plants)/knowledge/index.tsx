/**
 * Bietet den Einstieg in den Artenkatalog und die allgemeinen Informationen.
 */
import { Pressable, Text, View } from "react-native";
import { router } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import { globalStyles } from "@/styles/globalStyle";
import { usePlantOverview } from "@/hooks/usePlantOverview";

const KnowledgeScreen = () => {
  const { translations } = usePlantOverview();
  return (
    <AreaScreen title={translations["ui.mobile.nav.knowledge"] ?? "Wissen"}>
      <View style={globalStyles.card}>
        <Pressable accessibilityRole="button" onPress={() => router.push("/(tabs_plants)/knowledge/catalog")}>
          <Text style={globalStyles.name}>{translations["ui.mobile.nav.catalog"] ?? "Artenkatalog"} ›</Text>
          <Text style={globalStyles.description_small}>{translations["ui.main.heading.catalog"] ?? "Pflanzenarten im Katalog"}</Text>
        </Pressable>
      </View>
      <View style={globalStyles.card}>
        <Pressable accessibilityRole="button" onPress={() => router.push("/(tabs_plants)/knowledge/general")}>
          <Text style={globalStyles.name}>{translations["ui.mobile.nav.general"] ?? "Allgemeines"} ›</Text>
        </Pressable>
      </View>
    </AreaScreen>
  );
};
export default KnowledgeScreen;
