# Leafuno

Leafuno is a local houseplant application with a JavaFX desktop interface, an embedded Spring Boot API, a basic HTML view and an Expo/React Native client. The clients share the backend inventory and watering calculations.

## Current implementation

- The bundled species catalogue is loaded from `src/main/resources/data/plant-species-seed.json` when the active catalogue is initialized. The active catalogue is stored in `species.json`. Invalid individual entries in the bundled catalogue are reported while valid entries remain available.
- The backend supports creating, updating and deleting species. Species still referenced by plants cannot be deleted. The desktop view can reset the catalogue to the bundled defaults when no plants remain in the inventory.
- Plants and locations can be created, edited and deleted in JavaFX. A plant can be marked as watered. Locations with assigned plants cannot be deleted.
- Light and temperature assessments compare species requirements with location conditions. The watering calculation uses the species base interval and factors from the actual location levels, rounded to whole days. The factors are provisional model values, not verified care data. The calculated date is a reminder to check the substrate.
  - Light: shade 1.2, partial shade 1.0, bright 0.9, direct sun 0.8
  - Temperature: cool 1.15, normal 1.0, warm 0.9
- Plants, locations and the active species catalogue are stored in separate JSON files. Saving verifies a temporary file and a backup before atomically replacing the primary file. The loader can restore a missing primary file from its backup and archive a damaged file under a distinct name.
- Duplicate checks compare names without regard to case and collapse repeated whitespace. Species use the botanical name; plants also use species and location IDs, and locations use the location and optional spot names. UUIDs identify records independently of their names.
- The interface text is available in German, English, French and Italian through resource bundles.

## Web access

The embedded server returns inventory data at `GET /`. Other read endpoints include
`/location`, `/watering-states`, `/plants/{id}/light-assessment`,
`/plants/{id}/temperature-assessment` and `/translations/{language}`. Species images are served under `/species-images/{id}.webp`.
The read-only web view at `/index.html` shows plants due today, all plants grouped by location,
assessments and the species catalogue. It uses plain HTML, CSS and JavaScript modules.

## Mobile and browser client

The Expo client lives in [mobile/](mobile/README.md). It provides plant details,
a watering plan with due and calendar views, locations, a species catalogue and
read-only settings. Start the Java backend first, then follow the
[mobile setup guide](mobile/README.md) for Android or web development.

## Start the application

Use the Maven Wrapper; a separate Maven installation is not required. Java 25 is required.

In IntelliJ, run `Leafuno → Plugins → javafx → javafx:run` from the Maven tool window. Or use a terminal:

```bash
# Windows
.\mvnw.cmd javafx:run

# macOS / Linux
./mvnw javafx:run
```

The desktop window opens and the local web server listens on the configured port (8080 by default):

- On the same computer: <http://localhost:8080/>
- From another device on the same WLAN: use the computer's local IP address and port, for example `http://192.168.1.20:8080/`.

The root URL returns JSON. Open <http://localhost:8080/index.html> for the basic HTML inventory view.

## Data files and configuration

The bundled, read-only starter catalogue is part of the application at `src/main/resources/data/plant-species-seed.json`. User data is stored outside the packaged application. The default folder and archive folder are under the current user's home directory. Machine-specific settings can be supplied in an optional, local `application-user.properties` file using:

- `app.user.name`
- `app.user.data-storage-location`
- `app.user.data-storage-location-archive`

Do not put private user data in `src/main/resources/static`; files there are served by the web server. The optional `application-user.properties` file is not included in the repository. If you create it locally, do not commit personal or sensitive values.

On first start, the app shows a start dialog that asks for a name and a data folder inside the user's home directory. The values are saved in `<user home>/Leafuno/application-user.properties` and override the defaults in `application.properties`. A local developer file `src/main/resources/application-user.properties` is still read first, but the start dialog file takes precedence. Do not commit this local file. To show the start dialog again, delete `<user home>/Leafuno/application-user.properties`.

The active species catalogue, plants and locations use separate JSON files, currently named `species.json`, `plant.json` and `location.json`. Backup and archive files are managed alongside the configured data and archive locations.

## Code layout

```text
src/main/java/com/duenasworld/leafuno/
├── app/                         # JavaFX entry point and Spring lifecycle
├── application/                 # use-case services and repository interfaces
│   └── dto/                     # data exchanged between layers
├── domain/                      # plant/location models, assessment rules, message codes
├── infrastructure/
│   ├── persistence/             # JSON loading, saving, and repository implementations
│   └── web/                     # HTTP controller
└── presentation/fx/             # JavaFX controller

src/main/resources/
├── data/                        # bundled starter catalogue
├── fxml/                        # JavaFX view
└── static/                      # browser HTML, CSS, and JavaScript

src/test/java/                   # tests arranged by production package
src/test/resources/catalog-tests/ # isolated catalogue fixtures
docs/                            # project documents, structure proposal, and diagrams
```

For the responsibilities of the packages and the exact current files, see [the folder structure proposal](docs/folderStructureProposal.md). Project documents and editable diagram sources are listed in [docs/images/README.md](docs/images/README.md).

## Tests

Run the tests with:

```bash
mvnw.cmd test      # Windows
./mvnw test        # macOS / Linux
```

The tests cover JSON loading and storage, catalogue parsing and management, plant and location persistence, duplicate detection, reference protection, startup loading, watering and light/temperature assessments. HTTP controller and exception handling tests are also included. JavaFX interactions still require manual verification.

## Technologies

- Java 25
- Spring Boot 4.1.2
- JavaFX 25.0.5
- Maven Wrapper
- Expo / React Native / TypeScript (see mobile/package.json for versions)
