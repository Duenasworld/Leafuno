/**
 * Displays non-fatal warnings reported by the backend while keeping the loaded
 * inventory available. Details can be expanded to show the affected file.
 */
import { useState } from "react";
import { Pressable, StyleSheet, Text, View } from "react-native";
import { useAppData } from "@/context/AppDataContext";
import { colors } from "@/styles/globalStyle";

const DataWarnings = () => {
  const { warnings, translations: t } = useAppData();
  const [expanded, setExpanded] = useState(false);
  if (!warnings.length) return null;
  return (
    <View style={styles.box}>
      <Pressable accessibilityRole="button" accessibilityState={{ expanded }}
        onPress={() => setExpanded(value => !value)}>
        <Text style={styles.heading}>
          {t["ui.mobile.warning.title"] ?? "Datenwarnungen"} ({warnings.length}) {expanded ? "−" : "+"}
        </Text>
      </Pressable>
      {expanded && warnings.map((warning, index) => (
        <Text key={warning.code + ":" + index} style={styles.text}>
          {t["userCode." + warning.code] ?? warning.code}{warning.context ? " · " + warning.context : ""}
        </Text>
      ))}
    </View>
  );
};
const styles = StyleSheet.create({
  box: { backgroundColor: "#FFF1BD", borderRadius: 6, padding: 10, marginVertical: 8, gap: 6 },
  heading: { color: "#795600", fontWeight: "600" },
  text: { color: colors.text, fontSize: 13 },
});
export default DataWarnings;
