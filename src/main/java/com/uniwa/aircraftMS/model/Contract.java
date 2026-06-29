package com.uniwa.aircraftMS.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Contract {
	private int contractId;
    private int modelId;
    private int quantity;
    private long totalCost;
    private String status;
    private long settlementAmount;
    private LocalDate cancellationDate;
    private String cancellationDoc;

    public Contract() {}

    public LocalDate getCancellationDate() {
		return cancellationDate;
	}

	public void setCancellationDate(LocalDate cancellationDate) {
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

    // Overload ώστε να δουλεύει το newContract.setTotalCost(BigDecimal) από τον
    // ContractsController χωρίς να σπάσει ο υπάρχων κώδικας που καλεί τη long εκδοχή.
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost.longValue(); }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getSettlementAmount() { return settlementAmount; }
    public void setSettlementAmount(long settlementAmount) { this.settlementAmount = settlementAmount; }
}