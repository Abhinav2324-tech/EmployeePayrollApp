/*
 * Exercises the payroll service contract through its EmployeePayrollService implementation.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IEmployeePayrollServiceTest {

    private final IEmployeePayrollService service = new EmployeePayrollService();

    private static EmployeePayrollDTO payroll(String name, long salary) {
        // Build requests through the same DTO accepted by the service contract.
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = salary;
        return request;
    }

    @Test
    void listsTheSampleEmployee() {
        // Call the listing operation through the interface and verify the sample salary.
        var employees = service.getEmployeePayrollData();
        assertEquals(1, employees.size());
        assertEquals(30000L, employees.get(0).getSalary());
    }

    @Test
    void looksUpTheRequestedId() {
        // Use an ID beyond the sample listing and check that the lookup returns it.
        assertEquals(42, service.getEmployeePayrollDataById(42).getEmployeeId());
    }

    @Test
    void exposesTheSubmittedSalaryOnCreate() {
        // Pass a salary different from the sample to check the returned request data.
        assertEquals(52000L, service.createEmployeePayrollData(payroll("Mira", 52000)).getSalary());
    }

    @Test
    void returnsTheSubmittedFieldsOnUpdate() {
        // Call the historical update signature and verify the submitted fields are returned.
        var updated = service.updateEmployeePayrollData(payroll("Ravi", 54000));
        assertEquals("Ravi", updated.getName());
        assertEquals(54000L, updated.getSalary());
    }

    @Test
    void retainsTheSampleBecauseDeleteIsNonPersistent() {
        // Delete the sample ID and check the branch still returns its fixed sample.
        service.deleteEmployeePayrollData(1);
        assertEquals("Pankaj", service.getEmployeePayrollData().get(0).getName());
    }
}
