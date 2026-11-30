/*
 * Tests employee payroll behavior by checking that records keep their
 * identity and copy the supplied field values.
 */
package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import org.junit.jupiter.api.Test;

class EmployeePayrollRecordTests {

    private EmployeePayrollDTO request(String name) {
        // Exercise request and check the expected outcome.
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = 41000;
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
        request.name = "Renamed";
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
