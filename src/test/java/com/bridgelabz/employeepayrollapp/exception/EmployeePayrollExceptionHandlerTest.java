/*
 * Exercises the payroll exception advice at the HTTP boundary.
 */
package com.bridgelabz.employeepayrollapp.exception;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.service.IEmployeePayrollService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeePayrollExceptionHandlerTest {
    private static final String ROOT = "/employeepayrollservice";
    private final IEmployeePayrollService service = mock(IEmployeePayrollService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EmployeePayrollController(service))
            .setControllerAdvice(new EmployeePayrollExceptionHandler())
            .build();

    @Test
    void returnsARequiredFieldMessageWhenNameIsMissing() throws Exception {
        // Report the missing field inside the normal payroll response envelope.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Payroll request validation failed"))
            .andExpect(jsonPath("$.data.name").value("Name is required"));
        verifyNoInteractions(service);
    }

    @Test
    void reportsTheRequiredRuleBeforeThePatternForBlankNames() throws Exception {
        // A blank value fails both constraints but should get one actionable message.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{\"name\":\"  \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data.name").value("Name is required"));
    }

    @Test
    void explainsTheMinimumLengthForShortNames() throws Exception {
        // Let the caller know why the two-letter name was rejected.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{\"name\":\"Ma\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.data.name").value(containsString("at least three letters")));
    }

    @Test
    void returnsTheSameValidationEnvelopeForUpdates() throws Exception {
        // An update must validate its body before it attempts to find the employee.
        mvc.perform(put(ROOT + "/update/20").contentType("application/json").content("{\"name\":\"mira\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Payroll request validation failed"))
            .andExpect(jsonPath("$.data.name").value(containsString("start with a capital letter")));
        verifyNoInteractions(service);
    }

    @Test
    void keepsFrameworkDetailsOutOfTheValidationResponse() throws Exception {
        // Return a field message without exposing an exception class, trace, or rejected value.
        mvc.perform(post(ROOT + "/create").contentType("application/json").content("{\"name\":\"M1ra\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.trace").doesNotExist())
            .andExpect(jsonPath("$.exception").doesNotExist())
            .andExpect(jsonPath("$.data.rejectedValue").doesNotExist());
    }

    @Test
    void returnsAnEmployeeNotFoundResponseOnLookup() throws Exception {
        // The caller can identify the missing employee from the message and the structured ID.
        when(service.getEmployeePayrollDataById(42)).thenThrow(new EmployeePayrollException(42));
        mvc.perform(get(ROOT + "/get/42"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Employee not found with ID 42"))
            .andExpect(jsonPath("$.data.employeeId").value(42));
    }

    @Test
    void returnsAnEmployeeNotFoundResponseOnUpdate() throws Exception {
        // A valid update for an absent employee returns the same 404 envelope as lookup.
        when(service.updateEmployeePayrollData(eq(42), any(EmployeePayrollDTO.class)))
                .thenThrow(new EmployeePayrollException(42));
        mvc.perform(put(ROOT + "/update/42").contentType("application/json").content("{\"name\":\"Mira\"}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.data.employeeId").value(42));
    }

    @Test
    void returnsAnEmployeeNotFoundResponseOnDelete() throws Exception {
        // Deleting an absent employee reports the requested ID.
        doThrow(new EmployeePayrollException(42)).when(service).deleteEmployeePayrollData(42);
        mvc.perform(delete(ROOT + "/delete/42"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Employee not found with ID 42"));
    }
}
