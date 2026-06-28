package com.uniwa.aircraftMS.model;

import java.time.LocalDate;

public class Mission {
    private int id; // Για το Mission_ID της βάσης
    private String type;
    private LocalDate missionDate;
    private int durationHours;
    private int modelId;
    private int quantity;
    private String status;
    private String modelName;
    private int assignedCount;

    public Mission() {
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public LocalDate getMissionDate() { return missionDate; }
    public int getDurationHours() { return durationHours; }
    public int getModelId() { return modelId; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getModelName() { return modelName; }		//for seeing missions +history
    public int getAssignedCount() { return assignedCount; }	//for seeing missions +history
    
    
    public void setId(int id) { this.id = id; }
    public void setType(String type) { this.type = type; }
    public void setMissionDate(LocalDate missionDate) { this.missionDate = missionDate; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public void setModelId(int modelId) { this.modelId = modelId; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setStatus(String status) { this.status = status; }
    public void setModelName(String modelName) { this.modelName = modelName; } 				//for seeing missions +history
    public void setAssignedCount(int assignedCount) { this.assignedCount = assignedCount; }	//for seeing missions +history
}