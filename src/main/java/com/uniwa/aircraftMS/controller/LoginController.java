// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.controller;

import java.sql.SQLException;

import com.uniwa.aircraftMS.dao.UserDAO;
import com.uniwa.aircraftMS.service.UserService;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import com.uniwa.aircraftMS.utils.WindowWrapper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private final UserService userService = new UserService(new UserDAO());

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            AlertWrapper.showError("Λάθος Εισαγωγής", "Παρακαλώ συμπληρώστε όλα τα πεδία.");
            return;
        }

        try {
            if (userService.authenticate(username, password)) {
                AlertWrapper.showSuccess("Επιτυχία", "Η σύνδεση πραγματοποιήθηκε επιτυχώς!");
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                WindowWrapper.changeWindow(currentStage, "/com/uniwa/aircraftMS/view/mainMenu.fxml", "Σύστημα Διαχείρισης Πτήσεων & Στόλου");
            } else {
                AlertWrapper.showError("Αποτυχία Σύνδεσης", "Λανθασμένο username ή/και password.");
            }
        } catch (SecurityException e) {
            AlertWrapper.showError("Ασφάλεια", e.getMessage());
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα Βάσης", "Αδυναμία επικοινωνίας με τον διακομιστή.");
            e.printStackTrace();
        }
    }
}