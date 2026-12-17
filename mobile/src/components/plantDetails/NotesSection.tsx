import { Text, View } from "react-native";
import { colors, globalStyles } from "../../styles/globalStyle";

interface Props {
  notes?: string | null;
  title: string;
}

/** Displays the user's notes for this plant. */
const NotesSection = ({ notes, title }: Props) => (
  <View style={globalStyles.card}>
    <Text style={globalStyles.name}>{title}</Text>
    <Text style={{ color: colors.text, marginTop: 6 }}>{notes || "–"}</Text>
  </View>
);

export default NotesSection;
