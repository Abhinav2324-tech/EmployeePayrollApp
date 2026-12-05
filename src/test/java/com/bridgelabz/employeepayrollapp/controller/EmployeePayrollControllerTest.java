/*
 * Checks payroll HTTP routes, the responses for this use case, and invalid request handling.
 */
package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.exception.EmployeePayrollExceptionHandler;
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
            MockMvcBuilders.standaloneSetup(new EmployeePayrollController(new EmployeePayrollService()))
                    .setControllerAdvice(new EmployeePayrollExceptionHandler())
                    .build();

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

    @Test
    void rejectsCreationWithoutAName() throws Exception {
        // A missing name must fail before a record is inserted.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{\"salary\":41000}"))
            .andExpect(status().isBadRequest());
        mvc.perform(get(ROOT)).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void rejectsCreationWithAWhitespaceOnlyName() throws Exception {
        // Whitespace alone does not satisfy the required name field.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST.replace("Mira", "   ")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsCreationWithFewerThanThreeLetters() throws Exception {
        // The two-letter name in the use-case example is invalid.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST.replace("Mira", "Ma")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidUpdateWithoutChangingTheStoredRecord() throws Exception {
        // An invalid name cannot overwrite a valid employee record.
        createRecord();
        mvc.perform(put(ROOT + "/update/1").contentType("application/json").content(REQUEST.replace("Mira", "M1ra")))
            .andExpect(status().isBadRequest());
        mvc.perform(get(ROOT + "/get/1")).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void acceptsNamesWithSeparatorsBetweenLetterGroups() throws Exception {
        // A compound name may contain a hyphen, spaces, or apostrophes.
        var name = "Anne-Marie O'Neil";
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST.replace("Mira", name)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value(name));
    }
}
