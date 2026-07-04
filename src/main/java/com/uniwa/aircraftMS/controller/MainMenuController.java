package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.utils.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainMenuController {

    @FXML private StackPane contentArea;
    @FXML private MenuBar menuBar;
    @FXML private Label lblStatus;
    
    @FXML private HBox titleBar;

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            if (titleBar != null && titleBar.getScene() != null) {
                Stage stage = (Stage) titleBar.getScene().getWindow();
                UiUtils.makeDraggable(stage, titleBar);
                stage.setResizable(true);
                stage.setWidth(1600.0);
                stage.setHeight(900.0);
                stage.centerOnScreen();
                stage.setResizable(true);
            }
        });

        SessionManager session = SessionManager.getInstance();

        if (!session.isLoggedIn()) {
            Platform.runLater(this::returnToLogin);
            return;
        }

        String role = session.getRole();
        boolean isRoleAdmin = session.isRoleAdmin(); 
        
        menuBar.getMenus().clear();

        if (AccessManager.hasPermission(role, isRoleAdmin, "AIRCRAFT_CRUD")) {
            Menu m = new Menu("Στόλος");
            MenuItem list = new MenuItem("Διαχείριση Αεροσκαφών");
            list.setOnAction(e -> loadView("aircrafts.fxml"));
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }

        if (AccessManager.hasPermission(role, isRoleAdmin, "CONTRACT_CRUD")) {

            Menu m = new Menu("Προμήθειες");

            MenuItem contracts = new MenuItem("Διαχείριση Συμβάσεων");
            contracts.setOnAction(e -> loadView("contracts.fxml"));

            m.getItems().add(contracts);

            if (AccessManager.hasPermission(role, isRoleAdmin, "BUDGET_CRUD")) {

                MenuItem budget = new MenuItem("Διαχείριση Προϋπολογισμού");

                budget.setOnAction(e -> loadView("budget.fxml"));

                m.getItems().add(budget);
            }

            menuBar.getMenus().add(m);
        }

        if (AccessManager.hasPermission(role, isRoleAdmin, "MISSION_CRUD")) {
            Menu m = new Menu("Αποστολές");
            MenuItem list = new MenuItem("Διαχείριση Αποστολών");
            list.setOnAction(e -> loadView("flights.fxml"));
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }
        
        if (AccessManager.hasPermission(role, isRoleAdmin, "USER_CRUD")) {
            Menu m = new Menu("Διαχείριση");
            MenuItem list = new MenuItem("Χρήστες Συστήματος");
            list.setOnAction(e -> loadView("users.fxml")); 
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }
        
        Menu mAccount = new Menu("Λογαριασμός");
        MenuItem mLogout = new MenuItem("Αποσύνδεση");
        mLogout.setOnAction(this::handleLogout);
        mAccount.getItems().add(mLogout);
        menuBar.getMenus().add(mAccount);

        lblStatus.setText("Συνδεδεμένος ως: " + session.getUsername() + " (" + role + (isRoleAdmin ? " Admin" : "") + ")");
    }

    private void loadView(String fxmlFileName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/" + fxmlFileName));
            Parent root = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        SessionManager.getInstance().cleanSession();
        returnToLogin();
    }

    private void returnToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/uniwa/aircraftMS/view/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) menuBar.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Σύστημα Διαχείρισης - Σύνδεση");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClose() {
        Platform.exit();
        System.exit(0);
    }

    @FXML
    private void handleMinimize() {
        Stage stage = (Stage) titleBar.getScene().getWindow();
        stage.setIconified(true);
    }
}