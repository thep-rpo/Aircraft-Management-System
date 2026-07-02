package com.uniwa.aircraftMS.controller;

import com.uniwa.aircraftMS.dto.ContractDetailsDTO;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Label;

public class ContractDetailsController {

	@FXML
	private Label lblContractId;

	@FXML
	private Label lblManufacturer;

	@FXML
	private Label lblModelName;

	@FXML
	private Label lblQuantity;

	@FXML
	private Label lblTotalCost;

	@FXML
	private Label lblStatus;

    /**
     * Γεμίζει τη φόρμα με τα στοιχεία της σύμβασης.
     */
	public void setContractDetails(ContractDetailsDTO contract) {

	    lblContractId.setText(
	            String.valueOf(contract.getContractId()));

	    lblManufacturer.setText(
	            contract.getManufacturer());

	    lblModelName.setText(
	            contract.getModelName());

	    lblQuantity.setText(
	            String.valueOf(contract.getQuantity()));

	    lblTotalCost.setText(
	            String.format("%,d €",
	                    contract.getTotalCost()));

	    lblStatus.setText(
	            contract.getStatus());
	}

    @FXML
    private void handleClose() {

        Stage stage =
                (Stage) lblContractId
                        .getScene()
                        .getWindow();

        stage.close();
    }
}