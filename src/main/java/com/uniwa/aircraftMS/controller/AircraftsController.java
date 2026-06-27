// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.controller;

import javafx.collections.FXCollections;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.model.Aircraft;

public class AircraftsController {

    @FXML private TableView<Aircraft> aircraftTable;
    @FXML private TableColumn<Aircraft, Integer> colId;
    @FXML private TableColumn<Aircraft, String> colRegNo;
    @FXML private TableColumn<Aircraft, String> colModel;
    @FXML private TableColumn<Aircraft, String> colStatus;

    private AircraftDAO aircraftDAO = new AircraftDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRegNo.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadData();
    }

    private void loadData() {
        ObservableList<Aircraft> aircraftList = FXCollections.observableArrayList(aircraftDAO.findAll());
        aircraftTable.setItems(aircraftList);
    }
}