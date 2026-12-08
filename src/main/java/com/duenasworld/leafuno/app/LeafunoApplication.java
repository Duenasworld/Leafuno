package com.duenasworld.leafuno.app;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Configures Spring component scanning and delegates the application entry point to JavaFX.
 * The JavaFX application then creates the Spring context so the desktop UI and embedded web
 * server run in the same process.
 */
@SpringBootApplication(scanBasePackages = "com.duenasworld.leafuno")
public class LeafunoApplication {

	static void main(String[] args) {
		Application.launch(FxApplication.class, args);
	}
}
