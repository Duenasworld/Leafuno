/**
 * Zeigt Gerätesprache und Backend-Verbindung an.
 */
import { Platform, Text, View, Pressable, Linking } from "react-native";
import { router } from "expo-router";
import { getLocales } from "expo-localization";
import AreaScreen from "@/components/AreaScreen";
import { globalStyles } from "@/styles/globalStyle";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { API_URL } from "@/services/api";

const SettingsScreen = () => {
  // Texte kommen aus den Nachrichten des Backends. refresh lädt sie erneut.
  const { translations, refresh } = usePlantOverview();
  // Die bevorzugte Gerätesprache bestimmt die angezeigte Sprachkennung.
  const locale = getLocales()[0];
  const reload = () => refresh();

  return (
    <AreaScreen title={translations["ui.mobile.nav.settings"] ?? "Einstellungen"} back={() => router.back()}>
      {/* Die Sprache folgt dem Gerät. Der Link öffnet auf Mobilgeräten die Einstellungen. */}
      <View style={globalStyles.card}>
        <Text style={globalStyles.sectionHeading}>{translations["ui.mobile.settings.language"] ?? "Sprache"}</Text>
        <Text style={globalStyles.description_small}>{locale?.languageTag ?? "de"}</Text>
        <Text style={globalStyles.description_small}>{translations["ui.mobile.settings.automatic"] ?? "Wird vom Gerät übernommen."}</Text>
        {Platform.OS !== "web" && <Pressable onPress={() => { void Linking.openSettings().catch(() => {}); }}>
          <Text style={globalStyles.description_small}>{translations["ui.mobile.settings.open"] ?? "Geräteeinstellungen öffnen"} ›</Text>
        </Pressable>}
      </View>
      {/* Zeigt die konfigurierte API-Adresse und bietet einen erneuten Ladeversuch. */}
      <View style={globalStyles.card}>
        <Text style={globalStyles.sectionHeading}>{translations["ui.mobile.settings.connection"] ?? "Verbindung"}</Text>
        <Text style={globalStyles.description_small}>{API_URL ?? "–"}</Text>
        <Pressable onPress={reload}><Text style={globalStyles.description_small}>{translations["ui.mobile.settings.refresh"] ?? "Verbindung neu laden"}</Text></Pressable>
      </View>
    </AreaScreen>
  );
};
export default SettingsScreen;


