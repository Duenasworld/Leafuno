/**
 * Durchsucht den Artenkatalog nach Namen und Synonymen und öffnet die Detailseite einer Art.
 */
import { useState } from "react";
import { StyleSheet, Text, TextInput } from "react-native";
import { router } from "expo-router";
import AreaScreen from "@/components/AreaScreen";
import { CatalogCard } from "@/components/CatalogCard";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { colors, globalStyles } from "@/styles/globalStyle";
import { matchesCatalogSearch } from "@/utils/catalogNames";

const CatalogScreen = () => {
  const { data, translations: t, loading, error, refresh } = usePlantOverview();
  const [query, setQuery] = useState("");
  const species = (data?.species ?? []).filter(s => matchesCatalogSearch(s, t, query))
    .sort((a, b) => a.name.localeCompare(b.name));
  return (
    <AreaScreen title={t["ui.mobile.nav.catalog"] ?? "Artenkatalog"} loading={loading} error={error}
      refresh={refresh} back={() => router.back()}>
      <TextInput style={styles.search} value={query} onChangeText={setQuery}
        placeholder={t["ui.catalog.search"] ?? "Arten oder Namen suchen"} autoCorrect={false} />
      {species.length === 0 && <Text style={globalStyles.description_small}>{t["ui.catalog.empty"] ?? "Keine passenden Arten."}</Text>}
      {species.map(s => (
        <CatalogCard key={s.speciesId} species={s} expanded={false} translations={t}
          onToggle={() => router.push({ pathname: "/species-details", params: { id: s.speciesId } })} />
      ))}
    </AreaScreen>
  );
};
const styles = StyleSheet.create({
  search: { backgroundColor: colors.surface, borderWidth: 1, borderColor: colors.border, borderRadius: 8, padding: 12, marginBottom: 12, color: colors.text },
});
export default CatalogScreen;
