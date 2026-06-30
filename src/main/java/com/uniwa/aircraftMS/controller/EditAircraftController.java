package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.service.AircraftService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.Map;

public class EditAircraftController {

    @FXML private TextField txtSerialNumber;
    @FXML private ComboBox<String> cmbModel;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtFlightHours;
    @FXML private TextField txtThreshold;
    @FXML private Button btnCancel;

    private final AircraftService aircraftService = new AircraftService();
    private boolean updateClicked = false;
    private Map<String, Integer> modelMap;
    private Aircraft currentAircraft;

    @FXML
    public void initialize() {
        modelMap = aircraftService.getAircraftModelsMap();
        cmbModel.getItems().addAll(modelMap.keySet());
    }

    // Γεμίζει τη φόρμα με τα στοιχεία του επιλεγμένου αεροσκάφους
    public void setAircraft(Aircraft aircraft) {
        this.currentAircraft = aircraft;
        txtSerialNumber.setText(aircraft.getSerialNumber());
        txtFlightHours.setText(aircraft.getFlightHours().toString());
        txtThreshold.setText(String.valueOf(aircraft.getNextServiceThreshold()));

        // Βρίσκει και θέτει το σωστό όνομα μοντέλου
        for (Map.Entry<String, Integer> entry : modelMap.entrySet()) {
            if (entry.getValue() == aircraft.getModelId()) {
                cmbModel.setValue(entry.getKey());
                break;
            }
        }

        // --- ΕΞΥΠΝΗ ΛΟΓΙΚΗ ΚΑΤΑΣΤΑΣΗΣ ---
        if ("On Mission".equals(aircraft.getStatus())) {
            // Αν το αεροπλάνο είναι ΗΔΗ σε αποστολή, προσθέτουμε την επιλογή προσωρινά για να φαίνεται
            if (!cmbStatus.getItems().contains("On Mission")) {
                cmbStatus.getItems().add("On Mission");
            }
            cmbStatus.setValue("On Mission");
            // Κλειδώνουμε το πεδίο: Δεν μπορεί να το αλλάξει μέχρι να τελειώσει η αποστολή αυτόματα!
            cmbStatus.setDisable(true);
        } else {
            // Αν ΔΕΝ είναι σε αποστολή, του δίνουμε κανονικά πρόσβαση να επιλέξει
            // μεταξύ Flight Ready και Maintenance (το πεδίο παραμένει ξεκλείδωτο)
            cmbStatus.setValue(aircraft.getStatus());
            cmbStatus.setDisable(false);

            // Καθαρίζουμε το "On Mission" σε περίπτωση που είχε μπει από προηγούμενο κλικ
            cmbStatus.getItems().remove("On Mission");
        }
    }

    public boolean isUpdateClicked() {
        return updateClicked;
    }

    @FXML
    private void handleUpdate() {
        try {
            currentAircraft.setModelId(modelMap.get(cmbModel.getValue()));
            currentAircraft.setStatus(cmbStatus.getValue());
            currentAircraft.setFlightHours(new BigDecimal(txtFlightHours.getText()));
            currentAircraft.setNextServiceThreshold(Double.parseDouble(txtThreshold.getText()));

            if (aircraftService.updateAircraft(currentAircraft)) {
                updateClicked = true;
                closeStage();
            }
        } catch (Exception e) {
            System.out.println("Σφάλμα μορφοποίησης κατά την ενημέρωση.");
        }
    }

    @FXML
    private void handleCancel() {
        closeStage();
    }

    private void closeStage() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }
}