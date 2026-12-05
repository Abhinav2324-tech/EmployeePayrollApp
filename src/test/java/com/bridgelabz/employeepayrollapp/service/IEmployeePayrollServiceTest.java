/*
 * Exercises the payroll service contract through its EmployeePayrollService implementation.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class IEmployeePayrollServiceTest {

    @Autowired
    private IEmployeePayrollService service;

    private static EmployeePayrollDTO payroll(String name, long salary) {
        // Build requests through the same DTO accepted by the service contract.
        var request = new EmployeePayrollDTO();
        request.setName(name);
        request.setSalary(salary);
        return request;
    }

    @Test
    void listsOnlyRecordsCreatedThroughTheContract() {
        // Create a record through the interface and verify it appears in the list.
        assertTrue(service.getEmployeePayrollData().isEmpty());
        var created = service.createEmployeePayrollData(payroll("Mira", 41000));
        assertEquals(java.util.List.of(created), service.getEmployeePayrollData());
    }

    @Test
    void looksUpAnEmployeeById() {
        // Look up the second employee by ID rather than by insertion position.
        service.createEmployeePayrollData(payroll("Mira", 41000));
        var second = service.createEmployeePayrollData(payroll("Ravi", 54000));
        assertEquals("Ravi", service.getEmployeePayrollDataById(second.getEmployeeId()).getName());
    }

    @Test
    void createsPayrollWithTheSubmittedSalary() {
        // Use a non-default salary to check the created record carries the submitted value.
        var created = service.createEmployeePayrollData(payroll("Mira", 52000));
        assertEquals(52000L, created.getSalary());
    }

    @Test
    void updatesTheSalaryForTheSameId() {
        // Change the salary through the interface while keeping the employee ID.
        var created = service.createEmployeePayrollData(payroll("Mira", 41000));
        var updated = service.updateEmployeePayrollData(created.getEmployeeId(), payroll("Mira", 46000));
        assertEquals(created.getEmployeeId(), updated.getEmployeeId());
        assertEquals(46000L, updated.getSalary());
    }

    @Test
    void deletesTheRecordSelectedById() {
        // Delete one record and check that the other employee is still listed.
        var first = service.createEmployeePayrollData(payroll("Mira", 41000));
        var second = service.createEmployeePayrollData(payroll("Ravi", 54000));
        service.deleteEmployeePayrollData(second.getEmployeeId());
        assertEquals(java.util.List.of(first), service.getEmployeePayrollData());
    }
}
