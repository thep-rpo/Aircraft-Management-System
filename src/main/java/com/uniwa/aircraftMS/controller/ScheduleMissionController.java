package com.uniwa.aircraftMS.controller;

// --- Proper Imports to prevent compilation errors ---
import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.dao.AircraftModelDAO;
import com.uniwa.aircraftMS.model.AircraftModel;
import com.uniwa.aircraftMS.service.MissionService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

public class ScheduleMissionController {

    // --- FXML UI Elements ---
    @FXML private ComboBox<String> typeComboBox;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> durationSpinner;
    @FXML private ComboBox<AircraftModel> modelComboBox;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private Label availabilityLabel;

    // --- Services & DAOs ---
    private final MissionService missionService = new MissionService();
    private final AircraftDAO aircraftDAO = new AircraftDAO();

    @FXML
    public void initialize() {
        // 1. Initialize Spinners (Default values)
        durationSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 48, 2));
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        
        // 2. Mission Types
        typeComboBox.getItems().addAll("Patrol", "Intercept", "Training", "Escort");

        // 3. Disable Past Dates in DatePicker
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });

        // 4. Load Aircraft Models from Database
        AircraftModelDAO modelDAO = new AircraftModelDAO(); 
        List<AircraftModel> models = modelDAO.findAll();
        if (models != null) {
            modelComboBox.getItems().addAll(models);
        }

        // 5. Tell ComboBox how to display the AircraftModel objects (show the Name)
        modelComboBox.setConverter(new StringConverter<AircraftModel>() {
            @Override
            public String toString(AircraftModel model) {
                return (model != null) ? model.getName() : "";
            }
            @Override
            public AircraftModel fromString(String string) {
                return null; // Not needed for a non-editable dropdown
            }
        });

     // 6. Live Availability Checker (Listener)
        modelComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                // Ask the database how many are ready for this specific model
                int availableCount = aircraftDAO.getAvailableCountByModel(newValue.getModelId());
                
                // Update the text label on the screen so the user still has the information
                availabilityLabel.setText("Available (Flight Ready): " + availableCount);
                
                // --- MODIFIED: Always allow setting a quantity (e.g., 1 to 100), even if availableCount is 0 ---
                quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
                quantitySpinner.setDisable(false);
                
            } else {
                availabilityLabel.setText("Available: Select a model first");
            }
        });
    }

    @FXML
    private void handleSubmit() {
        try {
            // Gather inputs from the form
            String type = typeComboBox.getValue();
            LocalDate date = datePicker.getValue();
            Integer duration = durationSpinner.getValue();
            AircraftModel selectedModel = modelComboBox.getValue();
            Integer quantity = quantitySpinner.getValue();

            // Extract the Model ID safely
            Integer modelId = (selectedModel != null) ? selectedModel.getModelId() : null;

            // Trigger the service logic (validates and saves to DB)
            missionService.scheduleMission(type, date, duration, modelId, quantity);

            // Show success alert
            showAlert(Alert.AlertType.INFORMATION, "Success", "Mission Scheduled");
            
            // Close the window
            Stage stage = (Stage) typeComboBox.getScene().getWindow();
            stage.close();

        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Invalid Data Format");
        } catch (IllegalStateException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Insufficient Aircraft Available");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}