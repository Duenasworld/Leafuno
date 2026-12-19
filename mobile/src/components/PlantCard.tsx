/**
 * Zeigt Pflanzenname, Art, Standort, Miniaturbild und Giessstatus in einer Karte.
 * Bei fehlendem Bild erscheint ein Platzhalter.
 */
import { useImageCredit } from "@/hooks/useImageCredit";
import { speciesImageUrl } from "@/services/speciesImage";
import { useState } from "react";
import { Image, Pressable, StyleSheet, Text, View } from "react-native";
import { API_URL } from "@/services/api";
import { colors } from "@/styles/globalStyle";
import type { WateringStateReason } from "@/types/WateringStateResult";
import { wateringPresentation } from "@/utils/wateringPresentation";
import WateringStatusIcon from "@/components/WateringStatusIcon";

interface Props {
  name: string;
  species?: string;
  speciesId?: string;
  room: string;
  reason: WateringStateReason;
  translations: Record<string, string>;
  onPress: () => void;
  onQuickWater?: () => void;
}

/** The metadata spans the content area below the title and status. */
const PlantCard = ({ name, species, speciesId, room, reason, translations, onPress, onQuickWater }: Props) => {
  const status = wateringPresentation(reason, translations);
  const metadata = [species, room].filter(Boolean).join("\u00a0· ");
  const statusActions = (
    <>
      <View style={[styles.badge, { backgroundColor: status.background }]}>
        <WateringStatusIcon reason={reason} color={status.color} size={14} />
        <Text style={[styles.status, { color: status.color }]}>{status.label}</Text>
      </View>
      {onQuickWater && (
        <Pressable
          style={styles.waterButton}
          accessibilityRole="button"
          onPress={(event) => { event.stopPropagation(); onQuickWater(); }}
        >
          <Text style={styles.waterText}>{translations["ui.main.button.watered"] ?? "Gegossen"}</Text>
        </Pressable>
      )}
    </>
  );
  return (
    <View style={styles.card}>
      <Pressable style={styles.main} onPress={onPress} accessibilityRole="button">
        <PlantThumbnail key={speciesId ?? "none"} speciesId={speciesId} />
        <View style={styles.content}>
          <Text style={styles.title}>{name}</Text>
          <Text style={styles.meta}>{metadata}</Text>
          <View style={styles.actions}>{statusActions}</View>
        </View>
      </Pressable>
    </View>
  );
};

/** Small species photo with a fallback for missing images. */
const PlantThumbnail = ({ speciesId }: { speciesId?: string }) => {
  const [failed, setFailed] = useState(false);
  const credit = useImageCredit(speciesId);
  return (
    <View style={styles.thumbnail}>
      {speciesId && API_URL && credit && !failed ? (
        <Image
          source={{ uri: speciesImageUrl(speciesId) }}
          style={styles.thumbnailImage}
          resizeMode="cover"
          onError={() => setFailed(true)}
        />
      ) : <Text style={styles.placeholder}>🌿</Text>}
    </View>
  );
};

const styles = StyleSheet.create({
  card: {
    backgroundColor: colors.surface, borderColor: colors.border,
    borderWidth: 1, borderRadius: 8, padding: 12, marginBottom: 8,
  },
  main: { flexDirection: "row", alignItems: "flex-start", gap: 10 },
  thumbnail: {
    width: 44, height: 44, borderRadius: 5, overflow: "hidden",
    backgroundColor: colors.leafTint, alignItems: "center", justifyContent: "center",
  },
  thumbnailImage: { width: "100%", height: "100%" },
  placeholder: { fontSize: 20 },
  content: { flex: 1, minWidth: 0, gap: 4 },
  title: { fontSize: 16, lineHeight: 22, fontWeight: "600", color: colors.text },
  meta: { flexGrow: 1, flexShrink: 1, flexBasis: "auto", fontSize: 13, color: colors.secondaryText },
  actions: { alignSelf: "flex-start", alignItems: "flex-start", gap: 4 },
  badge: { flexDirection: "row", alignItems: "center", gap: 4, maxWidth: "100%", borderRadius: 5, paddingHorizontal: 6, paddingVertical: 3 },
  status: { fontSize: 12, fontWeight: "500", textAlign: "right" },
  waterButton: { borderWidth: 1, borderColor: colors.primary, borderRadius: 4, paddingHorizontal: 8, paddingVertical: 4 },
  waterText: { fontSize: 13, color: colors.primary },
});

export default PlantCard;