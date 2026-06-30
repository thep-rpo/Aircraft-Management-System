package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.service.AircraftService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import java.math.BigDecimal;
import java.util.Map;

public class AddAircraftController {

    @FXML private TextField txtSerialNumber;
    @FXML private ComboBox<String> cmbModel; // Άλλαξε από TextField σε ComboBox
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtFlightHours;
    @FXML private TextField txtThreshold;
    @FXML private Button btnCancel;

    private final AircraftService aircraftService = new AircraftService();
    private boolean saveClicked = false;

    // Το λεξικό που θα κρατάει τη σύνδεση Ονόματος -> ID
    private Map<String, Integer> modelMap;

    @FXML
    public void initialize() {
        cmbStatus.setValue("Flight Ready");

        // Φέρνουμε τα μοντέλα από τη βάση και γεμίζουμε το ComboBox
        modelMap = aircraftService.getAircraftModelsMap();
        cmbModel.getItems().addAll(modelMap.keySet());

        // Προεπιλογή του πρώτου στοιχείου αν η λίστα δεν είναι άδεια
        if (!modelMap.isEmpty()) {
            cmbModel.getSelectionModel().selectFirst();
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        // Διαβάζουμε τι έγραψε ο χρήστης και αφαιρούμε τυχόν κενά στην αρχή/τέλος
        String inputSerial = txtSerialNumber.getText().trim();

        // Έλεγχος 1: Είναι κενό;
        if (inputSerial.isEmpty()) {
            showAlert("Σφάλμα", "Το Serial Number δεν μπορεί να είναι κενό.");
            return; // Σταματάει τη διαδικασία εδώ
        }

        // Έλεγχος 2: Υπάρχει ήδη;
        if (aircraftService.isSerialNumberTaken(inputSerial)) {
            showAlert("Διπλότυπο Αεροσκάφος", "Το Serial Number '" + inputSerial + "' υπάρχει ήδη στον στόλο! Παρακαλώ εισάγετε ένα μοναδικό S/N.");
            return; // Σταματάει τη διαδικασία εδώ
        }

        // Αν πέρασε τους ελέγχους, προχωράμε στην κανονική αποθήκευση
        try {
            Aircraft aircraft = new Aircraft();
            aircraft.setSerialNumber(inputSerial);

            String selectedModelName = cmbModel.getValue();
            int realModelId = modelMap.get(selectedModelName);
            aircraft.setModelId(realModelId);

            aircraft.setStatus(cmbStatus.getValue());
            aircraft.setFlightHours(new BigDecimal(txtFlightHours.getText()));
            aircraft.setNextServiceThreshold(Double.parseDouble(txtThreshold.getText()));

            boolean success = aircraftService.addAircraft(aircraft);
            if (success) {
                saveClicked = true;
                closeStage();
            }
        } catch (NumberFormatException e) {
            showAlert("Σφάλμα Μορφής", "Ελέγξτε τη μορφή των αριθμητικών πεδίων (Ώρες και Όριο).");
        } catch (IllegalArgumentException e) {
            showAlert("Σφάλμα", e.getMessage());
        }
    }

    // Βοηθητική μέθοδος για να εμφανίζουμε μηνύματα σφάλματος εύκολα
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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