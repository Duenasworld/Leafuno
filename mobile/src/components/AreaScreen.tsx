/**
 * Gemeinsamer Rahmen für Unterseiten mit Kopfzeile, sicherem Bildschirmbereich und scrollbarem Inhalt.
 * Unterstützt Untertitel, Zurück-Navigation sowie Lade- und Fehlerzustände.
 */
import { ActivityIndicator, Pressable, ScrollView, StyleSheet, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { colors, globalStyles } from "@/styles/globalStyle";
import { useAppData } from "@/context/AppDataContext";
import LeafunoHeader from "@/components/LeafunoHeader";

interface Props {
  title: string;
  subtitle?: string | null;
  loading?: boolean;
  error?: string | null;
  refresh?: () => void;
  children: React.ReactNode;
  back?: () => void;
}
/** Common frame for secondary screens. */
const AreaScreen = ({ title, subtitle, loading, error, refresh, children, back }: Props) => {
  const { translations: t } = useAppData();
  return (
  <SafeAreaView style={globalStyles.container} edges={["top", "bottom"]}>
    <LeafunoHeader />
    <ScrollView contentContainerStyle={styles.body}>
      {back && <Pressable accessibilityRole="button" onPress={back}><Text style={styles.link}>‹ {t["ui.mobile.back"] ?? "Zurück"}</Text></Pressable>}
      <Text style={[globalStyles.headline, !!subtitle?.trim() && styles.titleWithSubtitle]}>{title}</Text>
      {!!subtitle?.trim() && <Text style={styles.subtitle}>{subtitle}</Text>}
      {loading ? <ActivityIndicator color={colors.primary} /> : error ? (
        <View style={globalStyles.card}>
          <Text style={globalStyles.error}>{error}</Text>
          {refresh && <Pressable onPress={refresh}><Text style={styles.link}>{t["ui.mobile.retry"] ?? "Erneut versuchen"}</Text></Pressable>}
        </View>
      ) : children}
    </ScrollView>
  </SafeAreaView>
  );
};
const styles = StyleSheet.create({
  titleWithSubtitle: { marginBottom: 2 },
  subtitle: { fontSize: 16, color: colors.secondaryText, marginBottom: 12 },
  body: { paddingBottom: 20 },
  link: { color: colors.primary, fontWeight: "600", marginTop: 12 },
});
export default AreaScreen;
