package app;

import controller.MatchController;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public final class JackarooApp extends Application {
    public static final String TITLE = "Jackaroo Rally";
    private MatchController controller;

    @Override
    public void start(Stage stage) {
        controller = new MatchController(stage);
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1280, area.getWidth() - 40);
        double height = Math.min(800, area.getHeight() - 60);
        Scene scene = new Scene(controller.root(), width, height);
        scene.getStylesheets().add(getClass().getResource("/rally.css").toExternalForm());
        controller.bindKeys(scene);
        stage.setTitle(TITLE);
        stage.setMinWidth(Math.min(820, width));
        stage.setMinHeight(Math.min(540, height));
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
