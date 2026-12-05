/*
 * Checks the JSON request fields and text representation of an employee payroll DTO.
 */
package com.bridgelabz.employeepayrollapp.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.json.JsonMapper;

class EmployeePayrollDTOTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void readsTheSubmittedName() {
        // Deserialize a request body and read back the submitted name.
        var request = mapper.readValue("""
                {"name":"Mira","salary":41000}
                """, EmployeePayrollDTO.class);
        assertEquals("Mira", request.getName());
    }

    @Test
    void readsSalaryWithoutIntegerTruncation() {
        // Use a value above the integer range to check the salary remains a long.
        var request = mapper.readValue("""
                {"name":"Mira","salary":3000000000}
                """, EmployeePayrollDTO.class);
        assertEquals(3_000_000_000L, request.getSalary());
    }

    @Test
    void leavesAbsentFieldsAtTheirDefaults() {
        // Deserialize an empty request to document the DTO defaults.
        var request = mapper.readValue("{}", EmployeePayrollDTO.class);
        assertNull(request.getName());
        assertEquals(0L, request.getSalary());
    }

    @Test
    void writesNameAndSalaryAsSeparateJsonFields() {
        // Serialize the DTO and verify both request properties exposed by Lombok accessors.
        var request = new EmployeePayrollDTO();
        request.setName("Mira");
        request.setSalary(41000L);
        var json = mapper.readTree(mapper.writeValueAsString(request));
        assertEquals("Mira", json.get("name").asText());
        assertEquals(41000L, json.get("salary").asLong());
    }

    @Test
    void formatsTheFieldsInTheLegacyTextResponse() {
        // Check the text consumed by the original payroll controller.
        var request = new EmployeePayrollDTO();
        request.setName("Mira");
        request.setSalary(41000L);
        assertEquals("name=Mira, salary=41000", request.toString());
    }
}
