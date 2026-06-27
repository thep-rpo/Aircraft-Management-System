package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.User;
import com.uniwa.aircraftMS.service.UserService;
import com.uniwa.aircraftMS.dao.UserDAO;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;

public class UsersController {

    private final UserService userService = new UserService(new UserDAO());

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField roleIdField;
    @FXML private CheckBox adminCheckBox;

    @FXML
    public void initialize() {
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("roleName"));
        loadUsers();
    }

    private void loadUsers() {
        try {
            usersTable.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα", "Αδυναμία φόρτωσης χρηστών.");
        }
    }

    @FXML
    private void handleAddUser() {
        if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
            AlertWrapper.showError("Σφάλμα", "Συμπληρώστε όλα τα πεδία!");
            return;
        }

        User newUser = new User();
        newUser.setUsername(usernameField.getText());
        newUser.setPasswordHash(com.uniwa.aircraftMS.utils.PasswordHasher.hashPassword(passwordField.getText()));
        newUser.setRoleId(Integer.parseInt(roleIdField.getText()));
        newUser.setRoleAdmin(adminCheckBox.isSelected());

        try {
            userService.addUser(newUser);
            AlertWrapper.showSuccess("Επιτυχία", "Ο χρήστης προστέθηκε.");
            loadUsers();
            usernameField.clear();
            passwordField.clear();
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα", "Αδυναμία αποθήκευσης στη βάση.");
        }
    }
}