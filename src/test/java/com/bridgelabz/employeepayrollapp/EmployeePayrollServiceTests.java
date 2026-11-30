/*
 * Verify how the in-memory payroll service creates, updates, reads, and
 * deletes employee records.
 */
package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.service.EmployeePayrollService;
import org.junit.jupiter.api.Test;

class EmployeePayrollServiceTests {

    private final EmployeePayrollService service = new EmployeePayrollService();

    private EmployeePayrollDTO request(String name) {
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = 41000;
        return request;
    }

    @Test
    void generatesDistinctIds() throws Exception {
        // Create two records to check that the service assigns different IDs.
        var first = service.createEmployeePayrollData(request("Mira"));
        var second = service.createEmployeePayrollData(request("Ravi"));
        assertNotEquals(first.getEmployeeId(), second.getEmployeeId());
    }

    @Test
    void preservesAnIdWhenUpdating() throws Exception {
        // Update the name and verify that the original ID still identifies the record.
        var original = service.createEmployeePayrollData(request("Mira"));
        var edited = service.updateEmployeePayrollData(original.getEmployeeId(), request("Nila"));
        assertEquals(original.getEmployeeId(), edited.getEmployeeId());
        assertEquals("Nila", service.getEmployeePayrollDataById(edited.getEmployeeId()).getName());
    }

    @Test
    void removesTheRequestedEntryOnly() throws Exception {
        // Delete one of two records and confirm the other stays in the service.
        var first = service.createEmployeePayrollData(request("Mira"));
        var second = service.createEmployeePayrollData(request("Ravi"));
        service.deleteEmployeePayrollData(first.getEmployeeId());
        assertEquals(java.util.List.of(second), service.getEmployeePayrollData());
    }

    @Test
    void usesNotFoundForAnUnknownId() throws Exception {
        // Request an unused ID to check the service reports a missing record.
        var error = assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> service.getEmployeePayrollDataById(999));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void returnsASnapshotOfTheRecords() throws Exception {
        // Capture the list before inserting a record and check that the snapshot stays empty.
        var snapshot = service.getEmployeePayrollData();
        service.createEmployeePayrollData(request("Mira"));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.getEmployeePayrollData().size());
    }
}
