# Leafuno

Leafuno is a local desktop application for keeping track of houseplants. The current application combines a JavaFX desktop window with an embedded Spring Boot web server in one Java process. The desktop window currently lists the bundled plant species catalogue. The browser endpoint is still a simple read-only foundation and is not yet a finished plant overview.

## Current implementation

- JavaFX and Spring Boot start and stop together through the JavaFX application lifecycle.
- The bundled species catalogue is read from `src/main/resources/data/plant-species-seed.json`. Invalid catalogue entries are reported as user messages; valid entries can still be loaded.
- The application layer has separate services for catalogue access, plants, locations, startup loading, and light/temperature assessment. Plant and location services support create, update, and delete operations.
- Plant and location repositories hold data in memory and persist changes to JSON files, using a temporary file and backup rotation. In-memory data is changed only after a successful save.
- Duplicate plants are identified by normalized personal name, species ID, and location ID. Duplicate locations are identified by normalized room name and spot name. Updating an entry to a key already used by another entry is rejected.
- A location cannot be deleted while plants refer to it; the service returns the names of the assigned plants in the message context.
- The JavaFX view displays the species catalogue, locations, and plants with light and temperature assessments. It currently supports creating plants and locations; update and delete are not yet available through the GUI.
- `GET /` returns the current initial-data result as JSON. Dedicated read endpoints and the completed browser view are still to be implemented.
- The browser `index.html`, JavaScript, and CSS files are empty placeholders at this stage.
- User-defined species storage is currently a placeholder. Plant and location update/delete flows are also not yet implemented.

The codebase and its identifiers are written in English. The visible application text is currently German. User-facing translations should be kept outside domain logic so additional interface languages can be added later.

## Start the application

Use the Maven Wrapper; a separate Maven installation is not required. Java 25 is required.

In IntelliJ, run `Leafuno → Plugins → javafx → javafx:run` from the Maven tool window. Or use a terminal:

```bash
# Windows
mvnw.cmd javafx:run

# macOS / Linux
./mvnw javafx:run
```

The desktop window opens and the local web server listens on the configured port (8080 by default):

- On the same computer: <http://localhost:8080/>
- From another device on the same WLAN: use the computer's local IP address and port, for example `http://192.168.1.20:8080/`.

The browser endpoint currently returns initial data as JSON. It is not yet the completed read-only HTML plant view.

## Data files and configuration

The bundled, read-only starter catalogue is part of the application at `src/main/resources/data/plant-species-seed.json`. User data is stored outside the packaged application. The default folder and archive folder are under the current user's home directory. Machine-specific settings can be supplied in an optional, local `application-user.properties` file using:

- `app.user.name`
- `app.user.data-storage-location`
- `app.user.data-storage-location-archive`

Do not put private user data in `src/main/resources/static`; files there are served by the web server. The optional `application-user.properties` file is not included in the repository. If you create it locally, do not commit personal or sensitive values.

On first start, the app shows a start dialog that asks for a name and a data folder inside the user's home directory. The values are saved in `<user home>/Leafuno/application-user.properties` and override the defaults in `application.properties`. A local developer file `src/main/resources/application-user.properties` is still read first, but the start dialog file takes precedence. Do not commit this local file. To show the start dialog again, delete `<user home>/Leafuno/application-user.properties`.

Plant and location data use separate JSON files, currently named `plant.json` and `location.json` by their repositories. These names are implementation details and can change with the source code.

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

The tests cover JSON loading and storage, catalogue parsing, plant/location repository persistence, duplicate detection, update and delete persistence, rollback of in-memory state after save failures, the rule that locations with assigned plants cannot be deleted, catalogue/startup services, and light/temperature assessments. JavaFX view interactions and browser endpoints do not yet have dedicated tests.

## Technologies

- Java 25
- Spring Boot 4.1.2
- JavaFX 25.0.5
- Maven Wrapper
