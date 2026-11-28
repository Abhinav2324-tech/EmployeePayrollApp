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
    void listsTheSampleRecord() throws Exception {
        assertEquals(1, service.getEmployeePayrollData().size());
    }

    @Test
    void usesTheRequestedIdForLookup() throws Exception {
        assertEquals(42, service.getEmployeePayrollDataById(42).getEmployeeId());
    }

    @Test
    void usesTheSubmittedNameForCreate() throws Exception {
        assertEquals("Mira", service.createEmployeePayrollData(request("Mira")).getName());
    }

    @Test
    void usesTheSubmittedNameForUpdate() throws Exception {
        assertEquals("Nila", service.updateEmployeePayrollData(request("Nila")).getName());
    }

    @Test
    void keepsTheSampleListingAfterDelete() throws Exception {
        service.deleteEmployeePayrollData(1);
        assertEquals(1, service.getEmployeePayrollData().size());
    }
}
