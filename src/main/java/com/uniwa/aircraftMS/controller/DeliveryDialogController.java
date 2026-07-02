package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Contract;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.scene.control.TextField;
import com.uniwa.aircraftMS.utils.AlertWrapper;

import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.service.ContractService;

public class DeliveryDialogController {

    private int contractId;
    
    @FXML
    private TableView<DeliveryScheduleDTO> deliveryTable;

    @FXML
    private TableColumn<DeliveryScheduleDTO, LocalDate> colDate;

    @FXML
    private TableColumn<DeliveryScheduleDTO, Integer> colExpected;

    @FXML
    private TableColumn<DeliveryScheduleDTO, Integer> colDelivered;

    private final ContractService contractService =
            new ContractService();
    
    @FXML
    private TextField txtDeliveredQuantity;

    public void setContractId(int contractId) {

        this.contractId = contractId;
        loadDeliveries();
    }
    
    private void loadDeliveries() {

        deliveryTable.setItems(

                FXCollections.observableArrayList(

                        contractService.getDeliveriesByContract(contractId)

                )

        );

    }

    @FXML
    public void initialize() {

        colDate.setCellValueFactory(
                new PropertyValueFactory<>("deliveryDate"));

        colExpected.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colDelivered.setCellValueFactory(
                new PropertyValueFactory<>("quantityDelivered"));

    }
    
    @FXML
    private void handleSaveDelivery() {

        DeliveryScheduleDTO selected =
                deliveryTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Επιλέξτε μία προγραμματισμένη παράδοση.");

            return;
        }

        if (txtDeliveredQuantity.getText().isBlank()) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Συμπληρώστε την παραδοθείσα ποσότητα.");

            return;
        }

        try {

            int delivered =
                    Integer.parseInt(
                            txtDeliveredQuantity.getText());

            if (delivered <= 0) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Η ποσότητα πρέπει να είναι θετική.");

                return;
            }

            if (delivered > selected.getQuantity()) {

                AlertWrapper.showError(
                        "Μη έγκυρη ποσότητα",
                        "Η παραδοθείσα ποσότητα δεν μπορεί να είναι μεγαλύτερη από την προγραμματισμένη.");

                return;
            }

            String result =
                    contractService.registerDelivery(
                            contractId,
                            selected.getDeliveryId(),
                            delivered);

            switch (result) {

                case "SUCCESS_FULLY_DELIVERED":

                    AlertWrapper.showSuccess(
                            "Επιτυχία",
                            "Η παράδοση καταχωρήθηκε επιτυχώς. Η σύμβαση ολοκληρώθηκε (ΠΑΡΑΔΟΘΗΚΕ).");

                    loadDeliveries();

                    break;

                case "SUCCESS_PARTIALLY_DELIVERED":

                    AlertWrapper.showSuccess(
                            "Επιτυχία",
                            "Η παράδοση καταχωρήθηκε επιτυχώς.");

                    loadDeliveries();

                    break;

                case "CONTRACT_NOT_FOUND":

                    AlertWrapper.showError(
                            "Σφάλμα",
                            "Η σύμβαση δεν βρέθηκε.");

                    break;

                case "CONTRACT_CANCELED":

                    AlertWrapper.showError(
                            "Σφάλμα",
                            "Η σύμβαση είναι ακυρωμένη και δεν δέχεται παραδόσεις.");

                    break;

                case "CONTRACT_ALREADY_DELIVERED":

                    AlertWrapper.showError(
                            "Σφάλμα",
                            "Η σύμβαση έχει ήδη παραδοθεί πλήρως.");

                    break;

                case "INVALID_DELIVERY_QUANTITY":

                    AlertWrapper.showError(
                            "Μη έγκυρη ποσότητα",
                            "Η παραδοθείσα ποσότητα δεν είναι έγκυρη για την επιλεγμένη παράδοση.");

                    break;

                
                case "DB_ERROR":
                    AlertWrapper.showError(
                            "Σφάλμα Βάσης Δεδομένων",
                            "Προέκυψε σφάλμα κατά την εκτέλεση της συναλλαγής στη βάση.");
                    break;
                    
                default:
                    // Εμφανίζουμε το πραγματικό result για να ξέρουμε τι επέστρεψε το Service
                    AlertWrapper.showError(
                            "Σφάλμα Συστήματος",
                            "Παρουσιάστηκε σφάλμα. Κωδικός σφάλματος από το Service: " + result);
            }

        }

        catch (NumberFormatException ex) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Η ποσότητα πρέπει να είναι αριθμός.");

        }

    }
}