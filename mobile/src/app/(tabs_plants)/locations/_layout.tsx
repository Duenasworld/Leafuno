/**
 * Definiert den Navigationsstapel für die Standortliste und die einzelnen Standortdetails.
 */
import { Stack } from "expo-router";

const SectionLayout = () => (
  <Stack screenOptions={{ headerShown: false, gestureEnabled: true }} />
);
export default SectionLayout;
