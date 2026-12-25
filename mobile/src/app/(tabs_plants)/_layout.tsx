/**
 * Definiert die unteren Tabs für Pflanzen, Giessplan, Standorte und Wissen.
 * Die Detailansicht bleibt ohne eigenen Tab erreichbar.
 */
import { Tabs } from "expo-router";
import { SymbolView } from "expo-symbols";
import { colors } from "@/styles/globalStyle";
import { useAppData } from "@/context/AppDataContext";

const TabsLayout = () => {
  const { translations: texts } = useAppData();
  const tabs = [
    { name: "plant", key: "plants", label: "Pflanzen", ios: "leaf.fill", icon: "eco" },
    { name: "watering", key: "watering", label: "Giessplan", ios: "drop.fill", icon: "water_drop" },
    { name: "locations", key: "locations", label: "Standorte", ios: "mappin.and.ellipse", icon: "location_on" },
    { name: "knowledge", key: "knowledge", label: "Wissen", ios: "book.fill", icon: "menu_book" },
  ] as const;
  return (
    <Tabs screenOptions={{
      headerShown: false,
      tabBarActiveTintColor: colors.primary,
      tabBarInactiveTintColor: colors.secondaryText,
      tabBarStyle: { backgroundColor: colors.surface, borderTopColor: colors.border },
    }}>
      {tabs.map(tab => (
        <Tabs.Screen key={tab.name} name={tab.name} options={{
          title: texts["ui.mobile.nav." + tab.key] ?? tab.label,
          tabBarIcon: ({ color, size }) => (
            <SymbolView name={{ ios: tab.ios, android: tab.icon, web: tab.icon }} tintColor={color} size={size} />
          ),
        }} />
      ))}
    </Tabs>
  );
};
export default TabsLayout;
