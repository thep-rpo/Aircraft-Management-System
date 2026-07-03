package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.utils.AccessManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccessManagerTest {

    @Test
    public void testAdministratorHasAllAccess() {
        assertTrue(AccessManager.hasPermission("Administrator", true, "ANY_RANDOM_PERMISSION"));
        assertTrue(AccessManager.hasPermission("Administrator", false, "MISSION_CRUD"));
    }

    @Test
    public void testUserCrudPermissionRequiresRoleAdmin() {
        assertTrue(AccessManager.hasPermission("Supply Officer", true, "USER_CRUD"));
        assertFalse(AccessManager.hasPermission("Fleet Engineer", false, "USER_CRUD"));
    }

    @Test
    public void testSupplyOfficerPermissions() {
        assertTrue(AccessManager.hasPermission("Supply Officer", false, "CONTRACT_CRUD"));
        assertTrue(AccessManager.hasPermission("Supply Officer", false, "BUDGET_CRUD"));
        assertFalse(AccessManager.hasPermission("Supply Officer", false, "FLIGHT_CRUD"));
    }

    @Test
    public void testSquadronCommanderPermissions() {
        assertTrue(AccessManager.hasPermission("Squadron Commander", false, "MISSION_CRUD"));
        assertFalse(AccessManager.hasPermission("Squadron Commander", false, "MAINTENANCE_CRUD"));
    }

    @Test
    public void testInvalidRoleReturnsFalse() {
        assertFalse(AccessManager.hasPermission("Hacker", false, "MISSION_CRUD"));
    }
}