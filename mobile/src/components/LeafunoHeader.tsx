import { StyleSheet, Text, View } from "react-native";
import { SymbolView } from "expo-symbols";
import { colors } from "../styles/globalStyle";

/** Compact, shared brand header for the mobile screens. */
const LeafunoHeader = () => (
  <View style={styles.header}>
    <View style={styles.icon}>
      <SymbolView
        name={{ ios: "leaf.fill", android: "eco", web: "eco" }}
        tintColor="#FFFFFF"
        size={24}
      />
    </View>
    <Text style={styles.brand}>Leafuno</Text>
  </View>
);

const styles = StyleSheet.create({
  header: {
    backgroundColor: colors.header, borderRadius: 8, paddingHorizontal: 14,
    paddingVertical: 10, flexDirection: "row", alignItems: "center", gap: 10,
    marginTop: 6,
  },
  icon: {
    backgroundColor: "#41775D", borderRadius: 20, width: 34, height: 34,
    alignItems: "center", justifyContent: "center",
  },
  brand: { color: "#FFFFFF", fontSize: 22, fontWeight: "bold" },
});

export default LeafunoHeader;
