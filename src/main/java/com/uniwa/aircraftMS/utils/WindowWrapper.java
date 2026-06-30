package com.uniwa.aircraftMS.utils;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.net.URL;

public class WindowWrapper {

    public static void changeWindow(Stage currentStage, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(WindowWrapper.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            // --- ΕΦΑΡΜΟΓΗ ΤΟΥ MILITARY THEME ---
            URL cssUrl = WindowWrapper.class.getResource("/com/uniwa/aircraftMS/view/military-theme.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            // -----------------------------------

            UiUtils.enableCtrlBackspace(scene);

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
            URL cssUrl = WindowWrapper.class.getResource("/military-theme.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            // -----------------------------------

            UiUtils.enableCtrlBackspace(scene);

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