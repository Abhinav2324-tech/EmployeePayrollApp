/*
 * Checks database-backed service behavior, assigned IDs, and missing employee handling.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.exception.EmployeePayrollException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeePayrollServiceTest {

    @Autowired
    private EmployeePayrollService service;

    private EmployeePayrollDTO request(String name) {
        // Create a payroll request with known input values.
        var request = new EmployeePayrollDTO();
        request.setName(name);
        request.setSalary(41000);
        return request;
    }

    @Test
    void generatesDistinctIds() throws Exception {
        // Exercise generates distinct IDs and check the expected outcome.
        var first = service.createEmployeePayrollData(request("Mira"));
        var second = service.createEmployeePayrollData(request("Ravi"));
        assertNotEquals(first.getEmployeeId(), second.getEmployeeId());
    }

    @Test
    void preservesAnIdWhenUpdating() throws Exception {
        // Check that the code preserves an ID when updating.
        var original = service.createEmployeePayrollData(request("Mira"));
        var edited = service.updateEmployeePayrollData(original.getEmployeeId(), request("Nila"));
        assertEquals(original.getEmployeeId(), edited.getEmployeeId());
        assertEquals("Nila", service.getEmployeePayrollDataById(edited.getEmployeeId()).getName());
    }

    @Test
    void removesTheRequestedEntryOnly() throws Exception {
        // Exercise removes the requested entry only and check the expected outcome.
        var first = service.createEmployeePayrollData(request("Mira"));
        var second = service.createEmployeePayrollData(request("Ravi"));
        service.deleteEmployeePayrollData(first.getEmployeeId());
        assertEquals(java.util.List.of(second), service.getEmployeePayrollData());
    }

    @Test
    void reportsTheUnknownEmployeeId() throws Exception {
        // The service reports which requested ID could not be found.
        var error = assertThrows(EmployeePayrollException.class, () -> service.getEmployeePayrollDataById(999));
        assertEquals(999, error.getEmployeeId());
    }

    @Test
    void returnsASnapshotOfTheRecords() throws Exception {
        // Check that the code returns a snapshot of the records.
        var snapshot = service.getEmployeePayrollData();
        service.createEmployeePayrollData(request("Mira"));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.getEmployeePayrollData().size());
    }

    @Test
    void listsRecordsInAscendingIdOrder() {
        // Return records in their original creation order even when names sort differently.
        var first = service.createEmployeePayrollData(request("Ravi"));
        var second = service.createEmployeePayrollData(request("Mira"));
        assertEquals(java.util.List.of(first, second), service.getEmployeePayrollData());
    }

    @Test
    void rejectsAnUpdateForAnUnknownEmployee() {
        // A missing update target must never create a new database row.
        var error = assertThrows(EmployeePayrollException.class,
                () -> service.updateEmployeePayrollData(999, request("Mira")));
        assertEquals(999, error.getEmployeeId());
        assertTrue(service.getEmployeePayrollData().isEmpty());
    }

    @Test
    void rejectsDeletionOfAnUnknownEmployee() {
        // A missing delete target must never affect another employee's row.
        var existing = service.createEmployeePayrollData(request("Mira"));
        var error = assertThrows(EmployeePayrollException.class, () -> service.deleteEmployeePayrollData(999));
        assertEquals(999, error.getEmployeeId());
        assertEquals(java.util.List.of(existing), service.getEmployeePayrollData());
    }
}
