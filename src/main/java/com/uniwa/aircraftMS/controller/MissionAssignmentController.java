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
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

public class MissionAssignmentController {

    // --- FXML UI Elements ---
    @FXML private ToggleButton modeToggleButton;
    @FXML private Label titleLabel;
    @FXML private Label listLabel;
    @FXML private Button actionButton;
    @FXML private ComboBox<Mission> missionComboBox; 
    @FXML private ListView<Aircraft> aircraftListView;
    @FXML private Label requirementLabel;
    
    // --- State Flag ---
    private boolean isDisengageMode = false;
    
    // --- Services & DAOs ---
    private final MissionService missionService = new MissionService();
    private final AircraftDAO aircraftDAO = new AircraftDAO();
    
    @FXML
    public void initialize() {
        // 1. Φόρτωση Αποστολών με βάση το τρέχον mode (Default = Δέσμευση)
        loadMissions();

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

        // 3. Listener για το ComboBox (Διαχείριση Δέσμευσης / Αποδέσμευσης)
        missionComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int totalRequired = newVal.getQuantity();
                int alreadyAssigned = missionService.getAssignedAircraftCount(newVal.getId());

                if (isDisengageMode) {
                    // --- ΑΠΟΔΕΣΜΕΥΣΗ MODE ---
                    requirementLabel.setText("Δεσμευμένα Αεροσκάφη: " + alreadyAssigned + " / " + totalRequired);
                    
                    // Fetch serials and wrap them in Aircraft objects for the ListView
                    List<String> assignedSerials = missionService.getAssignedAircraftForMission(newVal.getId());
                    List<Aircraft> assignedAircrafts = new ArrayList<>();
                    for (String serial : assignedSerials) {
                        Aircraft a = new Aircraft();
                        a.setSerialNumber(serial);
                        a.setModelId(newVal.getModelId());
                        assignedAircrafts.add(a);
                    }
                    aircraftListView.setItems(FXCollections.observableArrayList(assignedAircrafts));

                } else {
                    // --- ΔΕΣΜΕΥΣΗ MODE ---
                    int remainingNeeded = totalRequired - alreadyAssigned;
                    requirementLabel.setText("Απαιτούμενα Αεροσκάφη (Υπόλοιπο): " + remainingNeeded);

                    List<Aircraft> filteredAircrafts = aircraftDAO.getAvailableAircraftByModel(newVal.getModelId());
                    if (filteredAircrafts != null && !filteredAircrafts.isEmpty()) {
                        aircraftListView.setItems(FXCollections.observableArrayList(filteredAircrafts));
                    } else {
                        aircraftListView.getItems().clear();
                    }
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
    public void handleModeToggle() {
        isDisengageMode = modeToggleButton.isSelected();

        if (isDisengageMode) {
            // Setup Disengagement UI
            modeToggleButton.setText("Επιστροφή σε Δέσμευση");
            titleLabel.setText("Αποδέσμευση Αεροσκαφών (Ακύρωση)");
            listLabel.setText("Ήδη Δεσμευμένα Αεροσκάφη:");
            actionButton.setText("Αποδέσμευση (Remove)");
            actionButton.setStyle("-fx-background-color: #D70000; -fx-text-fill: white;"); // Red
        } else {
            // Setup Assignment UI
            modeToggleButton.setText("Αλλαγή σε Αποδέσμευση");
            titleLabel.setText("Δέσμευση Αεροσκαφών για Αποστολή");
            listLabel.setText("Διαθέσιμα Αεροσκάφη (Flight Ready):");
            actionButton.setText("Δέσμευση (Save)");
            actionButton.setStyle("-fx-background-color: #0078D7; -fx-text-fill: white;"); // Blue
        }

        loadMissions();
        aircraftListView.getItems().clear();
        requirementLabel.setText("Απαιτούμενα Αεροσκάφη: -");
    }

    private void loadMissions() {
        List<Mission> missions;
        if (isDisengageMode) {
            missions = missionService.getMissionsForDisengagement();
        } else {
            missions = missionService.getMissionsRequiringAircraft();
        }
        
        if (missions != null) {
            missionComboBox.setItems(FXCollections.observableArrayList(missions));
        } else {
            missionComboBox.getItems().clear();
        }
    }

    @FXML
    private void handleAction() {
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

            // 3. Validation: Check for None (At least one)
            if (selectedCount == 0) {
                showAlert(Alert.AlertType.WARNING, "Προσοχή", "Παρακαλώ επιλέξτε τουλάχιστον ένα αεροσκάφος.");
                return;
            }

            // 4. Prepare serial numbers
            List<String> serialNumbers = new ArrayList<>();
            for (Aircraft a : selectedAircrafts) {
                serialNumbers.add(a.getSerialNumber());
            }

            if (isDisengageMode) {
                // --- ΕΚΤΕΛΕΣΗ ΑΠΟΔΕΣΜΕΥΣΗΣ ---
                missionService.disengageAircraftFromMission(selectedMission.getId(), serialNumbers);
                showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Τα αεροσκάφη αποδεσμεύτηκαν επιτυχώς.");
            } else {
                // --- ΕΚΤΕΛΕΣΗ ΔΕΣΜΕΥΣΗΣ ---
                int totalRequired = selectedMission.getQuantity();
                int alreadyAssigned = missionService.getAssignedAircraftCount(selectedMission.getId());
                int maxAllowed = totalRequired - alreadyAssigned;

                if (selectedCount > maxAllowed) {
                    showAlert(Alert.AlertType.ERROR, "Σφάλμα Πλήθους", 
                        "Η αποστολή χρειάζεται ακόμα " + maxAllowed + " αεροσκάφη. Επιλέξατε " + selectedCount + ".");
                    return;
                }

                missionService.reserveAircraftForMission(selectedMission.getId(), serialNumbers);
                showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Τα αεροσκάφη δεσμεύτηκαν επιτυχώς.");
            }

            // 5. Close window
            Stage stage = (Stage) missionComboBox.getScene().getWindow();
            stage.close();

        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Σφάλμα", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Σφάλμα", "Database Error: " + e.getMessage());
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