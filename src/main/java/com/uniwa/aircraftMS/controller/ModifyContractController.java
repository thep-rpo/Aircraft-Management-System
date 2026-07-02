package com.uniwa.aircraftMS.controller;

import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import com.uniwa.aircraftMS.dto.ContractEditDTO;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.ContractUpdateDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.service.ContractService;
import com.uniwa.aircraftMS.service.BudgetService;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ModifyContractController {

	private ContractEditDTO contract;
	
	private final ContractService contractService = new ContractService();
	
	private BigDecimal currentCost = BigDecimal.ZERO;
	
	private final ObservableList<DeliveryScheduleDTO> deliveries = FXCollections.observableArrayList();
	
	private long remainingBudget = 0;
	
    @FXML
    private Label lblContractId;

    @FXML
    private ComboBox<String> cmbManufacturer;

    @FXML
    private ComboBox<AircraftModelDTO> cmbModel;

    @FXML
    private TextField txtQuantity;

    @FXML
    private TextField txtTotalCost;

    @FXML
    private DatePicker dpDeliveryDate;

    @FXML
    private TextField txtDeliveryQuantity;

    @FXML
    private Button btnAddDelivery;

    @FXML
    private Button btnRemoveDelivery;

    @FXML
    private Button btnSaveChanges;

    @FXML
    private Button btnCancel;

    @FXML
    private TableView<DeliveryScheduleDTO> deliveryTable;

    @FXML
    private TableColumn<DeliveryScheduleDTO, LocalDate> colDeliveryDate;

    @FXML
    private TableColumn<DeliveryScheduleDTO, Integer> colDeliveryQuantity;

    
    public void setContractData(ContractEditDTO contract) {

        this.contract = contract;

        lblContractId.setText(
                String.valueOf(contract.getContractId()));

        txtQuantity.setText(
                String.valueOf(contract.getQuantity()));

        cmbManufacturer.setValue(
                contract.getManufacturer());

        loadModels(
                contract.getManufacturer());

        cmbModel.getItems()
                .stream()
                .filter(model ->
                        model.getModelId()
                        == contract.getModelId())
                .findFirst()
                .ifPresent(model -> {

                    cmbModel.setValue(model);

                    // Φόρτωση μοναδιαίου κόστους του μοντέλου
                    currentCost =
                            contractService.getModelUnitCost(
                                    model.getModelId());

                    // Επαναϋπολογισμός συνολικού κόστους
                    recalculateTotalCost();

                });

        deliveries.setAll(
                contractService.getContractDeliveries(
                        contract.getContractId()));

        deliveryTable.refresh();

        validateBudget();
    }
    
    @FXML
    private void initialize() {

    	loadRemainingBudget();
    	
        cmbManufacturer.setItems(

                FXCollections.observableArrayList(

                        contractService.getAllManufacturers()

                )

        );

        cmbManufacturer.setOnAction(event -> {

            String manufacturer =
                    cmbManufacturer.getValue();

            if (manufacturer != null) {

                loadModels(manufacturer);

            }

        });
        
        cmbModel.setOnAction(event -> {

            AircraftModelDTO model =
                    cmbModel.getValue();

            if (model != null) {

                currentCost =
                        contractService.getModelUnitCost(
                                model.getModelId());

                recalculateTotalCost();
            }
        });
        
        txtQuantity.textProperty().addListener(
                (obs, oldVal, newVal) ->
                        recalculateTotalCost());
        
        colDeliveryDate.setCellValueFactory(
                new PropertyValueFactory<>(
                        "deliveryDate"));

        colDeliveryQuantity.setCellValueFactory(
                new PropertyValueFactory<>(
                        "quantity"));

        deliveryTable.setItems(deliveries);
    }
    
    private void recalculateTotalCost() {

        if (currentCost.equals(BigDecimal.ZERO)
                || txtQuantity.getText().trim().isEmpty()) {

            txtTotalCost.clear();
            txtTotalCost.setStyle(null);
            return;
        }

        try {

            int quantity =
                    Integer.parseInt(
                            txtQuantity.getText().trim());

            BigDecimal total =
                    currentCost.multiply(
                            BigDecimal.valueOf(quantity));

            txtTotalCost.setText(
                    total.toPlainString());

            validateBudget();

        }
        catch (NumberFormatException ex) {

            txtTotalCost.clear();
            txtTotalCost.setStyle(null);

        }
    }
    
    private void loadModels(String manufacturer) {

        cmbModel.setItems(

                FXCollections.observableArrayList(

                        contractService.getModelsByManufacturer(
                                manufacturer)

                )

        );

    }
    
    @FXML
    private void handleAddDelivery() {

        if (dpDeliveryDate.getValue() == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Επιλέξτε ημερομηνία παράδοσης.");

            return;
        }

        if (txtDeliveryQuantity.getText().trim().isEmpty()) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Συμπληρώστε ποσότητα.");

            return;
        }

        try {

            int quantity =
                    Integer.parseInt(
                            txtDeliveryQuantity.getText().trim());

            if (quantity <= 0) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Η ποσότητα πρέπει να είναι θετική.");

                return;
            }

            if (dpDeliveryDate.getValue()
                              .isBefore(LocalDate.now())) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Η ημερομηνία δεν μπορεί να είναι στο παρελθόν.");

                return;
            }

            int totalScheduled =
                    deliveries.stream()
                              .mapToInt(
                                      DeliveryScheduleDTO::getQuantity)
                              .sum();

            int contractQuantity =
                    Integer.parseInt(
                            txtQuantity.getText());

            if (totalScheduled + quantity >
                    contractQuantity) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Το άθροισμα των παραδόσεων υπερβαίνει την ποσότητα της σύμβασης.");

                return;
            }

            deliveries.add(

                    new DeliveryScheduleDTO(
                            dpDeliveryDate.getValue(),
                            quantity)

            );

            dpDeliveryDate.setValue(null);
            txtDeliveryQuantity.clear();

        }
        catch (NumberFormatException ex) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Η ποσότητα πρέπει να είναι αριθμός.");
        }
    }

    @FXML
    private void handleSaveChanges() {

        if (cmbManufacturer.getValue() == null
                || cmbModel.getValue() == null
                || txtQuantity.getText().trim().isEmpty()
                || txtTotalCost.getText().trim().isEmpty()) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Παρακαλώ συμπληρώστε όλα τα υποχρεωτικά πεδία.");

            return;
        }

        if (deliveries.isEmpty()) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Πρέπει να υπάρχει τουλάχιστον μία προγραμματισμένη παράδοση.");

            return;
        }

        try 
        {

            int quantity =
                    Integer.parseInt(
                            txtQuantity.getText().trim());

            if (quantity <= 0) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Η ποσότητα πρέπει να είναι θετικός αριθμός.");

                return;
            }

            long totalCost =
                    Long.parseLong(
                            txtTotalCost.getText().trim());

            if (totalCost > remainingBudget) {

                AlertWrapper.showError(
                        "Υπέρβαση Προϋπολογισμού",
                        "Το ποσό υπερβαίνει το διαθέσιμο κονδύλι.");

                return;
            }

            int totalDeliveries =
                    deliveries.stream()
                              .mapToInt(DeliveryScheduleDTO::getQuantity)
                              .sum();

            if (totalDeliveries != quantity) {

                AlertWrapper.showError(
                        "Μη έγκυρο χρονοδιάγραμμα",
                        "Το άθροισμα των παραδόσεων πρέπει να ισούται με την ποσότητα.");

                return;
            }

            for (DeliveryScheduleDTO delivery : deliveries) {

                if (delivery.getDeliveryDate().isBefore(LocalDate.now())) {

                    AlertWrapper.showError(
                            "Μη έγκυρη ημερομηνία",
                            "Υπάρχει ημερομηνία παράδοσης στο παρελθόν.");

                    return;
                }
            }

            ContractUpdateDTO dto =
                    new ContractUpdateDTO();

            dto.setContractId(
                    contract.getContractId());

            dto.setModelId(
                    cmbModel.getValue().getModelId());

            dto.setQuantity(
                    quantity);

            dto.setTotalCost(
                    totalCost);

            String result =
                    contractService.updateContract(
                            dto,
                            deliveries);

            if ("SUCCESS".equals(result)) {

                AlertWrapper.showSuccess(
                        "Επιτυχία",
                        "Η σύμβαση τροποποιήθηκε επιτυχώς.");

                handleCancel();

                return;
            }

            switch (result) {

            case "HAS_DELIVERIES":
                AlertWrapper.showError(
                        "Δεν επιτρέπεται η τροποποίηση",
                        "Η σύμβαση δεν μπορεί να τροποποιηθεί γιατί έχει ήδη πραγματοποιηθεί παράδοση αεροσκαφών.");
                break;

            case "UPDATE_ERROR":
                AlertWrapper.showError(
                        "Αποτυχία ενημέρωσης",
                        "Δεν ήταν δυνατή η ενημέρωση της σύμβασης.");
                break;

            case "DB_ERROR":
                AlertWrapper.showError(
                        "Σφάλμα βάσης δεδομένων",
                        "Παρουσιάστηκε σφάλμα κατά την αποθήκευση. Παρακαλώ προσπαθήστε ξανά.");
                break;

            case "INVALID_DELIVERY_QUANTITY":
                AlertWrapper.showError(
                        "Μη έγκυρο χρονοδιάγραμμα",
                        "Το άθροισμα των παραδόσεων πρέπει να ισούται με την ποσότητα της σύμβασης.");
                break;

            default:
                AlertWrapper.showError(
                        "Σφάλμα",
                        "Παρουσιάστηκε άγνωστο σφάλμα.");
            	}

        }
        catch (NumberFormatException ex) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Τα πεδία Ποσότητα και Κόστος πρέπει να περιέχουν μόνο αριθμούς.");
        }
    }

    @FXML
    private void handleCancel() {

        Stage stage =
                (Stage) btnCancel
                        .getScene()
                        .getWindow();

        stage.close();
    }
    
    @FXML
    private void handleRemoveDelivery() {

        DeliveryScheduleDTO selected =
                deliveryTable.getSelectionModel()
                             .getSelectedItem();

        if (selected == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Επιλέξτε μία παράδοση.");

            return;
        }

        if (selected.isDelivered()) {

            AlertWrapper.showError(
                    "Μη επιτρεπτή ενέργεια",
                    "Η παράδοση έχει ήδη εκτελεστεί και δεν μπορεί να διαγραφεί.");

            return;
        }

        deliveries.remove(selected);
    }
    
    private void loadRemainingBudget() {

        Budget budget =
                new BudgetService().getLatestBudget();

        if (budget == null) {

            remainingBudget = 0;

            return;
        }

        remainingBudget =
                budget.getRemainingBalance();

    }
    
    private void validateBudget() {

        if (txtTotalCost.getText().trim().isEmpty()) {

            txtTotalCost.setStyle(null);
            return;
        }

        try {

            long totalCost =
                    Long.parseLong(
                            txtTotalCost.getText().trim());

            if (totalCost <= remainingBudget) {

                txtTotalCost.setStyle(
                        "-fx-border-color: green;" +
                        "-fx-border-width: 2;");

            }
            else {

                txtTotalCost.setStyle(
                        "-fx-border-color: red;" +
                        "-fx-border-width: 2;");

            }

        }
        catch (NumberFormatException ex) {

            txtTotalCost.setStyle(null);

        }
    }
}