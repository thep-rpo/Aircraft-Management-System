package com.uniwa.aircraftMS.service;

import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.model.Aircraft;
import java.util.List;

public class AircraftService {
    private final AircraftDAO aircraftDAO = new AircraftDAO();

    public boolean addAircraft(Aircraft a) throws IllegalArgumentException {
        if (a.getSerialNumber() == null || a.getSerialNumber().isEmpty()) {
            throw new IllegalArgumentException("Το Serial Number είναι υποχρεωτικό.");
        }
        return aircraftDAO.insert(a);
    }

    public List<Aircraft> getAllAircrafts() {
        return aircraftDAO.findAll();
    }

    public java.util.Map<String, Integer> getAircraftModelsMap() {
        return aircraftDAO.getAircraftModelsMap();
    }

    public boolean updateAircraft(Aircraft a) {
        return aircraftDAO.update(a);
    }

    public boolean deleteAircraft(String serialNumber) {
        return aircraftDAO.delete(serialNumber);
    }

    public boolean isSerialNumberTaken(String serialNumber) {
        return aircraftDAO.isSerialNumberTaken(serialNumber);
    }
}