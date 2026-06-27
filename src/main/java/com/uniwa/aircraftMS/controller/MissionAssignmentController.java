package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.model.Mission;
import com.uniwa.aircraftMS.service.MissionService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

public class MissionAssignmentController {

    // --- FXML UI Elements ---
    @FXML private ComboBox<Mission> missionComboBox; 
    @FXML private ListView<Aircraft> aircraftListView;
    @FXML private Label requirementLabel;
    
    // --- Services & DAOs ---
    private final MissionService missionService = new MissionService();
    private final AircraftDAO aircraftDAO = new AircraftDAO();
    
    @FXML
    public void initialize() {
        // 1. Φόρτωση ΜΟΝΟ των αποστολών που χρειάζονται ακόμα αεροσκάφη
        List<Mission> availableMissions = missionService.getMissionsRequiringAircraft();
        if (availableMissions != null) {
            missionComboBox.setItems(FXCollections.observableArrayList(availableMissions));
        }

        // --- ΜΟΡΦΟΠΟΙΗΣΗ COMBOBOX ---
        missionComboBox.setConverter(new StringConverter<Mission>() {
            @Override
            public String toString(Mission mission) {
                if (mission == null) return "";
                return "ID: " + mission.getId() + " - " + mission.getType() + " (" + mission.getMissionDate() + ")";
            }
            @Override
            public Mission fromString(String string) { 
                return null; 
            } 
        });

        // 2. Επιτρέπουμε πολλαπλή επιλογή Αεροσκαφών (CTRL+Click)
        aircraftListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // 3. Listener για το ComboBox (Φιλτράρισμα & Υπολογισμός Υπολοίπου)
        missionComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                // --- ΑΛΛΑΓΗ ΕΔΩ: Υπολογισμός Εναπομεινάντων Αεροσκαφών ---
                int totalRequired = newVal.getQuantity();
                int alreadyAssigned = missionService.getAssignedAircraftCount(newVal.getId());
                int remainingNeeded = totalRequired - alreadyAssigned;

                // 1. Update the UI Label
                requirementLabel.setText("Απαιτούμενα Αεροσκάφη (Υπόλοιπο): " + remainingNeeded);

                // 2. Fetch the aircraft list
                List<Aircraft> filteredAircrafts = aircraftDAO.getAvailableAircraftByModel(newVal.getModelId());

                // 3. Update ListView safely
                if (filteredAircrafts != null && !filteredAircrafts.isEmpty()) {
                    aircraftListView.setItems(FXCollections.observableArrayList(filteredAircrafts));
                } else {
                    aircraftListView.getItems().clear();
                }
            } else {
                // Reset state if no mission is selected
                requirementLabel.setText("Απαιτούμενα Αεροσκάφη: -");
                aircraftListView.getItems().clear();
            }
        });
        
        // --- CELLFACTORY ---
        aircraftListView.setCellFactory(param -> new ListCell<Aircraft>() {
            @Override
            protected void updateItem(Aircraft item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getSerialNumber() == null) {
                    setText(null);
                } else {
                    setText("S/N: " + item.getSerialNumber() + " | Model ID: " + item.getModelId());
                }
            }
        });
    }

    @FXML
    private void handleAssignAircraft() {
        try {
            // 1. Check if mission is selected
            Mission selectedMission = missionComboBox.getValue();
            if (selectedMission == null) {
                showAlert(Alert.AlertType.WARNING, "Προσοχή", "Παρακαλώ επιλέξτε μια αποστολή.");
                return;
            }

            // 2. Get Selected Aircraft
            ObservableList<Aircraft> selectedAircrafts = aircraftListView.getSelectionModel().getSelectedItems();
            int selectedCount = selectedAircrafts.size();
            
            // --- ΑΛΛΑΓΗ ΕΔΩ: Υπολογισμός δυναμικού Validation ---
            int totalRequired = selectedMission.getQuantity();
            int alreadyAssigned = missionService.getAssignedAircraftCount(selectedMission.getId());
            int maxAllowed = totalRequired - alreadyAssigned;

            // 3. Validation: Check for None (At least one)
            if (selectedCount == 0) {
                showAlert(Alert.AlertType.WARNING, "Προσοχή", "Παρακαλώ επιλέξτε τουλάχιστον ένα αεροσκάφος.");
                return;
            }

            // 4. Validation: Check for More than remaining required
            if (selectedCount > maxAllowed) {
                showAlert(Alert.AlertType.ERROR, "Σφάλμα Πλήθους", 
                    "Η αποστολή χρειάζεται ακόμα " + maxAllowed + " αεροσκάφη. Επιλέξατε " + selectedCount + ".");
                return;
            }

            // 5. Prepare serial numbers
            List<String> serialNumbers = new ArrayList<>();
            for (Aircraft a : selectedAircrafts) {
                serialNumbers.add(a.getSerialNumber());
            }

            // 6. Call Service
            missionService.reserveAircraftForMission(selectedMission.getId(), serialNumbers);

            showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Τα αεροσκάφη δεσμεύτηκαν επιτυχώς.");

            // 7. Close window
            Stage stage = (Stage) missionComboBox.getScene().getWindow();
            stage.close();

        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Σφάλμα", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Σφάλμα", "Database Connection Lost: " + e.getMessage());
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