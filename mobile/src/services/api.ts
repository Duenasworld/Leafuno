/**
 * Bestimmt die Backend-Adresse für Browser und Mobilgeräte anhand der Expo-Umgebungsvariablen.
 * Im Browser gilt ohne Überschreibung localhost:8080.
 */
import { Platform } from "react-native";

/** The browser runs on the computer; the phone reaches the backend over LAN. */
export const API_URL = Platform.OS === "web"
  ? process.env.EXPO_PUBLIC_WEB_API_URL ?? "http://localhost:8080"
  : process.env.EXPO_PUBLIC_API_URL;