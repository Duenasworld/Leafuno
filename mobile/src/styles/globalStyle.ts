/**
 * Definiert die gemeinsame Farbpalette und wiederverwendbare Layout- und Textstile.
 * Spezielle Stile bleiben bei der jeweiligen Komponente.
 */
import { StyleSheet } from "react-native";

export const colors = {
  background: "#F3F2ED",
  surface: "#FFFFFF",
  primary: "#306B52",
  header: "#285943",
  text: "#172B25",
  secondaryText: "#58675F",
  border: "#D6DED4",
  leafTint: "#DDE8D5",
};

export const globalStyles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.background, paddingHorizontal: 16 },
  sectionHeading: { fontSize: 15, fontWeight: "600", color: colors.text },
  headline: { fontSize: 28, fontWeight: "bold", color: colors.text, marginTop: 18, marginBottom: 12 },
  cardTitleRow: { flexDirection: "row", justifyContent: "space-between", alignItems: "center" },
  cardStatusColumn: { alignItems: "flex-end" },
  cardImage: { height: 120, backgroundColor: colors.leafTint, alignItems: "center", justifyContent: "center" },
  cardBody: { padding: 16 },
  card: {
    backgroundColor: colors.surface, borderRadius: 8, borderWidth: 1,
    borderColor: colors.border, padding: 20, marginBottom: 12,
  },
  name: { fontSize: 22, fontWeight: "600", color: colors.primary },
  description_small: { fontSize: 14, color: colors.secondaryText, marginTop: 6 },
  link: { fontSize: 18, backgroundColor: colors.primary, color: colors.surface, padding: 12, borderRadius: 10 },
  error: { color: "#B3261E", fontSize: 16 },
});
