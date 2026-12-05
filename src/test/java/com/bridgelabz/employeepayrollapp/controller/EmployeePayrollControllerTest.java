/*
 * Checks payroll HTTP routes, the responses for this use case, and invalid request handling.
 */
package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import com.bridgelabz.employeepayrollapp.service.EmployeePayrollService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeePayrollControllerTest {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    private final MockMvc mvc =
            MockMvcBuilders.standaloneSetup(new EmployeePayrollController(new EmployeePayrollService())).build();

    @Test
    void returnsStructuredListResponse() throws Exception {
        // Check that the code returns structured list response.
        mvc.perform(get(ROOT)).andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void returnsTheRequestedId() throws Exception {
        // Check that the code returns the requested ID.
        mvc.perform(get(ROOT + "/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(7));
    }

    @Test
    void mapsSubmittedFieldsOnCreate() throws Exception {
        // Exercise maps submitted fields on create and check the expected outcome.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void mapsTheUpdateIdentifiers() throws Exception {
        // Exercise maps the update identifiers and check the expected outcome.
        mvc.perform(put(ROOT + "/update").contentType("application/json").content(REQUEST))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(1));
    }

    @Test
    void returnsTheRequestedIdOnDelete() throws Exception {
        // Check that the code returns the requested ID on delete.
        mvc.perform(delete(ROOT + "/delete/7")).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(7));
    }

    @Test
    void rejectsNonNumericLookupIds() throws Exception {
        // Check that the code rejects non numeric lookup IDs.
        mvc.perform(get(ROOT + "/get/not-a-number")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJsonOnCreate() throws Exception {
        // Check that the code rejects malformed JSON on create.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnsupportedCreateMediaTypes() throws Exception {
        // Check that the code rejects unsupported create media types.
        mvc.perform(post(ROOT + "/create").contentType("text/plain").content(REQUEST))
            .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void requiresCreateRequestBody() throws Exception {
        // Exercise requires create request body and check the expected outcome.
        mvc.perform(post(ROOT + "/create").contentType("application/json")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsGetOnTheCreateRoute() throws Exception {
        // Check that the code rejects get on the create route.
        mvc.perform(get(ROOT + "/create")).andExpect(status().isMethodNotAllowed());
    }
}
