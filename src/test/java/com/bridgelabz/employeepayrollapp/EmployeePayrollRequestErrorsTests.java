/*
 * Check that the payroll controller returns the expected HTTP errors for
 * invalid routes and request bodies.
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

class EmployeePayrollRequestErrorsTests {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EmployeePayrollController(new EmployeePayrollService())).build();

    @Test
    void rejectsNonNumericLookupIds() throws Exception {
        // Send a text ID where the route expects a number.
        mvc.perform(get(ROOT + "/get/not-a-number")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJsonOnCreate() throws Exception {
        // Send an incomplete JSON object to exercise request parsing.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnsupportedCreateMediaTypes() throws Exception {
        // Send a valid payload with a content type the route does not accept.
        mvc.perform(post(ROOT + "/create").contentType("text/plain").content(REQUEST))
            .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void requiresCreateRequestBody() throws Exception {
        // Leave the request body empty to check the required-body response.
        mvc.perform(post(ROOT + "/create").contentType("application/json")).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsGetOnTheCreateRoute() throws Exception {
        // Call the create route with GET to check its allowed HTTP method.
        mvc.perform(get(ROOT + "/create")).andExpect(status().isMethodNotAllowed());
    }
}
