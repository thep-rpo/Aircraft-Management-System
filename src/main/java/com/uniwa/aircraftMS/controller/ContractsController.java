package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.service.BudgetService;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.service.ContractService;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import com.uniwa.aircraftMS.dto.ContractDetailsDTO;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import com.uniwa.aircraftMS.utils.SessionManager; // Για να ξέρουμε ποιος χρήστης είναι συνδεδεμένος

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import java.math.BigDecimal;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import javafx.scene.control.Label;
import com.uniwa.aircraftMS.dto.ContractEditDTO;

import java.io.IOException;
import java.io.File;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class ContractsController {

    // FXML Πεδία που αντιστοιχούν στο Scene Builder
	@FXML private ComboBox<String> cmbManufacturer;
	@FXML private ComboBox<AircraftModelDTO> cmbModel;
    @FXML private TextField txtQuantity;
    @FXML private TextField txtTotalCost;
    @FXML private DatePicker dpDeliveryDate;
    @FXML private TextField txtDeliveryQuantity;
    @FXML private TableView<DeliveryScheduleDTO> deliveryTable;
    @FXML private TableColumn<DeliveryScheduleDTO, LocalDate> colDeliveryDate;
    @FXML private TableColumn<DeliveryScheduleDTO, Integer> colDeliveryQuantity;
    @FXML private Label lblRemainingBudget;
    
    @FXML private TableView<ContractTableDTO> contractsTable;
    @FXML private TableColumn<ContractTableDTO, Integer> colContractId;
    @FXML private TableColumn<ContractTableDTO, String> colModel;
    @FXML private TableColumn<ContractTableDTO, Integer> colQuantity;
    @FXML private TableColumn<ContractTableDTO, Long> colTotalCost;
    @FXML private TableColumn<ContractTableDTO, String> colStatus;
    
    private long remainingBudget = 0;
    private ContractService contractService;
    private final ObservableList<DeliveryScheduleDTO> deliveries = FXCollections.observableArrayList();
    private BigDecimal currentCost = BigDecimal.ZERO;
    
    public void initialize() {

        contractService = new ContractService();

        loadManufacturers();

        cmbManufacturer.setOnAction(event -> {

            String manufacturer = cmbManufacturer.getValue();

            if (manufacturer != null) {

                loadModels(manufacturer);

            }

        });
        
        cmbModel.setOnAction(event -> {

            AircraftModelDTO model = cmbModel.getValue();

            if (model != null) {

                currentCost =
                        contractService.getModelUnitCost(
                                model.getModelId());

                recalculateTotalCost();

            }

        });

        txtQuantity.textProperty().addListener((obs, oldVal, newVal) -> recalculateTotalCost());
        
        colDeliveryDate.setCellValueFactory(new PropertyValueFactory<>("deliveryDate"));
        colDeliveryQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        deliveryTable.setItems(deliveries);
        
        loadRemainingBudget();
        
        initializeContractsTable();
        loadContracts();
    }
    
    private void initializeContractsTable() {

        colContractId.setCellValueFactory(new PropertyValueFactory<>("contractId"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("modelName"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colTotalCost.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

    }
    
    private void loadContracts() {

        contractsTable.setItems(

                FXCollections.observableArrayList(

                        contractService.getAllContractsForTable()

                )

        );

    }
    
    private void recalculateTotalCost() {

        if (currentCost.equals(BigDecimal.ZERO)
                || txtQuantity.getText().trim().isEmpty()) {
            return;
        }

        try {

            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            BigDecimal total = currentCost.multiply(BigDecimal.valueOf(quantity));

            txtTotalCost.setText(total.toPlainString());
            validateBudget();
            updateBudgetIndicator();

        } catch (NumberFormatException e) {

            // Ο χρήστης γράφει ακόμα στο πεδίο ποσότητας — αγνοούμε προσωρινά

        }

    }
    
    private void loadManufacturers() {

        cmbManufacturer.setItems(

                FXCollections.observableArrayList(

                        contractService.getAllManufacturers()

                )

        );

    }
    
    private void loadModels(String manufacturer) {

        cmbModel.setItems(

                FXCollections.observableArrayList(

                        contractService.getModelsByManufacturer(manufacturer)

                )

        );

    }

    @FXML
    private void handleSaveContract() {
        // 1. Input Validation (Έλεγχος αν υπάρχουν κενά πεδία)
        if (cmbManufacturer.getValue() == null
                || cmbModel.getValue() == null
                || txtQuantity.getText().trim().isEmpty()
                || txtTotalCost.getText().trim().isEmpty()) {
            
            AlertWrapper.showError("Σφάλμα Εισαγωγής", "Παρακαλώ συμπληρώστε όλα τα υποχρεωτικά πεδία.");
            return;
        }

        try {
            // 2. Μετατροπή των τύπων δεδομένων
            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            BigDecimal totalCost = new BigDecimal(txtTotalCost.getText().trim());
            
            AircraftModelDTO selectedModel = cmbModel.getValue();
            int modelId = selectedModel.getModelId();

            if (deliveries.isEmpty()) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Πρέπει να καταχωρηθεί τουλάχιστον μία προγραμματισμένη παράδοση.");

                return;

            }
            
            // 3. Δημιουργία του αντικειμένου (Μοντέλου)
            Contract newContract = new Contract();
            newContract.setModelId(modelId);
            newContract.setQuantity(quantity);
            newContract.setTotalCost(totalCost);
            newContract.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ");

            // 4. Κλήση της Business Logic
            int userId = SessionManager.getInstance().getUserId();            
            String result = contractService.createNewContract(newContract, deliveries, userId);

            // 5. Διαχείριση Αποτελέσματος στο UI
            switch (result) {
                case "SUCCESS":
                    AlertWrapper.showSuccess("Επιτυχία", "Η σύμβαση καταχωρήθηκε και το κονδύλι ενημερώθηκε!");
                    clearFields();
                    loadRemainingBudget();
                    loadContracts();
                    break;
                case "INSUFFICIENT_FUNDS":
                    // Το περίγραμμα γίνεται κόκκινο όπως ζητάει το SRS (περίπτωση E1)
                    txtTotalCost.setStyle("-fx-border-color: red;");
                    AlertWrapper.showError("Υπέρβαση Προϋπολογισμού", "Το ποσό ξεπερνάει το διαθέσιμο κονδύλι.");
                    break;
                case "DB_ERROR":
                    AlertWrapper.showError("Σφάλμα Συστήματος", "Προέκυψε σφάλμα κατά την αποθήκευση στη βάση.");
                    break;
                case "INVALID_DELIVERY_QUANTITY":
                    AlertWrapper.showError(
                            "Μη έγκυρο χρονοδιάγραμμα",
                            "Το άθροισμα των ποσοτήτων των προγραμματισμένων παραδόσεων πρέπει να είναι ίσο με την ποσότητα της σύμβασης.");
                    break;
            }

        } catch (NumberFormatException e) {
            AlertWrapper.showError("Λάθος Μορφή", "Τα πεδία Ποσότητα και Κόστος πρέπει να περιέχουν μόνο αριθμούς.");
        }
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

            if (dpDeliveryDate.getValue().isBefore(LocalDate.now())) {

                AlertWrapper.showError(
                        "Μη έγκυρη ημερομηνία",
                        "Η ημερομηνία δεν μπορεί να είναι στο παρελθόν.");

                return;
            }

            deliveries.add(

                    new DeliveryScheduleDTO(

                            dpDeliveryDate.getValue(),
                            quantity

                    )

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
    private void handleRemoveDelivery() {

        DeliveryScheduleDTO selected =
                deliveryTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Επιλέξτε μία παράδοση.");

            return;
        }

        deliveries.remove(selected);

    }
    
    private void loadRemainingBudget() {

        Budget budget =
                new BudgetService().getLatestBudget();

        if (budget == null) {

            lblRemainingBudget.setText("Δεν υπάρχει διαθέσιμος προϋπολογισμός");

            return;
        }

        remainingBudget = budget.getRemainingBalance();

        lblRemainingBudget.setText(

                String.format("%,d €",
                        remainingBudget)

        );

        updateBudgetIndicator();

    }
    
    private void updateBudgetIndicator() {

        if (txtTotalCost.getText().isBlank()) {

            lblRemainingBudget.setStyle("-fx-font-weight:bold;");

            return;
        }

        try {

            long contractCost =
                    Long.parseLong(txtTotalCost.getText());

            if (contractCost <= remainingBudget) {

                lblRemainingBudget.setStyle(
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:green;");

            }
            else {

                lblRemainingBudget.setStyle(
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:red;");

            }

        }
        catch (NumberFormatException ex) {

            lblRemainingBudget.setStyle("-fx-font-weight:bold;");

        }

    }
    
    private void validateBudget() {

        Budget budget = new BudgetService().getLatestBudget();

        if (budget == null) {
            txtTotalCost.setStyle(null);
            return;
        }

        try {

            long totalCost = Long.parseLong(txtTotalCost.getText());

            if (totalCost > budget.getRemainingBalance()) {

                txtTotalCost.setStyle(
                        "-fx-border-color:red;" +
                        "-fx-border-width:2;");

            } else {

                txtTotalCost.setStyle(
                        "-fx-border-color:green;" +
                        "-fx-border-width:2;");

            }

        } catch (Exception e) {

            txtTotalCost.setStyle(null);

        }
    }
    
    @FXML
    private void handleViewContract() {

        ContractTableDTO selectedContract =
                contractsTable.getSelectionModel().getSelectedItem();

        if (selectedContract == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Παρακαλώ επιλέξτε μία σύμβαση.");

            return;
        }

        try {

            ContractDetailsDTO contractDetails =
                    contractService.getContractDetails(
                            selectedContract.getContractId());

            if (contractDetails == null) {

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Δεν βρέθηκαν στοιχεία για τη σύμβαση.");

                return;
            }

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    "/com/uniwa/aircraftMS/view/contract_details.fxml"));

            Parent root = loader.load();

            ContractDetailsController controller =
                    loader.getController();

            controller.setContractDetails(contractDetails);

            Stage stage = new Stage();

            stage.setTitle("Προβολή Σύμβασης");

            stage.initModality(Modality.APPLICATION_MODAL);

            stage.setScene(new Scene(root));

            stage.setResizable(false);

            stage.showAndWait();

        }
        catch (Exception ex) {

            ex.printStackTrace();

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Αδυναμία φόρτωσης των στοιχείων της σύμβασης.");
        }
    }
    
    @FXML
    private void handleModifyContract() {

    	ContractTableDTO selectedContract =
                contractsTable.getSelectionModel()
                              .getSelectedItem();

        if (selectedContract == null) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText(
                    "Please select a contract.");

            alert.showAndWait();

            return;
        }
    	
    	if (!selectedContract.getStatus()
    	        .equals("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ")) {

    	    AlertWrapper.showError(
    	            "Μη επιτρεπτή τροποποίηση",
    	            "Μόνο ενεργές συμβάσεις μπορούν να τροποποιηθούν.");

    	    return;
    	}
    	
    	if (contractService.hasDeliveredAircrafts(
    	        selectedContract.getContractId())) {

    	    AlertWrapper.showError(
    	            "Μη επιτρεπτή τροποποίηση",
    	            "Η τροποποίηση δεν επιτρέπεται επειδή έχει πραγματοποιηθεί τουλάχιστον μία παράδοση.");

    	    return;
    	}
        
        if (contractService.contractHasDeliveries(
                selectedContract.getContractId())) {

            AlertWrapper.showError(
                    "Μη επιτρεπτή τροποποίηση",
                    "Η σύμβαση δεν μπορεί να τροποποιηθεί γιατί έχουν ήδη καταχωρηθεί παραδόσεις.");

            return;
        }

        try {

            ContractEditDTO contract =
                    contractService.getContractForEdit(
                            selectedContract.getContractId());

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    "/com/uniwa/aircraftMS/view/modify_contract.fxml"));

            Parent root = loader.load();

            ModifyContractController controller =
                    loader.getController();

            controller.setContractData(contract);

            Stage stage = new Stage();

            stage.setTitle(
                    "Modify Contract #" +
                    contract.getContractId());

            stage.setScene(
                    new Scene(root));

            stage.showAndWait();

            loadContracts();

        }
        catch (Exception ex) {

            ex.printStackTrace();

            Alert alert =
                    new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Error");

            alert.setHeaderText(null);

            alert.setContentText(
                    "Unable to open contract.");

            alert.showAndWait();
        }
    }
    
    @FXML
    private void handleDeliverContract() {

    	ContractTableDTO selected =
    	        contractsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Επιλέξτε μία σύμβαση.");

            return;
        }

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    "/com/uniwa/aircraftMS/view/deliveryDialog.fxml"));

            Parent root = loader.load();

            DeliveryDialogController controller =
                    loader.getController();

            controller.setContractId(selected.getContractId());

            Stage stage = new Stage();

            stage.setTitle("Καταχώρηση Παράδοσης");

            stage.setScene(new Scene(root));

            stage.showAndWait();

        }

        catch (IOException e) {

            e.printStackTrace();

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Αδυναμία φόρτωσης του παραθύρου.");

        }

    }
    
    private void clearFields() {
    	cmbManufacturer.getSelectionModel().clearSelection();
    	cmbModel.getItems().clear();
    	cmbModel.getSelectionModel().clearSelection();
    	
        txtQuantity.clear();
        txtTotalCost.clear();
        txtTotalCost.setStyle(""); // Καθαρισμός του κόκκινου περιγράμματος
        
        deliveries.clear();
        dpDeliveryDate.setValue(null);
        txtDeliveryQuantity.clear();
        
        lblRemainingBudget.setStyle("-fx-font-weight:bold;");
    }
    
    @FXML
    private void handleCancelContract() {
        ContractTableDTO selected = contractsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            AlertWrapper.showError("Σφάλμα", "Παρακαλώ επιλέξτε μία σύμβαση προς ακύρωση.");
            return;
        }

        String currentStatus = selected.getStatus();

        // Έλεγχος εξαίρεσης Use Case (Other 2: Δεν επιτρέπεται αν έχει ΠΑΡΑΔΟΘΗΚΕ)
        if ("ΠΑΡΑΔΟΘΗΚΕ".equals(currentStatus)) {
            AlertWrapper.showError("Σφάλμα", "Δεν επιτρέπεται η ακύρωση της σύμβασης όταν βρίσκεται στην κατάσταση 'ΠΑΡΑΔΟΘΗΚΕ'.");
            return;
        }

        if ("ΑΚΥΡΩΜΕΝΗ".equals(currentStatus)) {
            AlertWrapper.showError("Πληροφορία", "Η συγκεκριμένη σύμβαση είναι ήδη ακυρωμένη.");
            return;
        }

        if ("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ".equals(currentStatus)) {
            
            // ΦΑΣΗ 1: Μήνυμα επιβεβαίωσης "Ναι ή Όχι"
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Ακύρωση Σύμβασης");
            confirm.setHeaderText("Μήνυμα προειδοποίησης");
            confirm.setContentText("Θέλετε σίγουρα να ακυρώσετε την σύμβαση;");
            
            ButtonType btnYes = new ButtonType("Ναι");
            ButtonType btnNo = new ButtonType("Όχι");
            confirm.getButtonTypes().setAll(btnYes, btnNo);

            confirm.showAndWait().ifPresent(response -> {
                if (response == btnYes) {
                    String result = contractService.startContractCancellation(selected.getContractId());
                    if ("SUCCESS".equals(result)) {
                        AlertWrapper.showSuccess("Επιτυχία", "Έναρξη διαδικασίας ακύρωσης της σύμβασης.");
                        loadContracts(); // Ανανέωση του TableView
                    } else {
                        AlertWrapper.showError("Σφάλμα", "Η διαδικασία απέτυχε (" + result + ").");
                    }
                }
            });

        } else if ("ΥΠΟ ΔΙΑΠΡΑΓΜΑΤΕΥΣΗ (ΑΚΥΡΩΣΗ)".equals(currentStatus)) {
            // ΦΑΣΗ 2: Εμφάνιση της δυναμικής φόρμας
            showFinalizeCancellationDialog(selected.getContractId());
        }
    }

    // Φόρμα ακύρωσης φτιαγμένη εξ ολοκλήρου με κώδικα (Programmatic UI)
    private void showFinalizeCancellationDialog(int contractId) {
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Φόρμα Ακύρωσης Σύμβασης");
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        VBox vbox = new VBox(15);
        vbox.setPadding(new javafx.geometry.Insets(20));
        vbox.setStyle("-fx-font-size: 14px;");

        // Πεδίο 1: Ημερομηνία έναρξης (συμπληρώνεται αυτόματα από το σύστημα)
        Label lblDate = new Label("Ημερομηνία: " + LocalDate.now().toString());
        
        // Πεδίο 2: Τελικό Ποσό Διευθέτησης
        Label lblAmount = new Label("Τελικό Ποσό Διευθέτησης (€):");
        TextField txtAmount = new TextField();
        txtAmount.setPromptText("Εισάγετε το ποσό επιστροφής");

        // Πεδίο 3: Επισύναψη εγγράφου συμφωνίας διαπραγματεύσεων (μορφή pdf)
        Label lblPdf = new Label("Έγγραφο Συμφωνίας (PDF):");
        Button btnSelectPdf = new Button("Επιλογή Αρχείου...");
        Label lblSelectedFile = new Label("Δεν έχει επιλεγεί αρχείο.");
        lblSelectedFile.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");
        
        final File[] selectedPdf = {null};
        
        btnSelectPdf.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Επιλογή Εγγράφου Διαπραγμάτευσης");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            File file = fileChooser.showOpenDialog(dialogStage);
            
            if (file != null) {
                selectedPdf[0] = file;
                lblSelectedFile.setText(file.getName());
            }
        });

        // Κουμπί υποβολής της φόρμας
        Button btnSubmit = new Button("Οριστική Ακύρωση");
        btnSubmit.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white; -fx-font-weight: bold;");
        
        btnSubmit.setOnAction(e -> {
            if (txtAmount.getText().trim().isEmpty() || selectedPdf[0] == null) {
                AlertWrapper.showError("Σφάλμα συμπλήρωσης", "Παρακαλώ συμπληρώστε το ποσό και επισυνάψτε το PDF συμφωνίας.");
                return;
            }
            try {
                long amount = Long.parseLong(txtAmount.getText().trim());
                if (amount < 0) throw new NumberFormatException();

                // Εδώ, εναλλακτικά, θα μπορούσες να γράψεις κώδικα για να αποθηκεύσεις (upload) το PDF 
                // σε έναν φάκελο του συστήματος, π.χ. στο /uploads/contracts/

                int userId = SessionManager.getInstance().getUserId();
                String result = contractService.finalizeContractCancellation(contractId, amount, userId);
                
                if ("SUCCESS".equals(result)) {
                    AlertWrapper.showSuccess("Επιτυχία", "Η σύμβαση ακυρώθηκε οριστικά (ΑΚΥΡΩΜΕΝΗ) και το κονδύλι ενημερώθηκε.");
                    dialogStage.close();
                    loadContracts();
                    loadRemainingBudget();
                } else {
                    AlertWrapper.showError("Σφάλμα", "Η οριστική ακύρωση απέτυχε (" + result + ").");
                }

            } catch (NumberFormatException ex) {
                AlertWrapper.showError("Λάθος Μορφή", "Το ποσό διευθέτησης πρέπει να είναι ένας θετικός ακέραιος αριθμός.");
            }
        });

        vbox.getChildren().addAll(lblDate, lblAmount, txtAmount, lblPdf, btnSelectPdf, lblSelectedFile, btnSubmit);
        Scene scene = new Scene(vbox, 400, 380);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }
}