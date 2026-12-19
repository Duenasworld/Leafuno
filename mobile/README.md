# Leafuno Mobile

Expo/React Native client for the local Leafuno backend. The same source runs on
Android, iOS and web. The app is currently primarily a read-only view of the
inventory.

## Start locally

1. Start the Java backend from the repository root with `mvnw.cmd javafx:run`
   on Windows (or `./mvnw javafx:run` on macOS/Linux).
2. In `mobile/`, run `npm ci`.
3. For a physical phone, create `mobile/.env.local` with the computer's LAN
   address, for example:

   ```dotenv
   EXPO_PUBLIC_API_URL=http://192.168.178.20:8080
   ```

   The phone must be able to reach the backend on port 8080. The address may
   change with the network. Do not commit `.env.local`.
4. Run `npm start` and choose the desired target. For the browser use
   `npm run web`. Web defaults to `http://localhost:8080` and can be overridden
   with `EXPO_PUBLIC_WEB_API_URL`. Restart Expo after changing environment values.
   The backend must allow the browser origin via `leafuno.web.allowed-origins`.

For an Android emulator, the host is normally reachable at `10.0.2.2`.
Expo Go supports only its bundled native modules; use a development build when
a native dependency requires one.

## Navigation and data

- Plants: filter by watering status and select multiple locations; open a
  plant for details, care guidance and location assessment.
- Watering plan: overdue/today entries and a calendar grouped by date. Calendar
  headings use the most urgent status for that date.
- Locations: search and open location details and assigned plants.
- Knowledge: general information, imprint and the searchable species catalogue.
- Settings: device language, backend connection and the backend's configured
  user and storage location.

The backend owns watering calculations and assessments. The client loads the
inventory from `/` and watering results from `/watering-states`; plant details
also request light and temperature assessments. UI translations come from
`/translations/{language}`, using German as the fallback language. Species
content is supplied by the backend. Image attribution is shown in the image
preview when credit data is available.

## Source layout

```text
src/app/          Expo Router screens and layouts
src/components/   Shared UI and detail sections
src/hooks/        Screen data loading and refresh lifecycle
src/services/     API configuration, inventory, translations and image URLs
src/styles/       Shared colours and styles
src/types/        TypeScript representations of backend responses
src/utils/        Presentation and catalogue-name helpers
```

Keep route files in `src/app` and reusable components outside it. Shared
styling belongs in `globalStyle.ts`; component-specific styles stay with their
component. Changes to species images may require incrementing the image
version in `src/services/speciesImage.ts` to invalidate cached URLs.

## Checks

```bash
npx tsc --noEmit
npm run lint
npm test
```

Run checks from `mobile/`. The repository root README describes backend
configuration, data storage and Java tests.

## Tests

Tests liegen in `__tests__/` ausserhalb der Router-Dateien. Jest mit dem
Expo-Preset führt sie ohne angeschlossenes Gerät aus. `npm test` startet alle
Tests einmal, `npm run test:watch` wiederholt sie bei Änderungen. Die ersten
Tests prüfen die Darstellung von Giessstatus und Datum sowie die Artensuche.

## Gemeinsamer Datenstand und Navigation

Der App-Datenprovider lädt Inventar und Übersetzungen gemeinsam und hält sie
für 30 Sekunden im Speicher. Beim Öffnen einer Ansicht werden ältere Daten
neu geladen. Pull-to-Refresh und die Verbindungsschaltfläche erzwingen einen
neuen Ladeversuch. Die Daten werden beim Beenden der App verworfen.

Pflanzen- und Artendetails liegen im übergeordneten Navigationsstapel. Dadurch
führt Zurück zur zuvor geöffneten Ansicht. Die untere Tableiste ist in diesen
Detailseiten ausgeblendet.

## Netzwerkzugriff

Die lokale API bietet derzeit keine Benutzeranmeldung oder Zugriffskontrolle.
Sie liefert unter anderem den konfigurierten Benutzernamen und Speicherort.
Für einen öffentlichen Betrieb müssen Backend und Clients vor der Freigabe
eine geeignete Authentifizierung, Autorisierung und HTTPS erhalten. CORS allein
autorisiert keine Benutzer.
