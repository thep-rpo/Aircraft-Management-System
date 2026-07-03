package com.uniwa.aircraftMS.utils;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class WindowWrapper {

    private static final String THEME_PATH = "/com/uniwa/aircraftMS/view/military-theme.css";

    public static void changeWindow(Stage currentStage, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(WindowWrapper.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            // --- ΕΦΑΡΜΟΓΗ ΤΟΥ MILITARY THEME ---
            URL cssUrl = WindowWrapper.class.getResource(THEME_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            } else {
                System.out.println("Προειδοποίηση: Δεν βρέθηκε το CSS στο path: " + THEME_PATH);
            }
            // -----------------------------------

            currentStage.setTitle(title);
            currentStage.setScene(scene);
            currentStage.centerOnScreen();
            currentStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            AlertWrapper.showError("UI Error", "Could not load the view: " + fxmlPath);
        }
    }

    public static Stage openModal(String fxmlPath, String title, Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(WindowWrapper.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            // --- ΕΦΑΡΜΟΓΗ ΤΟΥ MILITARY THEME ---
            URL cssUrl = WindowWrapper.class.getResource(THEME_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            // -----------------------------------

            Stage modalStage = new Stage();
            modalStage.setTitle(title);
            modalStage.initModality(Modality.WINDOW_MODAL);
            modalStage.initOwner(owner);
            modalStage.setScene(scene);
            modalStage.centerOnScreen();

            return modalStage;
        } catch (IOException e) {
            AlertWrapper.showError("UI Error", "Could not load the view: " + fxmlPath);
            e.printStackTrace();
            return null;
        }
    }
}