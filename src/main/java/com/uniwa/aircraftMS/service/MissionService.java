package com.uniwa.aircraftMS.service;

//import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.dao.MissionDAO;
import com.uniwa.aircraftMS.model.Mission;
import java.time.LocalDate;
import java.util.List;

public class MissionService {
    //private final AircraftDAO aircraftDAO = new AircraftDAO();
    private final MissionDAO missionDAO = new MissionDAO();

    public void scheduleMission(String type, LocalDate date, Integer durationHours, Integer modelId, Integer quantity) throws Exception {
        // Validation Rule: Empty fields or invalid dates -> "Invalid Data Format"
        if (type == null || type.trim().isEmpty() ||
            date == null || durationHours == null || durationHours <= 0 ||
            modelId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid Data Format");
        }

        // --- CHECK REMOVED --- 
        // We no longer verify if availableAircraft is less than the requested quantity.
        /* int availableAircraft = aircraftDAO.getAvailableCountByModel(modelId);
        if (availableAircraft < quantity) {
            throw new IllegalStateException("Insufficient Aircraft Available");
        }
        */

        // Mapping to model
        Mission mission = new Mission();
        mission.setType(type);
        mission.setMissionDate(date);
        mission.setDurationHours(durationHours);
        mission.setModelId(modelId);
        mission.setQuantity(quantity);
        mission.setStatus("Scheduled"); // Rule: Save to missions table with Status = 'Scheduled'

        // Save to DB
        boolean success = missionDAO.insert(mission);
        if (!success) {
            throw new Exception("A database error occurred while saving the mission.");
        }
    }
    
    // --- ΝΕΑ ΜΕΘΟΔΟΣ ΓΙΑ ΤΗ ΔΕΣΜΕΥΣΗ ΑΕΡΟΣΚΑΦΩΝ (UC-AM-1A-2) ---
    public void reserveAircraftForMission(Integer missionId, List<String> selectedSerialNumbers) throws Exception {
        // Validation Rule: Έλεγχος για κενά δεδομένα -> "Invalid Data Format"
        if (missionId == null || missionId <= 0 || selectedSerialNumbers == null || selectedSerialNumbers.isEmpty()) {
            throw new IllegalArgumentException("Invalid Data Format");
        }

        // Κλήση του DAO για την εκτέλεση του Transaction
        boolean success = missionDAO.assignAircraftsToMission(missionId, selectedSerialNumbers);
        
        // Exception Rule: "Database Connection Lost"
        if (!success) {
            throw new Exception("Database Connection Lost");
        }
    }
    
    public List<Mission> getMissionsRequiringAircraft() { //GETTING INCOMPLETE MISSIONS NOT ALL OF THEM
        return missionDAO.getIncompleteMissions();
    }
    // --- ΠΡΟΣΘΗΚΗ: Μέθοδος για λήψη του πλήθους των ήδη δεσμευμένων αεροσκαφών ---
    public int getAssignedAircraftCount(Integer missionId) {
        if (missionId == null || missionId <= 0) {
            return 0;
        }
        return missionDAO.getAssignedAircraftCount(missionId);
    }
    
    // --- ΠΡΟΣΘΗΚΕΣ ΓΙΑ ΑΠΟΔΕΣΜΕΥΣΗ ---
    
    public List<Mission> getMissionsForDisengagement() {
        return missionDAO.getMissionsForDisengagement();
    }

    public List<String> getAssignedAircraftForMission(Integer missionId) {
        if (missionId == null || missionId <= 0) return new java.util.ArrayList<>();
        return missionDAO.getAssignedAircraft(missionId);
    }

    public void disengageAircraftFromMission(Integer missionId, List<String> selectedSerialNumbers) throws Exception {
        if (missionId == null || missionId <= 0 || selectedSerialNumbers == null || selectedSerialNumbers.isEmpty()) {
            throw new IllegalArgumentException("Invalid Data Format");
        }

        // We don't need to check dates here because the DAO getMissionsForDisengagement() 
        // already ensures we only load valid future missions into the combobox.
        
        boolean success = missionDAO.disengageAircraftsFromMission(missionId, selectedSerialNumbers);
        if (!success) {
            throw new Exception("Database error during disengagement.");
        }
    }
    
    // --- ΠΡΟΣΘΗΚΕΣ ΓΙΑ ΤΡΟΠΟΠΟΙΗΣΗ / ΑΚΥΡΩΣΗ ---
    
    public void modifyMission(Mission mission) throws Exception {
        if (mission == null || mission.getId() <= 0) {
            throw new IllegalArgumentException("Invalid Mission ID");
        }
        if (mission.getType() == null || mission.getType().trim().isEmpty() ||
            mission.getMissionDate() == null || mission.getDurationHours() <= 0) {
            throw new IllegalArgumentException("Invalid Data Format. Ensure all fields are filled properly.");
        }

        boolean success = missionDAO.update(mission);
        if (!success) {
            throw new Exception("Database error occurred while updating the mission.");
        }
    }

    public void cancelMission(Integer missionId) throws Exception {
        if (missionId == null || missionId <= 0) {
            throw new IllegalArgumentException("Invalid Mission ID");
        }

        boolean success = missionDAO.cancelMission(missionId);
        if (!success) {
            throw new Exception("Database error occurred while canceling the mission.");
        }
    }
    
    // --- ΠΡΟΣΘΗΚΗ: Λήψη ΟΛΩΝ των προγραμματισμένων αποστολών ---
    public List<Mission> getAllScheduledMissions() {
        return missionDAO.getScheduledMissions();
    }
    
    // --- ΠΡΟΣΘΗΚΕΣ ΓΙΑ ΠΡΟΒΟΛΗ ΠΤΗΣΕΩΝ / ΙΣΤΟΡΙΚΟΥ ---

    public List<String> getAvailableAircraftModels() {
        return missionDAO.getAircraftModelNames();
    }

    public List<Mission> searchMissions(String category, LocalDate from, LocalDate to, 
                                        Integer missionId, String missionType, String serialNumber, 
                                        String modelName, Integer numAircraft) {
        return missionDAO.searchMissions(category, from, to, missionId, missionType, serialNumber, modelName, numAircraft);
    }

    public void activateMission(Integer missionId) throws Exception {
        if (missionId == null || missionId <= 0) throw new IllegalArgumentException("Invalid Mission ID");
        boolean success = missionDAO.updateMissionStatus(missionId, "Active");
        if (!success) throw new Exception("Database Error during Activation.");
    }

    public void concludeMission(Integer missionId) throws Exception {
        if (missionId == null || missionId <= 0) throw new IllegalArgumentException("Invalid Mission ID");
        
        // 1. Change status to 'Concluded'
        boolean success = missionDAO.updateMissionStatus(missionId, "Concluded");
        if (!success) throw new Exception("Database Error during Conclusion.");
        
        // 2. Release aircraft back to Flight Ready status
        missionDAO.releaseAircraftForConcludedMission(missionId);
    }
    
    // --- NEW: Validates aircraft status before activation ---
    public boolean validateAndCleanMissionAircraft(int missionId) {
        return missionDAO.removeNonReadyAircraftFromMission(missionId);
    }
    
}