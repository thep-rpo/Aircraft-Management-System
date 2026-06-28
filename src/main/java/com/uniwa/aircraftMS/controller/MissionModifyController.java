package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Mission;
import com.uniwa.aircraftMS.service.MissionService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import javafx.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;

public class MissionModifyController {

    @FXML private ComboBox<Mission> missionComboBox;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> durationSpinner;
    @FXML private Label currentDurationLabel; // NEW: Label to show old duration
    @FXML private Label statusLabel;

    private final MissionService missionService = new MissionService();

    @FXML
    public void initialize() {
        // 1. Setup Mission ComboBox Converter
        missionComboBox.setConverter(new StringConverter<Mission>() {
            @Override
            public String toString(Mission mission) {
                if (mission == null) return null;
                return "ID: " + mission.getId() + " - " + mission.getType() + " (" + mission.getMissionDate() + ")";
            }
            @Override
            public Mission fromString(String string) { return null; }
        });

        // 2. Setup the Type Dropdown
        typeComboBox.getItems().addAll("Patrol", "Intercept", "Training", "Escort");

        // 3. Setup the Duration Spinner (Min: 1, Max: 100, Default: 1)
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1);
        durationSpinner.setValueFactory(valueFactory);

        // 4. NEW: Block past dates on the calendar
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                // If the date is before today, disable it and gray it out
                if (date != null && date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #e0e0e0;"); // Optional gray background for visual cue
                }
            }
        });

        loadScheduledMissions();
    }

    private void loadScheduledMissions() {
        missionComboBox.getItems().clear();
        List<Mission> missions = missionService.getAllScheduledMissions(); 
        missionComboBox.getItems().addAll(missions);
    }

    @FXML
    public void onMissionSelected() {
        Mission selected = missionComboBox.getSelectionModel().getSelectedItem();
        if (selected != null) {
            typeComboBox.setValue(selected.getType());
            datePicker.setValue(selected.getMissionDate());
            
            int currentDuration = selected.getDurationHours() > 0 ? selected.getDurationHours() : 1;
            durationSpinner.getValueFactory().setValue(currentDuration);
            
            // NEW: Update the label to show the previous duration
            currentDurationLabel.setText("(Τρέχουσα: " + currentDuration + " ώρες)");
            
            statusLabel.setText("");
        } else {
            clearFields();
        }
    }

    @FXML
    public void updateMission(ActionEvent event) {
        Mission selected = missionComboBox.getSelectionModel().getSelectedItem();
        
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Mission Selected", "Please select a mission to modify.");
            return;
        }

        if (typeComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Type", "Please select a mission type.");
            return;
        }

        // --- THE FIX: Block saving if the date is in the past ---
        LocalDate newDate = datePicker.getValue();
        if (newDate == null || newDate.isBefore(LocalDate.now())) {
            showAlert(Alert.AlertType.ERROR, "Άκυρη Ημερομηνία", "Δεν μπορείτε να αποθηκεύσετε την αποστολή στο παρελθόν! Παρακαλώ επιλέξτε μια νέα (σημερινή ή μελλοντική) ημερομηνία για να την επαναπρογραμματίσετε.");
            return;
        }
        // --------------------------------------------------------

        try {
            selected.setType(typeComboBox.getValue());
            selected.setMissionDate(newDate); // Use the validated date
            selected.setDurationHours(durationSpinner.getValue());

            missionService.modifyMission(selected);
            statusLabel.setText("Mission modified successfully!");
            statusLabel.setStyle("-fx-text-fill: green;");
            
            showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Η ενημέρωση της αποστολής ολοκληρώθηκε επιτυχώς!");
            
            int selectedIndex = missionComboBox.getSelectionModel().getSelectedIndex();
            loadScheduledMissions();
            missionComboBox.getSelectionModel().select(selectedIndex);

            // Update the label to reflect the newly saved duration
            currentDurationLabel.setText("(Τρέχουσα: " + selected.getDurationHours() + " ώρες)");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Update Error", e.getMessage());
        }
    }

    @FXML
    public void cancelMission(ActionEvent event) {
        Mission selected = missionComboBox.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Mission Selected", "Please select a mission to cancel.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to cancel this mission? Assigned aircraft will be released.", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            try {
                missionService.cancelMission(selected.getId());
                statusLabel.setText("Mission canceled successfully!");
                statusLabel.setStyle("-fx-text-fill: red;");
                clearFields();
                loadScheduledMissions();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Cancellation Error", e.getMessage());
            }
        }
    }

    private void clearFields() {
        typeComboBox.setValue(null);
        datePicker.setValue(null);
        durationSpinner.getValueFactory().setValue(1); 
        currentDurationLabel.setText(""); // NEW: Clear the label
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        // THE FIX: Forces the Alert to open IN FRONT of your main window
        if (missionComboBox != null && missionComboBox.getScene() != null) {
            alert.initOwner(missionComboBox.getScene().getWindow());
        }
        
        alert.showAndWait();
    }
}