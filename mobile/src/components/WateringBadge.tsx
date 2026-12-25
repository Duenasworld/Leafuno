/**
 * Zeigt den Giessstatus als farbige Kennzeichnung mit Symbol und übersetztem Text.
 */
import { StyleSheet, Text, View } from "react-native";
import type { WateringStateReason } from "@/types/WateringStateResult";
import { wateringPresentation } from "@/utils/wateringPresentation";
import WateringStatusIcon from "@/components/WateringStatusIcon";

interface Props {
  reason: WateringStateReason;
  translations: Record<string, string>;
}

const WateringBadge = ({ reason, translations }: Props) => {
  const status = wateringPresentation(reason, translations);
  return (
    <View style={[styles.badge, { backgroundColor: status.background }]}>
      <WateringStatusIcon reason={reason} color={status.color} />
      <Text style={[styles.text, { color: status.color }]}>{status.label}</Text>
    </View>
  );
};

const styles = StyleSheet.create({
  badge: { flexDirection: "row", alignItems: "center", gap: 4, alignSelf: "flex-start", borderRadius: 6, paddingHorizontal: 12, paddingVertical: 6 },
  text: { fontSize: 14, fontWeight: "600" },
});

export default WateringBadge;
