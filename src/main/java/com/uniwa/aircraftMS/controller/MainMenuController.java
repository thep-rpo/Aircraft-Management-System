package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.utils.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class MainMenuController {

    @FXML private StackPane contentArea;
    @FXML private MenuBar menuBar;
    @FXML private Label lblStatus;

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();

        if (!session.isLoggedIn()) {
            Platform.runLater(this::returnToLogin);
            return;
        }

        String role = session.getRole();
        
        menuBar.getMenus().clear();

        if (AccessManager.hasPermission(role, "AIRCRAFT_READ") || AccessManager.hasPermission(role, "AIRCRAFT_CRUD")) {
            Menu m = new Menu("Αεροσκάφη");
            MenuItem list = new MenuItem("Λίστα Στόλου");
            list.setOnAction(e -> loadView("aircrafts.fxml"));
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }

        if (AccessManager.hasPermission(role, "FLIGHT_READ") || AccessManager.hasPermission(role, "FLIGHT_CRUD")) {
            Menu m = new Menu("Πτήσεις");
            MenuItem list = new MenuItem("Διαχείριση Πτήσεων");
            list.setOnAction(e -> loadView("flights.fxml"));
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }
        
        if (AccessManager.hasPermission(role, "USER_CRUD")) {
            Menu m = new Menu("Διαχείριση");
            MenuItem list = new MenuItem("Χρήστες");
            list.setOnAction(e -> loadView("users.fxml"));
            m.getItems().add(list);
            menuBar.getMenus().add(m);
        }
        
        Menu mAccount = new Menu("Λογαριασμός");
        MenuItem mLogout = new MenuItem("Αποσύνδεση");
        mLogout.setOnAction(this::handleLogout);
        mAccount.getItems().add(mLogout);
        menuBar.getMenus().add(mAccount);

        lblStatus.setText("Συνδεδεμένος ως: " + session.getUsername());
    }

    private void loadView(String fxmlFileName) {
        try {
            URL fileUrl = getClass().getResource("/com/uniwa/aircraftMS/view/" + fxmlFileName);
            Parent root = FXMLLoader.load(fileUrl);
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
            URL fileUrl = getClass().getResource("/com/uniwa/aircraftMS/view/login.fxml"); 
            Parent root = FXMLLoader.load(fileUrl);
            Stage stage = (Stage) menuBar.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}