// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.model;

import java.time.LocalDate;

public class Contract {
	private int contractId;
    private int modelId;
    private int quantity;
    private long totalCost;
    private LocalDate deliveryDate;
    private String status;
    private long settlementAmount;
    private java.time.LocalDate cancellationDate;
    private String cancellationDoc;

    public Contract() {}

    public java.time.LocalDate getCancellationDate() {
		return cancellationDate;
	}

	public void setCancellationDate(java.time.LocalDate cancellationDate) {
		this.cancellationDate = cancellationDate;
	}

	public String getCancellationDoc() {
		return cancellationDoc;
	}

	public void setCancellationDoc(String cancellationDoc) {
		this.cancellationDoc = cancellationDoc;
	}

	public int getContractId() { return contractId; }
    public void setContractId(int contractId) { this.contractId = contractId; }

    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getTotalCost() { return totalCost; }
    public void setTotalCost(long totalCost) { this.totalCost = totalCost; }

    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getSettlementAmount() { return settlementAmount; }
    public void setSettlementAmount(long settlementAmount) { this.settlementAmount = settlementAmount; }
}
