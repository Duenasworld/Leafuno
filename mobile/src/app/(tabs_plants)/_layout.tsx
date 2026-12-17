import { Tabs } from "expo-router";
import { SymbolView } from "expo-symbols";
import { colors } from "../../styles/globalStyle";

const TabsLayout = () => (
  <Tabs screenOptions={{
    headerShown: false,
    tabBarActiveTintColor: colors.primary,
    tabBarInactiveTintColor: colors.secondaryText,
    tabBarStyle: { backgroundColor: colors.surface, borderTopColor: colors.border },
  }}>
    <Tabs.Screen name="plant" options={{
      title: "Pflanzen",
      tabBarIcon: ({ color, size }) => (
        <SymbolView name={{ ios: "leaf.fill", android: "eco", web: "eco" }} tintColor={color} size={size} />
      ),
    }} />
    <Tabs.Screen name="watering" options={{
      title: "Giessplan",
      tabBarIcon: ({ color, size }) => (
        <SymbolView name={{ ios: "drop.fill", android: "water_drop", web: "water_drop" }} tintColor={color} size={size} />
      ),
    }} />
    <Tabs.Screen name="details" options={{ href: null }} />
  </Tabs>
);

export default TabsLayout;
