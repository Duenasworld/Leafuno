/**
 * Displays the photograph's author, source, license and recorded modifications.
 * The same credit is used below large images and in the full-screen preview.
 */
import { Linking, StyleSheet, Text, View } from "react-native";
import type { ImageCredit } from "@/types/ImageCredit";
import { colors } from "@/styles/globalStyle";

const openLink = (url?: string) => {
  if (url && /^https?:\/\//i.test(url)) void Linking.openURL(url).catch(() => {});
};

const ImageAttribution = ({ credit, translations: t, dark = false }: {
  credit: ImageCredit;
  translations: Record<string, string>;
  dark?: boolean;
}) => {
  let changes = credit.changes;
  if (changes === "Resized and converted to WebP") changes = t["ui.image.changes.resized"] ?? changes;
  if (changes === "Resized, brightened and converted to WebP") changes = t["ui.image.changes.brightened"] ?? changes;
  const textStyle = [styles.text, dark && styles.darkText];
  const linkStyle = [styles.link, dark && styles.darkText];
  return (
    <View style={styles.container}>
      <Text style={textStyle}>
        {(t["ui.image.photo"] ?? "Foto") + ": "}
        <Text style={linkStyle} accessibilityRole="link" onPress={() => openLink(credit.source)}>{credit.author}</Text>
        {" · "}
        <Text style={linkStyle} accessibilityRole="link" onPress={() => openLink(credit.licenseUrl)}>{credit.license}</Text>
      </Text>
      <Text style={textStyle}>
        {!!credit.title && credit.title + " · "}
        <Text style={linkStyle} accessibilityRole="link" onPress={() => openLink(credit.source)}>{t["ui.image.source"] ?? "Quelle"}</Text>
      </Text>
      {!!changes && <Text style={textStyle}>{(t["ui.image.changes"] ?? "Bearbeitung") + ": " + changes}</Text>}
    </View>
  );
};

const styles = StyleSheet.create({
  container: { paddingHorizontal: 12, paddingVertical: 6, gap: 2 },
  text: { fontSize: 12, color: colors.secondaryText },
  link: { textDecorationLine: "underline", color: colors.primary },
  darkText: { color: "#FFFFFF" },
});

export default ImageAttribution;
