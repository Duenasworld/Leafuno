/**
 * Definiert den Navigationsstapel innerhalb von Wissen.
 * Dadurch lassen sich Katalog, Art und allgemeine Informationen öffnen und wieder verlassen.
 */
import { Stack } from "expo-router";

const SectionLayout = () => (
  <Stack screenOptions={{ headerShown: false, gestureEnabled: true }} />
);
export default SectionLayout;
