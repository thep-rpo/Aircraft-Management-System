package com.uniwa.aircraftMS;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

	@Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/uniwa/aircraftMS/view/login.fxml"));
            
            Scene scene = new Scene(root);
            
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            
            primaryStage.setTitle("Σύστημα Διαχείρισης Πτήσεων & Στόλου");
            
            primaryStage.setScene(scene);
            
            primaryStage.setResizable(true);   
            primaryStage.setMinWidth(600.0);
            primaryStage.setMinHeight(400.0);
            
            primaryStage.initStyle(StageStyle.TRANSPARENT);
            
            primaryStage.centerOnScreen();
            primaryStage.show();
            
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}