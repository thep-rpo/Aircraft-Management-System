package com.uniwa.aircraftMS.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button; // FOR history button
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class FlightsController {
	
	@FXML
    private Button btnViewMissions;
	 // Add this declaration at the top with your other variables
    @FXML
    private javafx.scene.layout.StackPane mainContainer;
    @FXML
    private void scheduleMission() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/schedule_mission.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Προγραμματισμός Αποστολής");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); 
            stage.setResizable(false);
            stage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Database Error", "Database Connection Lost");
        }
    }

    @FXML
    private void assignAircraft() {
        try {
            // Load the new FXML file we created for Aircraft Assignment
            // NOTE: Make sure this path matches exactly where your FXML file is saved!
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/mission_assignment.fxml"));
            javafx.scene.Parent root = loader.load();

            // Create and show the new window
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Δέσμευση Αεροσκαφών");
            stage.setScene(new javafx.scene.Scene(root));
            
            // Optional: Makes it so the user can't click the main dashboard until they close this window
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL); 
            
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Σφάλμα");
            alert.setHeaderText("Αποτυχία φόρτωσης οθόνης");
            alert.setContentText("Δεν ήταν δυνατή η φόρτωση του mission_assignment.fxml: " + e.getMessage());
            alert.showAndWait();
        }
    }
    
    // --- UPDATED METHOD ---
    @FXML 
    private void modifyMission() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/mission_modify.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Τροποποίηση / Ακύρωση Αποστολής");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); 
            stage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Σφάλμα Φόρτωσης", "Δεν ήταν δυνατή η φόρτωση της οθόνης: " + e.getMessage());
        }
    }

    //@FXML private void recordFlightHours() { showMessage("Καταγραφή Ωρών Πτήσης"); } //deprecated automatic hour insert
    
    


    @FXML 
    private void viewMissions() { 
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/mission_acthist.fxml"));
            Parent historyView = loader.load();
            
            // Look here! No Stage, no Scene, no Root swapping.
            // We just place the new screen over the menu.
            mainContainer.getChildren().add(historyView);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String title) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Commander Module");
        alert.setHeaderText(title);
        alert.setContentText("Η λειτουργία θα υλοποιηθεί στο επόμενο βήμα.");
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}