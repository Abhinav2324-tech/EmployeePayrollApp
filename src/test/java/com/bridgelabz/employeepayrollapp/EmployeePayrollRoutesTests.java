/*
 * Tests employee payroll behavior by checking that the supported HTTP routes
 * return their expected statuses and response data.
 */
package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class EmployeePayrollRoutesTests {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EmployeePayrollController()).build();

    @Test
    void listsPayrollAtTheRoot() throws Exception {
        // Exercise lists payroll at the root and check the expected outcome.
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(content().string("Get Call Success"));
    }

    @Test
    void echoesTheEmployeeIdOnLookup() throws Exception {
        // Exercise echoes the employee ID on lookup and check the expected outcome.
        mvc.perform(get(ROOT + "/get/7")).andExpect(status().isOk()).andExpect(content().string("Get Call Success for ID 7"));
    }

    @Test
    void echoesSubmittedPayrollOnCreate() throws Exception {
        // Exercise echoes submitted payroll on create and check the expected outcome.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(content().string("Created Employee Payroll Data for name=Mira, salary=41000"));
    }

    @Test
    void echoesSubmittedPayrollOnUpdate() throws Exception {
        // Exercise echoes submitted payroll on update and check the expected outcome.
        mvc.perform(put(ROOT + "/update").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(content().string("Updated Employee Payroll Data for name=Mira, salary=41000"));
    }

    @Test
    void echoesTheRemovedId() throws Exception {
        // Exercise echoes the removed ID and check the expected outcome.
        mvc.perform(delete(ROOT + "/delete/7")).andExpect(status().isOk()).andExpect(content().string("Delete Call Success for ID 7"));
    }
}
