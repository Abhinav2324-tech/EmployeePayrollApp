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
    void listsTheSampleRecord() throws Exception {
        // Exercise lists the sample record and check the expected outcome.
        assertEquals(1, service.getEmployeePayrollData().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        // Check that the code uses the requested ID for lookup.
        assertEquals(42, service.getEmployeePayrollDataById(42).getEmployeeId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        // Check that the code uses the submitted name for create.
        assertEquals("Mira", service.createEmployeePayrollData(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        // Check that the code uses the submitted name for update.
        assertEquals("Nila", service.updateEmployeePayrollData(request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        // Check that the code keeps the sample listing after delete.
        service.deleteEmployeePayrollData(1);
        assertEquals(1, service.getEmployeePayrollData().size());
    }
}
