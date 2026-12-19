/**
 * Leitet die Startadresse direkt zur Pflanzenübersicht weiter.
 */
import { Redirect } from "expo-router";

/** Open the plant overview when the app starts at the root URL. */
const Index = () => <Redirect href="/(tabs_plants)/plant" />;

export default Index;