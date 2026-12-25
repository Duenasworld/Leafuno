/**
 * Stellt eine Art als Katalogeintrag oder ausführliche Detailkarte dar.
 * Die Detailansicht gliedert Pflegeinformationen, Namen, Quellen und Änderungsnachweise in Abschnitte.
 */
import { useState } from "react";
import { Image, Linking, Pressable, StyleSheet, Text, View } from "react-native";
import AuditDetails from "@/components/AuditDetails";
import { useImageCredit } from "@/hooks/useImageCredit";
import ImageAttribution from "@/components/ImageAttribution";
import ImagePreview from "@/components/ImagePreview";
import { speciesImageUrl } from "@/services/speciesImage";
import { API_URL } from "@/services/api";
import { colors, globalStyles } from "@/styles/globalStyle";
import type { PlantSpecies } from "@/types/Species";
import { commonNames } from "@/utils/catalogNames";


const openLink = (url?: string | null) => {
  if (url && (url.startsWith("https://") || url.startsWith("http://"))) void Linking.openURL(url).catch(() => {});
};

const SpeciesImage = ({ speciesId, expanded, name, translations }: {
  speciesId: string;
  expanded: boolean;
  name: string;
  translations: Record<string, string>;
}) => {
  const [failed, setFailed] = useState(false);
  const loadedCredit = useImageCredit(speciesId);
  const verifiedCredit = loadedCredit ?? null;
  const image = <Image source={{ uri: speciesImageUrl(speciesId) }}
    style={styles.image} resizeMode={expanded ? "contain" : "cover"} onError={() => setFailed(true)} />;
  return (
    <View>
      <View style={[styles.imageFrame, expanded ? styles.largeImage : styles.thumbnail]}>
        {API_URL && verifiedCredit && !failed ? expanded ? (
          <ImagePreview uri={speciesImageUrl(speciesId)} name={name} translations={translations} credit={verifiedCredit}>{image}</ImagePreview>
        ) : image : <Text style={styles.placeholder}>🌿</Text>}
      </View>
      {expanded && API_URL && !failed && verifiedCredit && <ImageAttribution credit={verifiedCredit} translations={translations} />}
    </View>
  );
};

const Chapter = ({ title, children }: { title: string; children: React.ReactNode }) => (
  <View style={globalStyles.card}>
    <Text style={globalStyles.sectionHeading}>{title}</Text>
    {children}
  </View>
);

/** Expandable catalogue entry; detailed chapters are rendered only when opened. */
export const CatalogCard = ({ species: s, expanded, onToggle, translations: t }: {
  species: PlantSpecies;
  expanded: boolean;
  onToggle: () => void;
  translations: Record<string, string>;
}) => {
  const localizedNames = commonNames(s, t);
  const hasLocation = s.idealLocationDetail || s.preferredTemperatureRange;
  const hasWatering = s.wateringIntervalPractice || s.wateringCheckAlternative || s.careNote;
  return (
    <View>
      <View style={expanded ? globalStyles.card : styles.listCard}>
      <Pressable accessibilityRole={expanded ? "header" : "button"} disabled={expanded} onPress={onToggle} style={styles.header}>
        {!expanded && <SpeciesImage key={s.speciesId} speciesId={s.speciesId} expanded={false} name={s.name} translations={t} />}
        <View style={styles.titleBlock}>
          <Text style={globalStyles.name}>{s.name}</Text>
          {!!s.botanicalName && <Text style={styles.botanical}>{s.botanicalName}</Text>}
        </View>
        {!expanded && <Text style={styles.toggle}>›</Text>}
      </Pressable>
      {expanded && <SpeciesImage key={s.speciesId} speciesId={s.speciesId} expanded name={s.name} translations={t} />}
      </View>
      {expanded && (
        <>
          {(s.description || s.family) && (
            <Chapter title={t["ui.catalog.info"] ?? "Info"}>
              {!!s.description && <Text style={styles.body}>{s.description}</Text>}
              {!!s.family && <Text style={styles.body}>{t["ui.catalog.family"] ?? "Familie"}: {s.family}</Text>}
            </Chapter>
          )}
          {!!hasLocation && (
            <Chapter title={t["ui.catalog.location"] ?? "Hinweise zur Standortwahl"}>
              {!!s.idealLocationDetail && <Text style={styles.body}>{s.idealLocationDetail}</Text>}
              {!!s.preferredTemperatureRange && <Text style={styles.body}>{t["ui.plant.care.temperature"] ?? "Temperaturbereich"}: {s.preferredTemperatureRange}</Text>}
            </Chapter>
          )}
          {!!hasWatering && (
            <Chapter title={t["ui.catalog.watering"] ?? "Bewässerungsempfehlung"}>
              {!!s.wateringIntervalPractice && <Text style={styles.body}>{s.wateringIntervalPractice}</Text>}
              {!!s.wateringCheckAlternative && <Text style={styles.body}>{s.wateringCheckAlternative}</Text>}
              {!!s.careNote && <Text style={styles.body}>{s.careNote}</Text>}
            </Chapter>
          )}
          {!!localizedNames.length && (
            <Chapter title={t["ui.catalog.commonNames"] ?? "Namen in dieser Sprache"}>
              {localizedNames.map(name => <Text key={name} style={styles.body}>{name}</Text>)}
            </Chapter>
          )}
          {!!s.synonyms?.length && (
            <Chapter title={t["ui.catalog.names"] ?? "Weitere Namen"}>
              {s.synonyms.map((synonym, index) => <Text key={index} style={styles.botanical}>{synonym.name}</Text>)}
            </Chapter>
          )}
          {!!s.sources?.length && (
            <Chapter title={t["ui.catalog.references"] ?? "Referenzen"}>
              {s.sources.map((source, index) => (
                <Pressable key={index} accessibilityRole={source.url ? "link" : undefined}
                  disabled={!source.url} onPress={() => openLink(source.url)}>
                  <Text style={styles.reference}>{source.name}{source.url ? " ↗" : ""}</Text>
                </Pressable>
              ))}
            </Chapter>
          )}
          <View style={globalStyles.card}>
            <AuditDetails record={s} translations={t} />
          </View>
        </>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  listCard: { backgroundColor: colors.surface, borderColor: colors.border, borderWidth: 1, borderRadius: 8, padding: 12, marginBottom: 8 },
  header: { flexDirection: "row", alignItems: "center", gap: 12 },
  titleBlock: { flex: 1, minWidth: 0 },
  botanical: { fontSize: 14, fontStyle: "italic", color: colors.secondaryText, marginTop: 3 },
  toggle: { fontSize: 22, color: colors.primary },
  imageFrame: { overflow: "hidden", borderRadius: 6, backgroundColor: colors.leafTint,
    alignItems: "center", justifyContent: "center" },
  thumbnail: { width: 52, height: 52 },
  largeImage: { height: 200, marginTop: 12 },
  image: { width: "100%", height: "100%" },
  placeholder: { fontSize: 24 },
  body: { fontSize: 14, color: colors.text, marginTop: 5, lineHeight: 20 },
  reference: { fontSize: 14, color: colors.primary, marginTop: 5, textDecorationLine: "underline" },
});

