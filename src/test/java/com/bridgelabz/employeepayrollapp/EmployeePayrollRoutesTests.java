/*
 * Exercise the payroll HTTP routes with MockMvc and a fresh in-memory
 * service for each test.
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
            return mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
                    .andExpect(status().isOk());
        }

    @Test
    void returnsAnEmptyCollectionBeforeCreatingRecords() throws Exception {
        // Read the collection before creating any payroll records.
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void returnsCreatedFieldsAndAssignedId() throws Exception {
        // Check the response includes the generated ID and submitted name.
        createRecord().andExpect(jsonPath("$.data.employeeId").value(1)).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void readsARecordCreatedInTheSameService() throws Exception {
        // Create a record before looking it up through the controller.
        createRecord();
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(1));
    }

    @Test
    void updatesTheRequestedId() throws Exception {
        // Change the existing record and check the returned name.
        createRecord();
        mvc.perform(put(ROOT + "/update/1").contentType("application/json").content(REQUEST.replace("Mira", "Sana")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Sana"));
    }

    @Test
    void deletesARecordAndReturnsNotFoundOnLookup() throws Exception {
        // Delete the record and then verify that a lookup returns 404.
        createRecord();
        mvc.perform(delete(ROOT + "/delete/1")).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/get/1")).andExpect(status().isNotFound());
    }
}
