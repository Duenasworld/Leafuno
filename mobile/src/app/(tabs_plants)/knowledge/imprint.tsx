/**
 * Zeigt die öffentlichen Angaben aus der Impressumskonfiguration.
 * Solange keine Angaben eingetragen sind, wird ein Hinweis angezeigt.
 */
import { Linking, Text, View } from "react-native";
import { router } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import { imprint } from "@/config/imprint";
import { globalStyles } from "@/styles/globalStyle";
import { usePlantOverview } from "@/hooks/usePlantOverview";

const ImprintScreen = () => {
  const { translations: t } = usePlantOverview();
  const hasDetails = [imprint.name, imprint.address, imprint.email].some(value => value.trim().length > 0);
  return (
    <AreaScreen title={t["ui.mobile.nav.imprint"] ?? "Impressum"} back={() => router.back()}>
      <View style={globalStyles.card}>
        {!hasDetails && <Text style={globalStyles.description_small}>
          {t["ui.mobile.imprint.pending"] ?? "Angaben zum Herausgeber sind noch nicht hinterlegt."}
        </Text>}
        {!!imprint.name && <Text style={globalStyles.description_small}>{t["ui.imprint.name"] ?? "Verantwortlich"}: {imprint.name}</Text>}
        {!!imprint.address && <Text style={globalStyles.description_small}>{t["ui.imprint.address"] ?? "Adresse"}: {imprint.address}</Text>}
        {!!imprint.email && <Text selectable style={globalStyles.description_small}>{t["ui.imprint.email"] ?? "E-Mail"}: {imprint.email}</Text>}
      </View>
      <View style={globalStyles.card}>
        <Text style={globalStyles.description_small}>
          {t["ui.imprint.project"] ?? "Diese App wurde im Rahmen der Modulprüfungsarbeit an der ZHAW CAS OOP erstellt."}
        </Text>
        <Text style={[globalStyles.description_small, { marginTop: 22 }]}>
          {t["ui.imprint.more"] ?? "Weitere Informationen und Quellcode"}
        </Text>
        {!!imprint.projectUrl && <Text accessibilityRole="link" style={[globalStyles.description_small, { textDecorationLine: "underline", marginTop: 0 }]}
          onPress={() => { void Linking.openURL(imprint.projectUrl).catch(() => {}); }}>
          {imprint.projectUrl}
        </Text>}
      </View>
    </AreaScreen>
  );
};
export default ImprintScreen;
