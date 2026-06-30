package com.uniwa.aircraftMS.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import com.uniwa.aircraftMS.service.AircraftService;
import com.uniwa.aircraftMS.model.Aircraft;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AircraftsController {

    @FXML private TableView<Aircraft> aircraftTable;
    @FXML private TableColumn<Aircraft, String> colSerialNumber;
    @FXML private TableColumn<Aircraft, String> colModelId; // Προσοχή: Ο τύπος άλλαξε σε String
    @FXML private TableColumn<Aircraft, String> colStatus;
    @FXML private TableColumn<Aircraft, BigDecimal> colFlightHours;

    private AircraftService aircraftService = new AircraftService();

    // Το ανάποδο λεξικό: θα δέχεται ID (Integer) και θα βγάζει Όνομα (String)
    private Map<Integer, String> reverseModelMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Αντλούμε το κανονικό λεξικό (Όνομα -> ID) και το αντιστρέφουμε
        Map<String, Integer> normalMap = aircraftService.getAircraftModelsMap();
        for (Map.Entry<String, Integer> entry : normalMap.entrySet()) {
            reverseModelMap.put(entry.getValue(), entry.getKey());
        }

        colSerialNumber.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));

        // Το "έξυπνο" κόλπο: Αντί να διαβάζει το νούμερο, ψάχνει το όνομα στο λεξικό
        colModelId.setCellValueFactory(cellData -> {
            int id = cellData.getValue().getModelId();
            String name = reverseModelMap.getOrDefault(id, "Άγνωστο Μοντέλο (" + id + ")");
            return new SimpleStringProperty(name);
        });

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colFlightHours.setCellValueFactory(new PropertyValueFactory<>("flightHours"));

        loadData();
    }

    private void loadData() {
        ObservableList<Aircraft> aircraftList = FXCollections.observableArrayList(aircraftService.getAllAircrafts());
        aircraftTable.setItems(aircraftList);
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
                loadData();
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        Aircraft selectedAircraft = aircraftTable.getSelectionModel().getSelectedItem();

        if (selectedAircraft != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Επιβεβαίωση Διαγραφής");
            alert.setHeaderText("Πρόκειται να διαγράψετε ένα αεροσκάφος.");
            alert.setContentText("Είστε σίγουροι ότι θέλετε να διαγράψετε το S/N: " + selectedAircraft.getSerialNumber() + ";");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                aircraftService.deleteAircraft(selectedAircraft.getSerialNumber());
                loadData();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Καμία Επιλογή");
            alert.setHeaderText(null);
            alert.setContentText("Παρακαλώ επιλέξτε ένα αεροσκάφος από τον πίνακα πρώτα.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleEdit() {
        Aircraft selectedAircraft = aircraftTable.getSelectionModel().getSelectedItem();

        if (selectedAircraft != null) {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/edit_aircraft.fxml"));
                javafx.scene.Parent root = loader.load();

                EditAircraftController controller = loader.getController();
                controller.setAircraft(selectedAircraft);

                Stage dialogStage = new Stage();
                dialogStage.setTitle("Επεξεργασία Αεροσκάφους");
                dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
                dialogStage.initOwner(aircraftTable.getScene().getWindow());
                dialogStage.setScene(new javafx.scene.Scene(root));

                dialogStage.showAndWait();

                if (controller.isUpdateClicked()) {
                    loadData();
                }
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Καμία Επιλογή");
            alert.setHeaderText(null);
            alert.setContentText("Παρακαλώ επιλέξτε ένα αεροσκάφος από τον πίνακα πρώτα.");
            alert.showAndWait();
        }
    }


}