/*
 * Checks payroll HTTP routes, the responses for this use case, and invalid request handling.
 */
package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeePayrollControllerTest {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    private final MockMvc mvc =
            MockMvcBuilders.standaloneSetup(new EmployeePayrollController()).build();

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
