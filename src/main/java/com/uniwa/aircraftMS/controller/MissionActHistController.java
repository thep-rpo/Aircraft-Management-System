package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Mission;
import com.uniwa.aircraftMS.service.MissionService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class MissionActHistController {

    @FXML private ToggleButton btnToggleProgram;
    @FXML private ToggleButton btnToggleHistory;
    @FXML private VBox paneProgram;
    @FXML private VBox paneHistory;

    // Filters
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private TextField txtMissionId;
    @FXML private TextField txtMissionType;
    @FXML private TextField txtSerialNumber;
    @FXML private TextField txtNumAircraft;
    @FXML private ComboBox<String> cmbAircraftModel;

    // Tables
    @FXML private TableView<Mission> tblToday;
    @FXML private TableView<Mission> tblScheduledAll;
    @FXML private TableView<Mission> tblActive;
    @FXML private TableView<Mission> tblHistory;

    // Buttons
    @FXML private Button btnActivate;
    @FXML private Button btnConclude;

    // Add this declaration at the top
    @FXML 
    private javafx.scene.layout.BorderPane historyRoot;

    @FXML private ListView<String> listAssignedAircraft;
    
    private final MissionService missionService = new MissionService();
    private boolean isHistoryMode = false;

    @FXML
    public void initialize() {
        ToggleGroup group = new ToggleGroup();
        btnToggleProgram.setToggleGroup(group);
        btnToggleHistory.setToggleGroup(group);
        
        List<String> models = missionService.getAvailableAircraftModels();
        cmbAircraftModel.setItems(FXCollections.observableArrayList(models));

        // Listeners for ALL FOUR tables to clear others and fetch details
        
        tblToday.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblScheduledAll.getSelectionModel().clearSelection();
                tblActive.getSelectionModel().clearSelection();
                tblHistory.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        tblScheduledAll.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblToday.getSelectionModel().clearSelection();
                tblActive.getSelectionModel().clearSelection();
                tblHistory.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        tblActive.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblToday.getSelectionModel().clearSelection();
                tblScheduledAll.getSelectionModel().clearSelection();
                tblHistory.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        tblHistory.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tblToday.getSelectionModel().clearSelection();
                tblScheduledAll.getSelectionModel().clearSelection();
                tblActive.getSelectionModel().clearSelection();
                updateSelectionDetails(newSel);
            } else if (getSelectedMission() == null) updateSelectionDetails(null);
        });

        performSearch();
    }
    // Helper method to get the selected mission from whichever table was clicked
    // Helper method to get the selected mission from whichever of the THREE tables was clicked
 // Gets selected mission across ALL FOUR tables (including history)
    private Mission getSelectedMission() {
        if (tblToday.getSelectionModel().getSelectedItem() != null) return tblToday.getSelectionModel().getSelectedItem();
        if (tblScheduledAll.getSelectionModel().getSelectedItem() != null) return tblScheduledAll.getSelectionModel().getSelectedItem();
        if (tblActive.getSelectionModel().getSelectedItem() != null) return tblActive.getSelectionModel().getSelectedItem();
        if (tblHistory.getSelectionModel().getSelectedItem() != null) return tblHistory.getSelectionModel().getSelectedItem();
        return null;
    }

    // Handles BOTH Button states AND fetching the serial numbers for the bottom pane
    private void updateSelectionDetails(Mission selected) {
        if (selected == null) {
            btnActivate.setDisable(true);
            btnConclude.setDisable(true);
            listAssignedAircraft.setItems(FXCollections.observableArrayList()); // Clear list
        } else {
            // 1. Handle Buttons
            if ("Active".equals(selected.getStatus())) {
                btnActivate.setDisable(true);
                btnConclude.setDisable(false);
            } else if ("Scheduled".equals(selected.getStatus())) {
                btnActivate.setDisable(false);
                btnConclude.setDisable(false);
            } else {
                btnActivate.setDisable(true);
                btnConclude.setDisable(true);
            }

            // 2. Fetch and display aircraft serials in the bottom console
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
        String mType = txtMissionType.getText();
        String serial = txtSerialNumber.getText();
        String model = cmbAircraftModel.getValue();
        Integer numAircraft = parseInteger(txtNumAircraft.getText());

        boolean hasResults = false;

        if (isHistoryMode) {
            List<Mission> history = missionService.searchMissions("HISTORY", from, to, mId, mType, serial, model, numAircraft);
            tblHistory.setItems(FXCollections.observableArrayList(history));
            if (!history.isEmpty()) hasResults = true;
        } else {
            List<Mission> today = missionService.searchMissions("TODAY", from, to, mId, mType, serial, model, numAircraft);
            List<Mission> scheduled = missionService.searchMissions("SCHEDULED", from, to, mId, mType, serial, model, numAircraft);
            List<Mission> active = missionService.searchMissions("ACTIVE", from, to, mId, mType, serial, model, numAircraft);
            
            tblToday.setItems(FXCollections.observableArrayList(today));
            tblScheduledAll.setItems(FXCollections.observableArrayList(scheduled));
            tblActive.setItems(FXCollections.observableArrayList(active));

            if (!today.isEmpty() || !scheduled.isEmpty() || !active.isEmpty()) hasResults = true;
        }

        // SRS Validation: Show alert if literally 0 data comes back based on filters
        if (!hasResults) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Αποτέλεσμα Αναζήτησης");
            alert.setHeaderText(null);
            alert.setContentText("Δεν υπάρχουν αποτελέσματα");
            alert.show();
        }
    }

    @FXML
    private void activateMission() {
        Mission selected = getSelectedMission(); // Use the helper method
        if (selected != null) {
            try {
                missionService.activateMission(selected.getId());
                showAlert(Alert.AlertType.INFORMATION, "Επιτυχία", "Η αποστολή ενεργοποιήθηκε.");
                performSearch(); 
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Σφάλμα", e.getMessage());
            }
        }
    }

    @FXML
    private void concludeMission() {
        Mission selected = getSelectedMission(); // Use the helper method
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
        txtMissionType.clear();
        txtSerialNumber.clear();
        txtNumAircraft.clear();
        cmbAircraftModel.setValue(null);
        performSearch();
    }


    @FXML
    private void goBack() {
        // Find the StackPane that is holding us
        javafx.scene.layout.StackPane parentContainer = (javafx.scene.layout.StackPane) historyRoot.getParent();
        
        // Remove this history screen, which instantly reveals the menu underneath!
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