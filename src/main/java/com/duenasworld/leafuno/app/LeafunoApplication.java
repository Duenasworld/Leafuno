package com.duenasworld.leafuno.app;

import com.duenasworld.leafuno.application.InventoryService;
import com.duenasworld.leafuno.application.dto.LoadAllDataResult;
import javafx.application.Application;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * LeafunoApplication – der Türsteher Sie enthält nur die main-Methode, also den allerersten Punkt,
 * wenn du javafx:run startest. Ihre einzige Aufgabe: JavaFX sagen „starte das Fenster"
 * (Application.launch(FxApplication.class, ...)). Sie ist außerdem mit @SpringBootApplication(scanBasePackages = "com.duenasworld.leafuno")
 * markiert – das ist die „Konfigurationsadresse", von der aus Spring weiß, welche Beans es gibt
 */
@SpringBootApplication(scanBasePackages = "com.duenasworld.leafuno")
public class LeafunoApplication {

	static void main(String[] args) {
		Application.launch(FxApplication.class, args);
	}

	@Bean
    CommandLineRunner printAllData(InventoryService inventoryService) {
		return args -> {
			LoadAllDataResult result = inventoryService.getAllDataAtStart();

			result.species().forEach(s ->
					System.out.println(s.getName() + " (" + s.getBotanicalName() + ")"));

			result.locations().forEach(l ->
					System.out.println(l.getRoomName() + " / " + l.getSpotName()));

			result.plants().forEach(p ->
					System.out.println(p.getPersonalName()));

			result.userMessages().forEach(m ->
					System.out.println("Message: " + m));
		};
	}
}
