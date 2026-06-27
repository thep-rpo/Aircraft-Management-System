// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.service;

import com.uniwa.aircraftMS.dao.AircraftModelDAO;

import com.uniwa.aircraftMS.model.AircraftModel;
import java.util.List;

public class AircraftModelService {
    private final AircraftModelDAO modelDAO = new AircraftModelDAO();

    public List<AircraftModel> getAllModels() {
        return modelDAO.findAll();
    }

    public boolean saveModel(AircraftModel m) {
        return modelDAO.insert(m);
    }
}