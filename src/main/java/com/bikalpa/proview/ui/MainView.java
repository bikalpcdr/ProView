package com.bikalpa.proview.ui;

import com.bikalpa.proview.controller.MainController;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.net.URL;

/**
 * @author bikalpa.chaudharii
 * @project ProView
 * @created 26/5/20
 */
public class MainView {
    private final MainController controller;
    private BorderPane root;
    private Scene scene;

    public MainView() {
        this.controller = new MainController();
    }

    public Scene createScene() {
        root = new BorderPane();
        root.getStyleClass().add("root");

        // Create UI components
        controller.createUI(root);

        scene = new Scene(root);
        URL url = getClass().getResource("/styles/dark-theme.css");

        if (url == null) {
            throw new RuntimeException("CSS not found in classpath");
        }

        scene.getStylesheets().add(url.toExternalForm());

        // Keyboard shortcuts
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT -> controller.previousImage();
                case RIGHT -> controller.nextImage();
                case F11 -> controller.toggleFullscreen((Stage) scene.getWindow());
                case ESCAPE -> {
                    if (controller.isFullscreen()) controller.toggleFullscreen((Stage) scene.getWindow());
                }
            }
        });

        return scene;
    }
}
