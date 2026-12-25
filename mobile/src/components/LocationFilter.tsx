/**
 * Ermöglicht die Mehrfachauswahl von Standorten.
 * Änderungen im Dialog werden erst beim Übernehmen auf die Pflanzenliste angewendet.
 */
import { useState } from "react";
import { Modal, Pressable, ScrollView, StyleSheet, Text, TextInput, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";
import { colors } from "@/styles/globalStyle";

interface LocationOption {
  id: string;
  locationName: string;
  spotName: string | null;
  count: number;
}

interface Props {
  locations: LocationOption[];
  selected: string[];
  onChange: (ids: string[]) => void;
  translations: Record<string, string>;
}

/** Searchable multi-select, applied independently of the watering status filter. */
const LocationFilter = ({ locations, selected, onChange, translations: t }: Props) => {
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState<string[]>([]);
  const [query, setQuery] = useState("");
  const label = t["ui.mobile.nav.locations"] ?? "Standorte";
  const matches = locations.filter(location =>
    [location.locationName, location.spotName].filter(Boolean).join(" ").toLocaleLowerCase()
      .includes(query.trim().toLocaleLowerCase()));
  const show = () => { setDraft(selected); setQuery(""); setOpen(true); };
  const toggle = (id: string) => setDraft(previous =>
    previous.includes(id) ? previous.filter(value => value !== id) : [...previous, id]);
  const apply = () => { onChange(draft); setOpen(false); };

  return (
    <>
      <View style={styles.controls}>
        <Pressable accessibilityRole="button" onPress={show} style={[styles.chip, selected.length > 0 && styles.active]}>
          <Text style={[styles.chipText, selected.length > 0 && styles.activeText]}>
            {label}{selected.length > 0 ? " (" + selected.length + ")" : ""} ▾
          </Text>
        </Pressable>
        {selected.length > 0 && (
          <Pressable accessibilityRole="button" onPress={() => onChange([])} style={styles.chip}>
            <Text style={styles.chipText}>{t["ui.mobile.filter.clear"] ?? "Zurücksetzen"} ×</Text>
          </Pressable>
        )}
      </View>
      <Modal visible={open} animationType="slide" onRequestClose={() => setOpen(false)}>
        <SafeAreaView style={styles.screen}>
          <Text style={styles.title}>{label}</Text>
          <TextInput value={query} onChangeText={setQuery} style={styles.search}
            placeholder={t["ui.mobile.filter.locationSearch"] ?? "Standort suchen …"}
            accessibilityLabel={t["ui.mobile.filter.locationSearch"] ?? "Standort suchen …"} />
          <ScrollView keyboardShouldPersistTaps="handled" style={styles.list}>
            <Pressable accessibilityRole="checkbox" accessibilityState={{ checked: draft.length === 0 }}
              onPress={() => setDraft([])} style={styles.row}>
              <Text style={styles.text}>{draft.length === 0 ? "☑" : "☐"}  {t["ui.mobile.filter.allLocations"] ?? "Alle Standorte"}</Text>
            </Pressable>
            {matches.map(location => {
              const checked = draft.includes(location.id);
              return (
                <Pressable key={location.id} accessibilityRole="checkbox" accessibilityState={{ checked }}
                  onPress={() => toggle(location.id)} style={styles.row}>
                  <Text style={styles.text}>{checked ? "☑" : "☐"}  {location.locationName}
                    {location.spotName ? " · " + location.spotName : ""} ({location.count})</Text>
                </Pressable>
              );
            })}
            {matches.length === 0 && <Text style={styles.text}>{t["ui.mobile.filter.noLocations"] ?? "Keine Standorte gefunden."}</Text>}
          </ScrollView>
          <View style={styles.footer}>
            <Pressable accessibilityRole="button" onPress={() => setOpen(false)} style={styles.chip}>
              <Text style={styles.chipText}>{t["ui.mobile.filter.cancel"] ?? "Abbrechen"}</Text>
            </Pressable>
            <Pressable accessibilityRole="button" onPress={apply} style={[styles.chip, styles.active]}>
              <Text style={[styles.chipText, styles.activeText]}>{t["ui.mobile.filter.apply"] ?? "Übernehmen"}</Text>
            </Pressable>
          </View>
        </SafeAreaView>
      </Modal>
    </>
  );
};
const styles = StyleSheet.create({
  controls: { flexDirection: "row", flexWrap: "wrap", gap: 6, marginBottom: 12 },
  chip: { backgroundColor: colors.surface, borderWidth: 1, borderColor: colors.border, borderRadius: 16, paddingHorizontal: 12, paddingVertical: 7 },
  chipText: { fontSize: 13, fontWeight: "500", color: colors.text },
  active: { backgroundColor: colors.primary, borderColor: colors.primary },
  activeText: { color: colors.surface },
  screen: { flex: 1, backgroundColor: colors.background, padding: 16 },
  title: { fontSize: 24, fontWeight: "600", color: colors.text, marginBottom: 12 },
  search: { backgroundColor: colors.surface, borderColor: colors.border, borderWidth: 1, borderRadius: 8, padding: 12, color: colors.text, marginBottom: 12 },
  list: { flex: 1 },
  row: { paddingVertical: 14, borderBottomWidth: 1, borderBottomColor: colors.border },
  text: { fontSize: 16, color: colors.text },
  footer: { flexDirection: "row", justifyContent: "flex-end", gap: 8, paddingTop: 12 },
});
export default LocationFilter;
