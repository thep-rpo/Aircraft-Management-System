package com.uniwa.aircraftMS.controller;

import java.time.LocalDate;

import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.service.BudgetService;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import com.uniwa.aircraftMS.utils.AccessManager;
import com.uniwa.aircraftMS.utils.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class BudgetController {
	
    @FXML
    private TextField txtApprovalYear;

    @FXML
    private TextField txtTotalAmount;

    @FXML
    private TableView<Budget> budgetTable;

    @FXML
    private TableColumn<Budget, Integer> colYear;

    @FXML
    private TableColumn<Budget, Long> colTotalAmount;

    @FXML
    private TableColumn<Budget, Long> colRemainingBalance;

    @FXML
    private TableColumn<Budget, LocalDate> colApprovalDate;

    private BudgetService budgetService;

    @FXML
    public void initialize() {
    	
    	SessionManager session = SessionManager.getInstance();

    	if (!AccessManager.hasPermission(
    	        session.getRole(),
    	        session.isRoleAdmin(),
    	        "BUDGET_CRUD")) {

    	    AlertWrapper.showError(
    	            "Μη εξουσιοδοτημένη πρόσβαση",
    	            "Δεν έχετε δικαίωμα πρόσβασης στη διαχείριση προϋπολογισμού.");

    	    return;
    	}

        budgetService = new BudgetService();

        colYear.setCellValueFactory(
                new PropertyValueFactory<>("approvalYear"));

        colTotalAmount.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount"));

        colRemainingBalance.setCellValueFactory(
                new PropertyValueFactory<>("remainingBalance"));

        colApprovalDate.setCellValueFactory(
                new PropertyValueFactory<>("approvalDate"));

        loadBudgets();
    }

    @FXML
    private void handleSaveBudget() {

        if (txtApprovalYear.getText().isBlank()
                || txtTotalAmount.getText().isBlank()) {

            AlertWrapper.showError(
                    "Σφάλμα",
                    "Συμπληρώστε όλα τα υποχρεωτικά πεδία.");

            return;
        }

        try {

            Budget budget = new Budget();

            budget.setApprovalYear(
                    Integer.parseInt(txtApprovalYear.getText()));

            budget.setTotalAmount(
                    Long.parseLong(txtTotalAmount.getText()));

            String result = budgetService.saveBudget(budget);

            switch (result) {

            case "SUCCESS":

                AlertWrapper.showSuccess(
                        "Επιτυχία",
                        "Ο προϋπολογισμός καταχωρήθηκε.");

                clearFields();

                loadBudgets();

                break;

            case "INVALID_AMOUNT":

                AlertWrapper.showError(
                        "Μη έγκυρο ποσό",
                        "Το ποσό πρέπει να είναι μεγαλύτερο από το μηδέν.");

                break;

            case "INVALID_YEAR":

                AlertWrapper.showError(
                        "Μη έγκυρο έτος",
                        "Το οικονομικό έτος δεν είναι έγκυρο.");

                break;

            case "YEAR_ALREADY_EXISTS":

                AlertWrapper.showError(
                        "Υπάρχει ήδη",
                        "Υπάρχει ήδη προϋπολογισμός για το συγκεκριμένο έτος.");

                break;

            default:

                AlertWrapper.showError(
                        "Σφάλμα",
                        "Παρουσιάστηκε σφάλμα κατά την αποθήκευση.");

            }

        }
        catch (NumberFormatException e) {

            AlertWrapper.showError(
                    "Λάθος μορφή",
                    "Το έτος και το ποσό πρέπει να είναι αριθμοί.");

        }

    }

    private void loadBudgets() {

        budgetTable.setItems(

                FXCollections.observableArrayList(

                        budgetService.getAllBudgets()

                )

        );

    }

    private void clearFields() {

        txtApprovalYear.clear();

        txtTotalAmount.clear();
    }

}