/**
 * Zeigt den gemeinsamen App-Kopf mit Leafuno-Symbol und Schaltfläche für die Einstellungen.
 */
import DataWarnings from "@/components/DataWarnings";
import { Image, Pressable, StyleSheet, Text, View } from "react-native";
import { SymbolView } from "expo-symbols";
import { router } from "expo-router";
import { useAppData } from "@/context/AppDataContext";
import { colors } from "@/styles/globalStyle";

/** Shared header with access to settings from every main screen. */
const LeafunoHeader = ({ settingsLabel }: { settingsLabel?: string }) => {
  const { translations } = useAppData();
  return (
  <>
  <View style={styles.header}>
    <View style={styles.icon}>
      <Image source={require("../../assets/images/leafuno-mark.png")} style={styles.mark} resizeMode="contain" accessible={false} />
    </View>
    <Text style={styles.brand}>Leafuno</Text>
    <Pressable accessibilityRole="button" accessibilityLabel={settingsLabel ?? translations["ui.mobile.nav.settings"] ?? "Einstellungen"}
      onPress={() => router.push("/settings")} style={styles.settings}>
      <SymbolView name={{ ios: "gearshape", android: "settings", web: "settings" }} tintColor="#FFFFFF" size={22} />
    </Pressable>
  </View>
  <DataWarnings />
  </>
  );
};
const styles = StyleSheet.create({
  header: { backgroundColor: colors.header, borderRadius: 8, paddingHorizontal: 14,
    paddingVertical: 10, flexDirection: "row", alignItems: "center", gap: 10, marginTop: 6 },
  icon: { backgroundColor: "#41775D", borderRadius: 20, width: 34, height: 34,
    alignItems: "center", justifyContent: "center" },
  mark: { width: 22, height: 26 },
  brand: { color: "#FFFFFF", fontSize: 22, fontWeight: "bold", flex: 1 },
  settings: { backgroundColor: "#41775D", width: 36, height: 36, borderRadius: 18,
    alignItems: "center", justifyContent: "center" },
});
export default LeafunoHeader;
