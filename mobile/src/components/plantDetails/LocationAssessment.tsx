/**
 * Zeigt die vom Backend berechnete Passung von Licht und Temperatur.
 * Standortnotizen erscheinen ergänzend, wenn sie vorhanden sind.
 */
import { StyleSheet, Text, View } from "react-native";
import { colors } from "../../styles/globalStyle";
import type { AssessmentResult } from "../../types/PlantDetails";

const badges: Record<string, { color: string; background: string }> = {
  SUITABLE: { color: "#21643D", background: "#DDEDE3" },
  PARTIALLY_SUITABLE: { color: "#895600", background: "#FAEBCD" },
  NOT_SUITABLE: { color: "#B3261E", background: "#F8DEDC" },
  NOT_ASSESSED: { color: "#58675F", background: "#ECEEEB" },
};

interface RowProps {
  label: string;
  assessment: AssessmentResult | null;
  translations: Record<string, string>;
}

/** Renders one suitability badge. */
const AssessmentRow = ({ label, assessment, translations }: RowProps) => {
  const suitability = assessment?.suitability ?? "NOT_ASSESSED";
  const badge = badges[suitability] ?? badges.NOT_ASSESSED;
  return (
    <View style={styles.row}>
      <Text style={styles.label}>{label}</Text>
      <View style={[styles.badge, { backgroundColor: badge.background }]}>
        <Text style={{ color: badge.color, fontWeight: "600" }}>
          {translations["suitability." + suitability] ?? suitability}
        </Text>
      </View>
    </View>
  );
};

interface Props {
  light: AssessmentResult | null;
  temperature: AssessmentResult | null;
  notes?: string | null;
  error: boolean;
  translations: Record<string, string>;
}

/** Compares the location conditions with the species requirements. */
const LocationAssessment = ({ light, temperature, notes, error, translations }: Props) => (
  <View style={styles.section}>
    <Text style={styles.title}>{translations["ui.location.title.assessment"] ?? "Standortbewertung"}</Text>
    {error ? (
      <Text style={styles.error}>{translations["ui.mobile.assessmentError"] ?? "Standortbewertung konnte nicht geladen werden."}</Text>
    ) : (
      <>
        <AssessmentRow label={translations["ui.location.label.light"] ?? "Licht"} assessment={light} translations={translations} />
        <AssessmentRow label={translations["ui.location.label.temperature"] ?? "Temperatur"} assessment={temperature} translations={translations} />
      </>
    )}
    {!!notes && (
      <View style={styles.notes}>
        <Text style={styles.title}>{translations["ui.location.label.notes"] ?? "Standortnotizen"}</Text>
        <Text style={styles.label}>{notes}</Text>
      </View>
    )}
  </View>
);

const styles = StyleSheet.create({
  section: {
    marginHorizontal: 20,
    marginTop: 16,
    marginBottom: 20,
    paddingTop: 12,
    borderTopWidth: 1,
    borderTopColor: colors.border,
  },
  notes: { marginTop: 12, gap: 4 },
  title: { fontSize: 15, fontWeight: "600", color: colors.text },
  row: {
    flexDirection: "row",
    alignItems: "center",
    justifyContent: "space-between",
    gap: 8,
    marginTop: 8,
  },
  label: { fontSize: 15, color: colors.text, flexShrink: 1 },
  badge: { paddingHorizontal: 12, paddingVertical: 6, borderRadius: 6, flexShrink: 1 },
  error: { color: "#B3261E", marginTop: 6 },
});

export default LocationAssessment;
