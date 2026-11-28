package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import com.bridgelabz.employeepayrollapp.service.EmployeePayrollService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class EmployeePayrollRoutesTests {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EmployeePayrollController(new EmployeePayrollService())).build();

    @Test
    void returnsStructuredListResponse() throws Exception {
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void returnsTheRequestedId() throws Exception {
        mvc.perform(get(ROOT + "/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(7));
    }

    @Test
    void mapsSubmittedFieldsOnCreate() throws Exception {
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void mapsTheUpdateIdentifiers() throws Exception {
        mvc.perform(put(ROOT + "/update").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(1));
    }

    @Test
    void returnsTheRequestedIdOnDelete() throws Exception {
        mvc.perform(delete(ROOT + "/delete/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(7));
    }
}
