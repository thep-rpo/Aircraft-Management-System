package com.uniwa.aircraftMS.dto;

public class ContractDetailsDTO {

    private int contractId;
    private String manufacturer;
    private String modelName;
    private int quantity;
    private long totalCost;
    private String status;

    public ContractDetailsDTO(
            int contractId,
            String manufacturer,
            String modelName,
            int quantity,
            long totalCost,
            String status) {

        this.contractId = contractId;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.status = status;
    }

    public int getContractId() {
        return contractId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModelName() {
        return modelName;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getTotalCost() {
        return totalCost;
    }

    public String getStatus() {
        return status;
    }
}