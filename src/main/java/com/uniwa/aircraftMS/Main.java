// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/*
Start the application
The class Main extends from class Application 
*/

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
        	// loading file "login.fxml" for the central stage
            Parent root = FXMLLoader.load(getClass().getResource("/com/uniwa/aircraftMS/view/login.fxml"));
            
            primaryStage.setTitle("Σύστημα Διαχείρισης Προμηθειών & Στόλου - Είσοδος");
            primaryStage.setScene(new Scene(root));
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