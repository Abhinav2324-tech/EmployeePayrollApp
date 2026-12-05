/*
 * Checks the employee record ID, salary, name, and independence from the mutable request DTO.
 */
package com.bridgelabz.employeepayrollapp.model;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollDataTest {

    private EmployeePayrollDTO request(String name) {
        // Create a payroll request with known input values.
        var request = new EmployeePayrollDTO();
        request.setName(name);
        request.setSalary(41000);
        return request;
    }

    @Test
    void keepsTheSuppliedId() throws Exception {
        // Check that the code keeps the supplied ID.
        assertEquals(12, new EmployeePayrollData(12, request("Mira")).getEmployeeId());
    }

    @Test
    void copiesTheRequestName() throws Exception {
        // Exercise copies the request name and check the expected outcome.
        assertEquals("Mira", new EmployeePayrollData(12, request("Mira")).getName());
    }

    @Test
    void snapshotsValuesFromAMutableRequest() throws Exception {
        // Exercise snapshots values from a mutable request and check the expected outcome.
        var request = request("Mira");
        var record = new EmployeePayrollData(12, request);
        request.setName("Renamed");
        assertEquals("Mira", record.getName());
    }

    @Test
    void keepsDistinctRecordIdsWithIdenticalFields() throws Exception {
        // Check that the code keeps distinct record IDs with identical fields.
        assertNotEquals(new EmployeePayrollData(12, request("Mira")).getEmployeeId(), new EmployeePayrollData(13, request("Mira")).getEmployeeId());
    }

    @Test
    void preservesTheSalary() throws Exception {
        // Check that the code preserves the salary.
        assertEquals(41000L, new EmployeePayrollData(12, request("Mira")).getSalary());
    }
}
