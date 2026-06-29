package com.uniwa.aircraftMS.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import com.uniwa.aircraftMS.service.AircraftService;
import com.uniwa.aircraftMS.model.Aircraft;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class AircraftsController {

    @FXML private TableView<Aircraft> aircraftTable;
    @FXML private TableColumn<Aircraft, String> colSerialNumber;
    @FXML private TableColumn<Aircraft, Integer> colModelId;
    @FXML private TableColumn<Aircraft, String> colStatus;
    @FXML private TableColumn<Aircraft, BigDecimal> colFlightHours;

    // Χρησιμοποιούμε το Service, όχι απευθείας το DAO
    private AircraftService aircraftService = new AircraftService();

    @FXML
    public void initialize() {
        // Τα strings εδώ πρέπει να είναι ΟΛΟΙΔΙΑ με τα ονόματα των μεταβλητών στο Aircraft.java
        colSerialNumber.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colModelId.setCellValueFactory(new PropertyValueFactory<>("modelId"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colFlightHours.setCellValueFactory(new PropertyValueFactory<>("flightHours"));

        loadData();
    }

    @FXML
    private void openAddAircraftDialog() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/add_aircraft.fxml"));
            javafx.scene.Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Προσθήκη Νέου Αεροσκάφους");
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            dialogStage.initOwner(aircraftTable.getScene().getWindow());
            dialogStage.setScene(new javafx.scene.Scene(root));

            AddAircraftController controller = loader.getController();
            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                loadData(); // Ανανέωση του πίνακα αν έγινε αποθήκευση
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        // Αντλούμε τα δεδομένα μέσω του Service
        ObservableList<Aircraft> aircraftList = FXCollections.observableArrayList(aircraftService.getAllAircrafts());
        aircraftTable.setItems(aircraftList);
    }
}