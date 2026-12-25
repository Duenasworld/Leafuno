/**
 * Definiert die Navigation der gesamten App und legt die Darstellung der Systemstatusleiste fest.
 */
import { AppDataProvider } from "@/context/AppDataContext";
import { Stack } from "expo-router";
import { StatusBar } from "expo-status-bar";

const RootLayout = () => (
  <AppDataProvider>
    <Stack screenOptions={{ headerShown: false }}>
      <Stack.Screen name="index" />
      <Stack.Screen name="(tabs_plants)" />
      <Stack.Screen name="settings" />
      <Stack.Screen name="plant-details" />
      <Stack.Screen name="species-details" />
    </Stack>
    <StatusBar style="dark" />
  </AppDataProvider>
);
export default RootLayout;
