package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.service.AircraftService;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import java.math.BigDecimal;

public class AddAircraftController {

    @FXML private TextField txtSerialNumber;
    @FXML private TextField txtModelId;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtFlightHours;
    @FXML private TextField txtThreshold;
    @FXML private Button btnCancel;

    private final AircraftService aircraftService = new AircraftService();
    private boolean saveClicked = false;

    @FXML
    public void initialize() {
        cmbStatus.setValue("Flight Ready");
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        try {
            Aircraft aircraft = new Aircraft();
            aircraft.setSerialNumber(txtSerialNumber.getText());
            aircraft.setModelId(Integer.parseInt(txtModelId.getText()));
            aircraft.setStatus(cmbStatus.getValue());
            aircraft.setFlightHours(new BigDecimal(txtFlightHours.getText()));
            aircraft.setNextServiceThreshold(Double.parseDouble(txtThreshold.getText()));

            boolean success = aircraftService.addAircraft(aircraft);
            if (success) {
                saveClicked = true;
                closeStage();
            }
        } catch (NumberFormatException e) {
            System.out.println("Σφάλμα: Ελέγξτε τη μορφή των αριθμητικών πεδίων.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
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