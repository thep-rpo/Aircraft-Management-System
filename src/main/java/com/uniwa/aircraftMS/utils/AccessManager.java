// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.utils;

public class AccessManager {

    public static boolean hasPermission(String role, boolean isRoleAdmin, String permission) {
        
        if ("Administrator".equals(role)) {
            return true;
        }

        if ("USER_CRUD".equals(permission)) {
            return isRoleAdmin;
        }

        switch (role) {
            case "Supply Officer":
                return permission.equals("CONTRACT_CRUD") || permission.equals("BUDGET_CRUD");
            
            case "Fleet Engineer":
                return permission.equals("AIRCRAFT_CRUD") || permission.equals("MAINTENANCE_CRUD");
            
            case "Squadron Commander":
                return permission.equals("FLIGHT_CRUD") || permission.equals("MISSION_CRUD");
                
            default:
                return false;
        }
    }
}