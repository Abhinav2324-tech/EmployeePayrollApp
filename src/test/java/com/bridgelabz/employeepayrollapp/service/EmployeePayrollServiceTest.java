/*
 * Checks the payroll service behavior provided by this feature branch.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollServiceTest {

    private final EmployeePayrollService service = new EmployeePayrollService();

    private EmployeePayrollDTO request(String name) {
        // Create a payroll request with known input values.
        var request = new EmployeePayrollDTO();
        request.name = name;
        request.salary = 41000;
        return request;
    }

    @Test
    void listsTheSampleRecord() throws Exception {
        // Check the pre-CRUD service supplies the single built-in sample record.
        assertEquals(1, service.getEmployeePayrollData().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        // Check that the code uses the requested ID for lookup.
        assertEquals(42, service.getEmployeePayrollDataById(42).getEmployeeId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        // Create a response record and check it carries the submitted name.
        assertEquals("Mira", service.createEmployeePayrollData(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        // Send an update request and verify the returned record reflects the submitted name.
        assertEquals("Nila", service.updateEmployeePayrollData(request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        // Confirm that deletion does not remove the built-in sample before persistence is introduced.
        service.deleteEmployeePayrollData(1);
        assertEquals(1, service.getEmployeePayrollData().size());
    }
}
