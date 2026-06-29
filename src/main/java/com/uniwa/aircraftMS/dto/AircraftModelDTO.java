package com.uniwa.aircraftMS.dto;

import com.uniwa.aircraftMS.dto.AircraftModelDTO;

public class AircraftModelDTO {

    private final int modelId;
    private final String manufacturer;
    private final String modelName;

    public AircraftModelDTO(int modelId, String manufacturer, String modelName) {
        this.modelId = modelId;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
    }

    public int getModelId() {
        return modelId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModelName() {
        return modelName;
    }

    /**
     * Το ComboBox εμφανίζει αυτόματα το αποτέλεσμα της toString().
     */
    @Override
    public String toString() {
        return modelName;
    }
}