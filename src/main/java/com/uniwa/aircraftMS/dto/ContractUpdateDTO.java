package com.uniwa.aircraftMS.dto;

public class ContractUpdateDTO {

    private int contractId;
    private int modelId;
    private int quantity;
    private long totalCost;

    public ContractUpdateDTO()
    {
    	
    }
    
    public ContractUpdateDTO(
            int contractId,
            int modelId,
            int quantity,
            long totalCost) {

        this.contractId = contractId;
        this.modelId = modelId;
        this.quantity = quantity;
        this.totalCost = totalCost;
    }
    
    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    public void setModelId(int modelId) {
        this.modelId = modelId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setTotalCost(long totalCost) {
        this.totalCost = totalCost;
    }

    /*public void setStatus(String status) {
        this.status = status;
    }*/

    public int getContractId() {
        return contractId;
    }

    public int getModelId() {
        return modelId;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getTotalCost() {
        return totalCost;
    }
}