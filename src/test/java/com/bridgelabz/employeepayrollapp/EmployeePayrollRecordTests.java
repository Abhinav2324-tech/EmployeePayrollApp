package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import org.junit.jupiter.api.Test;

class EmployeePayrollRecordTests {

    private EmployeePayrollDTO request(String name) {
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = 41000;
        return request;
    }

    @Test
    void keepsTheSuppliedId() throws Exception {
        assertEquals(12, new EmployeePayrollData(12, request("Mira")).getEmployeeId());
    }

    @Test
    void copiesTheRequestName() throws Exception {
        assertEquals("Mira", new EmployeePayrollData(12, request("Mira")).getName());
    }

    @Test
    void snapshotsValuesFromAMutableRequest() throws Exception {
        var request = request("Mira");
        var record = new EmployeePayrollData(12, request);
        request.name = "Renamed";
        assertEquals("Mira", record.getName());
    }

    @Test
    void keepsDistinctRecordIdsWithIdenticalFields() throws Exception {
        assertNotEquals(new EmployeePayrollData(12, request("Mira")).getEmployeeId(), new EmployeePayrollData(13, request("Mira")).getEmployeeId());
    }

    @Test
    void preservesTheSalary() throws Exception {
        assertEquals(41000L, new EmployeePayrollData(12, request("Mira")).getSalary());
    }
}
