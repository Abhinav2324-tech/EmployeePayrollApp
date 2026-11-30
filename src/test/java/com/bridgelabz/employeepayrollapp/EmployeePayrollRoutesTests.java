/*
 * Tests employee payroll behavior by checking that the supported HTTP routes
 * return their expected statuses and response data.
 */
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

        private org.springframework.test.web.servlet.ResultActions createRecord() throws Exception {
            // Exercise create record and check the expected outcome.
            return mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
                    .andExpect(status().isOk());
        }

    @Test
    void returnsAnEmptyCollectionBeforeCreatingRecords() throws Exception {
        // Check that the code returns an empty collection before creating records.
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void returnsCreatedFieldsAndAssignedId() throws Exception {
        // Check that the code returns created fields and assigned ID.
        createRecord().andExpect(jsonPath("$.data.employeeId").value(1)).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void readsARecordCreatedInTheSameService() throws Exception {
        // Exercise reads a record created in the same service and check the expected outcome.
        createRecord();
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(1));
    }

    @Test
    void updatesTheRequestedId() throws Exception {
        // Check that the code updates the requested ID.
        createRecord();
        mvc.perform(put(ROOT + "/update/1").contentType("application/json").content(REQUEST.replace("Mira", "Sana")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Sana"));
    }

    @Test
    void deletesARecordAndReturnsNotFoundOnLookup() throws Exception {
        // Check that the code deletes a record and returns not found on lookup.
        createRecord();
        mvc.perform(delete(ROOT + "/delete/1")).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isNotFound());
    }
}
