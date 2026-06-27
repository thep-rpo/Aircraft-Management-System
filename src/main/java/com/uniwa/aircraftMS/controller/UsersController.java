package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.model.User;
import com.uniwa.aircraftMS.service.UserService;
import com.uniwa.aircraftMS.dao.UserDAO;
import com.uniwa.aircraftMS.utils.AlertWrapper;
import com.uniwa.aircraftMS.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;

public class UsersController {

    private final UserService userService = new UserService(new UserDAO());
    private String currentRoleName;
    private User selectedUser = null;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox adminCheckBox;
    @FXML private ComboBox<String> roleComboBox;
    
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    @FXML
    public void initialize() {
        currentRoleName = SessionManager.getInstance().getRole(); 

        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("roleName"));
        
        if ("Administrator".equals(currentRoleName)) {
            roleComboBox.setVisible(true);
            roleComboBox.setManaged(true);
            roleComboBox.setItems(FXCollections.observableArrayList(
                "Administrator", "Supply Officer", "Fleet Engineer", "Squadron Commander"
            ));
            roleComboBox.getSelectionModel().selectFirst();
        } else {
            roleComboBox.setVisible(false);
            roleComboBox.setManaged(false);
        }

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedUser = newSelection;
                usernameField.setText(selectedUser.getUsername());
                passwordField.clear();
                adminCheckBox.setSelected(selectedUser.isRoleAdmin());
                
                if ("Administrator".equals(currentRoleName)) {
                    roleComboBox.setValue(selectedUser.getRoleName());
                }
                
                addButton.setDisable(true);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });

        loadUsers();
    }

    private void loadUsers() {
        try {
            if ("Administrator".equals(currentRoleName)) {
                usersTable.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
            } else {
                usersTable.setItems(FXCollections.observableArrayList(userService.getUsersByRoleName(currentRoleName)));
            }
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
        newUser.setRoleAdmin(adminCheckBox.isSelected());

        String roleToAssign = "Administrator".equals(currentRoleName) ? roleComboBox.getValue() : currentRoleName;

        try {
            userService.addScopedUser(newUser, roleToAssign);
            AlertWrapper.showSuccess("Επιτυχία", "Ο χρήστης προστέθηκε στο τμήμα: " + roleToAssign);
            loadUsers(); 
            clearFields();
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα", "Το Username υπάρχει ήδη ή απέτυχε η σύνδεση.");
        }
    }

    @FXML
    private void handleUpdateUser() {
        if (selectedUser == null || usernameField.getText().isEmpty()) {
            AlertWrapper.showError("Σφάλμα", "Επιλέξτε χρήστη και συμπληρώστε το Username!");
            return;
        }

        selectedUser.setUsername(usernameField.getText());
        selectedUser.setRoleAdmin(adminCheckBox.isSelected());
        selectedUser.setRoleName("Administrator".equals(currentRoleName) ? roleComboBox.getValue() : currentRoleName);
        
        if (!passwordField.getText().isEmpty()) {
            selectedUser.setPasswordHash(com.uniwa.aircraftMS.utils.PasswordHasher.hashPassword(passwordField.getText()));
        } else {
            selectedUser.setPasswordHash(null);
        }

        try {
            userService.updateUser(selectedUser);
            AlertWrapper.showSuccess("Επιτυχία", "Τα στοιχεία του χρήστη ενημερώθηκαν.");
            loadUsers();
            clearFields();
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα", "Αποτυχία ενημέρωσης χρήστη.");
        }
    }

    @FXML
    private void handleDeleteUser() {
        if (selectedUser == null) return;

        try {
            userService.deleteUser(selectedUser.getUserId());
            AlertWrapper.showSuccess("Επιτυχία", "Ο χρήστης διαγράφηκε επιτυχώς.");
            loadUsers();
            clearFields();
        } catch (SQLException e) {
            AlertWrapper.showError("Σφάλμα", "Δεν ήταν δυνατή η διαγραφή του χρήστη (πιθανώς έχει δεδομένα συσχετισμένα με αυτόν).");
        }
    }

    @FXML
    private void clearFields() {
        selectedUser = null;
        usersTable.getSelectionModel().clearSelection();
        usernameField.clear();
        passwordField.clear();
        adminCheckBox.setSelected(false);
        
        if ("Administrator".equals(currentRoleName)) {
            roleComboBox.getSelectionModel().selectFirst();
        }
        
        addButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }
}