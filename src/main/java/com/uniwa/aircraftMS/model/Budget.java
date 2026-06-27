// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.model;

import java.time.LocalDate;

public class Budget {
	private int budgetId;
    private long totalAmount;
    private long remainingBalance;
    private int approvalYear;
    private LocalDate approvalDate;

    public LocalDate getApprovalDate() {
		return approvalDate;
	}

	public void setApprovalDate(LocalDate approvalDate) {
		this.approvalDate = approvalDate;
	}

	public Budget() {}

    public int getBudgetId() { return budgetId; }
    public void setBudgetId(int budgetId) { this.budgetId = budgetId; }

    public long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(long totalAmount) { this.totalAmount = totalAmount; }

    public long getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(long remainingBalance) { this.remainingBalance = remainingBalance; }

    public int getApprovalYear() { return approvalYear; }
    public void setApprovalYear(int approvalYear) { this.approvalYear = approvalYear; }
}
