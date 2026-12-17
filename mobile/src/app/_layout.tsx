import { Stack } from "expo-router";
import { StatusBar } from 'expo-status-bar';

const RootLayout = () => {
    return (
        <>
        <Stack>
            <Stack.Screen name="index" options={{ headerShown: false }}></Stack.Screen>
            <Stack.Screen name="(tabs_plants)" options={{ headerShown: false }}></Stack.Screen>
        </Stack>
        <StatusBar style="dark" />
        </>
    );
};

export default RootLayout;
