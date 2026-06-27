// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.model;

import java.math.BigDecimal;

public class Aircraft {
	private String serialNumber;
    private int modelId;
    private String status;
    private BigDecimal flightHours;
    private double nextServiceThreshold;

    public Aircraft() {}

    public String getSerialNumber() { return serialNumber; }
    
    public double getNextServiceThreshold() {
		return nextServiceThreshold;
	}

	public void setNextServiceThreshold(double nextServiceThreshold) {
		this.nextServiceThreshold = nextServiceThreshold;
	}

	public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getFlightHours() { return flightHours; }
    public void setFlightHours(BigDecimal flightHours) { this.flightHours = flightHours; }
}
