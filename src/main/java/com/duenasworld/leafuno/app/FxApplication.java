package com.duenasworld.leafuno.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Owns the JavaFX application lifecycle and the embedded Spring application context.
 * It starts Spring before loading the FXML view and closes the context when the window exits.
 */
public class FxApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        springContext = new SpringApplicationBuilder(LeafunoApplication.class).run();
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/plant-view.fxml"));
        loader.setControllerFactory(springContext::getBean);
        Scene scene = new Scene(loader.load(), 640, 400);
        stage.setScene(scene);
        stage.setTitle("Leafuno");
        stage.show();
    }
    @Override
    public void stop() {
        springContext.close();
    }
}
