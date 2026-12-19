/**
 * Öffnet ein Pflanzenbild in einer vergrösserten Ansicht.
 * Falls vorhanden, werden Urheber und Lizenz als Links angezeigt.
 */
import { useState, type ReactNode } from "react";
import { Image, Modal, Pressable, StyleSheet, Text, View } from "react-native";
import ImageAttribution from "@/components/ImageAttribution";
import type { ImageCredit } from "@/types/ImageCredit";
import { SafeAreaView } from "react-native-safe-area-context";

/** Opens the original species image in a full-screen preview. */
const ImagePreview = ({ uri, name, translations, credit, children }: {
  uri: string;
  name: string;
  translations: Record<string, string>;
  credit?: ImageCredit | null;
  children: ReactNode;
}) => {
  const [open, setOpen] = useState(false);
  return (
    <>
      <Pressable accessibilityRole="button"
        accessibilityLabel={(translations["ui.image.enlarge"] ?? "Bild vergrössern") + ": " + name}
        onPress={() => setOpen(true)} style={styles.trigger}>
        {children}
      </Pressable>
      <Modal visible={open} animationType="fade" onRequestClose={() => setOpen(false)}>
        <SafeAreaView style={styles.screen}>
          <View style={styles.header}>
            <Text style={styles.title}>{name}</Text>
            <Pressable accessibilityRole="button" accessibilityLabel={translations["ui.image.close"] ?? "Schliessen"}
              onPress={() => setOpen(false)} style={styles.close}>
              <Text style={styles.closeText}>×</Text>
            </Pressable>
          </View>
          <Image source={{ uri }} style={styles.fullImage} resizeMode="contain" accessibilityLabel={name} />
          {credit && <ImageAttribution credit={credit} translations={translations} dark />}
        </SafeAreaView>
      </Modal>
    </>
  );
};

const styles = StyleSheet.create({
  trigger: { width: "100%", height: "100%" },
  screen: { flex: 1, backgroundColor: "#111714" },
  header: { flexDirection: "row", alignItems: "center", justifyContent: "space-between", paddingHorizontal: 16, paddingVertical: 8 },
  title: { color: "#FFFFFF", fontSize: 18, flex: 1 },
  close: { width: 44, height: 44, alignItems: "center", justifyContent: "center" },
  closeText: { color: "#FFFFFF", fontSize: 32 },
  fullImage: { flex: 1, width: "100%" },
});
export default ImagePreview;
