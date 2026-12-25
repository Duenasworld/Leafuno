/**
 * Zeigt Erstellungs- und Änderungszeitpunkt sowie die zugehörigen Benutzer an.
 * Fehlende Werte werden mit einem Strich dargestellt.
 */
import { Text, View } from "react-native";
import { globalStyles } from "@/styles/globalStyle";
import { formatPlantDate } from "@/utils/wateringPresentation";

interface Props {
  record: {
    creationDateTime?: string | null;
    updateDateTime?: string | null;
    createdBy?: string | null;
    updatedBy?: string | null;
  };
  translations: Record<string, string>;
}

const formatTimestamp = (value?: string | null) => {
  if (!value) return "–";
  const time = /T(\d{2}:\d{2})/.exec(value)?.[1];
  return formatPlantDate(value) + (time ? " " + time : "");
};

/** Creation and most recent update metadata shared by plants and locations. */
const AuditDetails = ({ record, translations: t }: Props) => (
  <View>
    <Text style={globalStyles.sectionHeading}>{t["ui.audit.title"] ?? "Änderungsnachweise"}</Text>
    <Text style={globalStyles.description_small}>{t["ui.audit.created"] ?? "Erstellt"}: {formatTimestamp(record.creationDateTime)} · {record.createdBy || "–"}</Text>
    <Text style={globalStyles.description_small}>{t["ui.audit.updated"] ?? "Zuletzt geändert"}: {formatTimestamp(record.updateDateTime)} · {record.updatedBy || "–"}</Text>
  </View>
);
export default AuditDetails;
