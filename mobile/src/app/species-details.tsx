/**
 * Zeigt die Details einer Pflanzenart anhand ihrer ID und lädt bei Bedarf Bildnachweise.
 * Der Rückweg führt zur zuvor geöffneten Ansicht.
 */
import { router, useLocalSearchParams } from "expo-router";
import { Text } from "react-native";
import AreaScreen from "@/components/AreaScreen";
import { CatalogCard } from "@/components/CatalogCard";
import { usePlantOverview } from "@/hooks/usePlantOverview";
import { globalStyles } from "@/styles/globalStyle";

const SpeciesDetail = () => {
  const { id } = useLocalSearchParams<{ id?: string }>();
  const { data, translations: t, loading, error, refresh } = usePlantOverview();
  const species = data?.species.find(entry => entry.speciesId === id);
  const back = () => router.canGoBack() ? router.back() : router.replace("/(tabs_plants)/knowledge/catalog");
  return (
    <AreaScreen title={species?.name ?? t["ui.mobile.nav.catalog"] ?? "Artenkatalog"} loading={loading} error={error} refresh={refresh} back={back}>
      {species ? (
        <CatalogCard species={species} expanded onToggle={() => {}} translations={t} />
      ) : <Text style={globalStyles.description_small}>{t["ui.catalog.empty"] ?? "Keine passende Art."}</Text>}
    </AreaScreen>
  );
};
export default SpeciesDetail;
