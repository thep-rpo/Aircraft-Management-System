package com.uniwa.aircraftMS.utils;

import java.util.*;

public class AccessManager {
    // Role -> (Entity_Action)
    private static final Map<String, Set<String>> roles = new HashMap<>();

    static {
        roles.put("ADMINISTRATOR", new HashSet<>(Arrays.asList("AIRCRAFT_CRUD", "FLIGHT_CRUD", "USER_CRUD")));
        
        roles.put("PILOT", new HashSet<>(Arrays.asList("FLIGHT_READ", "AIRCRAFT_READ")));
        
        roles.put("MECHANIC", new HashSet<>(Arrays.asList("AIRCRAFT_READ", "AIRCRAFT_UPDATE")));
        
        roles.put("PLANNER", new HashSet<>(Arrays.asList("FLIGHT_CRUD", "AIRCRAFT_READ")));
    }

    public static boolean hasPermission(String role, String permission) {
        if ("ADMINISTRATOR".equalsIgnoreCase(role)) return true;
        return roles.getOrDefault(role, Collections.emptySet()).contains(permission);
    }
}