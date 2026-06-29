package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.service.ContractService;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import com.uniwa.aircraftMS.utils.SessionManager; // Για να ξέρουμε ποιος χρήστης είναι συνδεδεμένος
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import java.math.BigDecimal;

public class ContractsController {

    // FXML Πεδία που αντιστοιχούν στο Scene Builder
    @FXML private TextField txtContractNumber;
    @FXML private TextField txtModelId; // Ιδανικά αυτό θα γίνει ComboBox στο μέλλον
    @FXML private TextField txtQuantity;
    @FXML private TextField txtTotalCost;
    @FXML private DatePicker dpSigningDate;

    private ContractService contractService;

    public void initialize() {
        this.contractService = new ContractService();
    }

    @FXML
    private void handleSaveContract() {
        // 1. Input Validation (Έλεγχος αν υπάρχουν κενά πεδία)
        if (txtContractNumber.getText().trim().isEmpty() || txtQuantity.getText().trim().isEmpty() || 
            txtTotalCost.getText().trim().isEmpty() || dpSigningDate.getValue() == null) {
            
            AlertWrapper.showError("Σφάλμα Εισαγωγής", "Παρακαλώ συμπληρώστε όλα τα υποχρεωτικά πεδία.");
            return;
        }

        try {
            // 2. Μετατροπή των τύπων δεδομένων
            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            BigDecimal totalCost = new BigDecimal(txtTotalCost.getText().trim());
            int modelId = Integer.parseInt(txtModelId.getText().trim());

            // 3. Δημιουργία του αντικειμένου (Μοντέλου)
            Contract newContract = new Contract();
            newContract.setModelId(modelId);
            newContract.setQuantity(quantity);
            newContract.setTotalCost(totalCost);
            newContract.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ");

            // 4. Κλήση της Business Logic
            int userId = SessionManager.getInstance().getUserId();            
            String result = contractService.createNewContract(newContract, userId);

            // 5. Διαχείριση Αποτελέσματος στο UI
            switch (result) {
                case "SUCCESS":
                    AlertWrapper.showSuccess("Επιτυχία", "Η σύμβαση καταχωρήθηκε και το κονδύλι ενημερώθηκε!");
                    clearFields();
                    break;
                case "INSUFFICIENT_FUNDS":
                    // Το περίγραμμα γίνεται κόκκινο όπως ζητάει το SRS (περίπτωση E1)
                    txtTotalCost.setStyle("-fx-border-color: red;");
                    AlertWrapper.showError("Υπέρβαση Προϋπολογισμού", "Το ποσό ξεπερνάει το διαθέσιμο κονδύλι.");
                    break;
                case "DB_ERROR":
                    AlertWrapper.showError("Σφάλμα Συστήματος", "Προέκυψε σφάλμα κατά την αποθήκευση στη βάση.");
                    break;
            }

        } catch (NumberFormatException e) {
            AlertWrapper.showError("Λάθος Μορφή", "Τα πεδία Ποσότητα, Κόστος και Model ID πρέπει να περιέχουν μόνο αριθμούς.");
        }
    }

    private void clearFields() {
        txtContractNumber.clear();
        txtModelId.clear();
        txtQuantity.clear();
        txtTotalCost.clear();
        dpSigningDate.setValue(null);
        txtTotalCost.setStyle(null); // Καθαρισμός του κόκκινου περιγράμματος
    }
}