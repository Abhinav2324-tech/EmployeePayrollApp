/*
 * Tests employee payroll behavior by checking that the service returns the
 * expected results for its supported operations.
 */
package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.service.EmployeePayrollService;
import org.junit.jupiter.api.Test;

class EmployeePayrollServiceTests {

    private final EmployeePayrollService service = new EmployeePayrollService();

    private EmployeePayrollDTO request(String name) {
        // Exercise request and check the expected outcome.
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = 41000;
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
    void usesNotFoundForAnUnknownId() throws Exception {
        // Check that the code uses not found for an unknown ID.
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.getEmployeePayrollDataById(999));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void returnsASnapshotOfTheRecords() throws Exception {
        // Check that the code returns a snapshot of the records.
        var snapshot = service.getEmployeePayrollData();
        service.createEmployeePayrollData(request("Mira"));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.getEmployeePayrollData().size());
    }
}
