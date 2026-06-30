package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Mission;
import com.uniwa.aircraftMS.service.MissionService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;


import java.time.LocalDate;
import java.util.List;
import javafx.event.ActionEvent;
public class MissionActHistController {

    @FXML private ToggleButton btnToggleProgram;
    @FXML private ToggleButton btnToggleHistory;
    @FXML private VBox paneProgram;
    @FXML private VBox paneHistory;
    @FXML private javafx.scene.layout.BorderPane historyRoot;

    // Filters
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private TextField txtMissionId;
    @FXML private TextField txtSerialNumber;
    @FXML private ComboBox<String> cmbMissionType;
    @FXML private Spinner<Integer> spnNumAircraft;
    
    @FXML private ComboBox<String> cmbAircraftModel;

    // Tables
    @FXML private TableView<Mission> tblScheduledAll;
    @FXML private TableView<Mission> tblActive;
    @FXML private TableView<Mission> tblHistory;

    // Bottom Console
    @FXML private ListView<String> listAssignedAircraft;

    // Buttons
    @FXML private Button btnActivate;
    @FXML private Button btnConclude;

    private final MissionService missionService = new MissionService();
    private boolean isHistoryMode = false;

    @FXML
    public void initialize() {
        ToggleGroup group = new ToggleGroup();
        btnToggleProgram.setToggleGroup(group);
        btnToggleHistory.setToggleGroup(group);
        
        List<String> models = missionService.getAvailableAircraftModels();
        cmbAircraftModel.setItems(FXCollections.observableArrayList(models));

        // --- NEW: Setup Mission Type Filter ---
        cmbMissionType.getItems().addAll("Patrol", "Intercept", "Training", "Escort");

        // --- NEW: Setup Number of Aircraft Filter (0 = No Filter, Max 100) ---
        SpinnerValueFactory<Integer> aircraftFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0);
        spnNumAircraft.setValueFactory(aircraftFactory);
        // Listeners for the remaining THREE tables
        tblScheduledAll.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblActive.getSelectionModel().clearSelection();
                tblHistory.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        tblActive.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblScheduledAll.getSelectionModel().clearSelection();
                tblHistory.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        tblHistory.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblScheduledAll.getSelectionModel().clearSelection();
                tblActive.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        performSearch();
    }

    // Gets selected mission across ALL THREE tables
    private Mission getSelectedMission() {
        if (tblScheduledAll.getSelectionModel().getSelectedItem() != null) return tblScheduledAll.getSelectionModel().getSelectedItem();
        if (tblActive.getSelectionModel().getSelectedItem() != null) return tblActive.getSelectionModel().getSelectedItem();
        if (tblHistory.getSelectionModel().getSelectedItem() != null) return tblHistory.getSelectionModel().getSelectedItem();
        return null;
    }

    // Handles Button states AND fetches serial numbers, protecting past missions
    private void updateSelectionDetails(Mission selected) {
        if (selected == null) {
            btnActivate.setDisable(true);
            btnConclude.setDisable(true);
            listAssignedAircraft.setItems(FXCollections.observableArrayList()); 
        } else {
            boolean isPastMission = selected.getMissionDate().isBefore(LocalDate.now());

            if (isPastMission && "Scheduled".equals(selected.getStatus())) {
                btnActivate.setDisable(true);
                btnConclude.setDisable(true);
            } else if ("Active".equals(selected.getStatus())) {
                btnActivate.setDisable(true);   
                btnConclude.setDisable(false);  
            } else if ("Scheduled".equals(selected.getStatus())) {
                btnActivate.setDisable(false);  
                btnConclude.setDisable(false);  
            } else {
                btnActivate.setDisable(true);
                btnConclude.setDisable(true);
            }

            List<String> serials = missionService.getAssignedAircraftForMission(selected.getId());
            listAssignedAircraft.setItems(FXCollections.observableArrayList(serials));
        }
    }

    @FXML
    private void switchView() {
        if (btnToggleHistory.isSelected()) {
            isHistoryMode = true;
            paneProgram.setVisible(false);
            paneHistory.setVisible(true);
        } else {
            isHistoryMode = false;
            paneProgram.setVisible(true);
            paneHistory.setVisible(false);
        }
        performSearch();
    }

    @FXML
    private void performSearch() {
        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        Integer mId = parseInteger(txtMissionId.getText());
        
        String serial = txtSerialNumber.getText();
        String model = cmbAircraftModel.getValue();
        // --- UPDATED VARIABLES ---
        String mType = cmbMissionType.getValue();
        
        // If spinner is 0, we pass null so the DAO ignores this filter. Otherwise, we pass the exact number.
        Integer numAircraft = spnNumAircraft.getValue() == 0 ? null : spnNumAircraft.getValue();

        boolean hasResults = false;

        if (isHistoryMode) {
            List<Mission> history = missionService.searchMissions("HISTORY", from, to, mId, mType, serial, model, numAircraft);
            tblHistory.setItems(FXCollections.observableArrayList(history));
            if (!history.isEmpty()) hasResults = true;
        } else {
            List<Mission> scheduled = missionService.searchMissions("SCHEDULED", from, to, mId, mType, serial, model, numAircraft);
            List<Mission> active = missionService.searchMissions("ACTIVE", from, to, mId, mType, serial, model, numAircraft);
            
            tblScheduledAll.setItems(FXCollections.observableArrayList(scheduled));
            tblActive.setItems(FXCollections.observableArrayList(active));

            if (!scheduled.isEmpty() || !active.isEmpty()) hasResults = true;
        }

        if (!hasResults) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Αποτέλεσμα Αναζήτησης");
            alert.setHeaderText(null);
            alert.setContentText("Δεν υπάρχουν αποτελέσματα");
            alert.show();
        }
    }

    @FXML
    public void activateMission(ActionEvent event) {
        Mission selected = tblScheduledAll.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // --- THE NEW EMERGENCY MAINTENANCE CHECK ---
        boolean unreadyFound = missionService.validateAndCleanMissionAircraft(selected.getId());
        
        if (unreadyFound) {
            // Kick-out happened! Throw the specific error message and STOP activation.
            showAlert(Alert.AlertType.ERROR, "Αδυναμία Εκκίνησης", 
                "Βρέθηκε αεροσκάφος σε συντήρηση αδυναμία εκκίνησης αποστολής επιστροφή σε φάση ανάθεσης αεροσκάφους.");
            
            // Refresh the screen. The mission will now show as incomplete and won't be activatable!
            performSearch(); 
            return; 
        }
        // ------------------------------------------

        // If the code reaches here, all planes are Flight Ready. Proceed normally!
        try {
            missionService.activateMission(selected.getId());
            showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Η αποστολή (ID: " + selected.getId() + ") ενεργοποιήθηκε επιτυχώς!");
            
            // Refresh tables after activation
            performSearch();
            
            btnActivate.setDisable(true);
            btnConclude.setDisable(true);
            listAssignedAircraft.getItems().clear();
            
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Σφάλμα Ενεργοποίησης", e.getMessage());
        }
    }

    @FXML
    private void concludeMission() {
        Mission selected = getSelectedMission(); 
        if (selected != null) {
            try {
                missionService.concludeMission(selected.getId());
                showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Η αποστολή ολοκληρώθηκε (Concluded) και τα αεροσκάφη αποδεσμεύτηκαν.");
                performSearch();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Σφάλμα", e.getMessage());
            }
        }
    }

    @FXML
    private void clearFilters() {
        dpFrom.setValue(null);
        dpTo.setValue(null);
        txtMissionId.clear();
        txtSerialNumber.clear();
        
        cmbMissionType.setValue(null); 
        spnNumAircraft.getValueFactory().setValue(0); // Reset to 0 (No filter)
        cmbAircraftModel.setValue(null);
        performSearch();
    }

    @FXML
    private void goBack() {
        javafx.scene.layout.StackPane parentContainer = (javafx.scene.layout.StackPane) historyRoot.getParent();
        if (parentContainer != null) {
            parentContainer.getChildren().remove(historyRoot);
        }
    }

    private Integer parseInteger(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}