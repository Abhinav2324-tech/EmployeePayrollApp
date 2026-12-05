/*
 * Checks payroll HTTP routes, persisted records, and invalid request handling.
 */
package com.bridgelabz.employeepayrollapp.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeePayrollControllerTest {

    private static final String ROOT = "/employeepayrollservice";
    private static final String REQUEST = "{\"name\":\"Mira\",\"salary\":41000}";
    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void configureMvc() {
        // Exercise the application controller, exception handler, service, and H2 repository together.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private int createdId() throws Exception {
        // Use the ID returned by the database instead of assuming every test starts at one.
        return JsonPath.read(createRecord().andReturn().getResponse().getContentAsString(), "$.data.employeeId");
    }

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
        createRecord().andExpect(jsonPath("$.data.employeeId").value(greaterThan(0))).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void readsARecordCreatedInTheSameService() throws Exception {
        // Exercise reads a record created in the same service and check the expected outcome.
        int employeeId = createdId();
        mvc.perform(get(ROOT + "/get/" + employeeId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.employeeId").value(employeeId));
    }

    @Test
    void updatesTheRequestedId() throws Exception {
        // Check that the code updates the requested ID.
        int employeeId = createdId();
        mvc.perform(put(ROOT + "/update/" + employeeId).contentType("application/json").content(REQUEST.replace("Mira", "Sana")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Sana"));
    }

    @Test
    void deletesARecordAndReturnsNotFoundOnLookup() throws Exception {
        // Check that the code deletes a record and returns not found on lookup.
        int employeeId = createdId();
        mvc.perform(delete(ROOT + "/delete/" + employeeId)).andExpect(status().isOk());
        mvc.perform(get(ROOT + "/get/" + employeeId)).andExpect(status().isNotFound());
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
        int employeeId = createdId();
        mvc.perform(put(ROOT + "/update/" + employeeId).contentType("application/json").content(REQUEST.replace("Mira", "M1ra")))
            .andExpect(status().isBadRequest());
        mvc.perform(get(ROOT + "/get/" + employeeId)).andExpect(jsonPath("$.data.name").value("Mira"));
    }

    @Test
    void acceptsNamesWithSeparatorsBetweenLetterGroups() throws Exception {
        // A compound name may contain a hyphen, spaces, or apostrophes.
        var name = "Anne-Marie O'Neil";
        mvc.perform(post(ROOT + "/create").contentType("application/json").content(REQUEST.replace("Mira", name)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value(name));
    }
}
