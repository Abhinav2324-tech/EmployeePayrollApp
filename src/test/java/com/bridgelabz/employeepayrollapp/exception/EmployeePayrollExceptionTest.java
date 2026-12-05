/*
 * Checks which employee ID and message are exposed by the missing-employee exception.
 */
package com.bridgelabz.employeepayrollapp.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollExceptionTest {

    @Test
    void exposesTheRequestedId() {
        // Give the response handler access to the exact requested ID.
        assertEquals(42, new EmployeePayrollException(42).getEmployeeId());
    }

    @Test
    void providesAReadableMessage() {
        // Use a message a caller can understand without leaning on a framework error code.
        assertEquals("Employee not found with ID 42", new EmployeePayrollException(42).getMessage());
    }

    @Test
    void preservesZeroInTheResponseMessage() {
        // An unassigned ID can appear in a request and is reported as supplied.
        assertEquals("Employee not found with ID 0", new EmployeePayrollException(0).getMessage());
    }

    @Test
    void preservesANegativeIdReceivedFromAPath() {
        // Do not coerce the signed integer parsed from a request.
        assertEquals(-5, new EmployeePayrollException(-5).getEmployeeId());
    }

    @Test
    void formatsTheLargestIdWithoutTruncation() {
        // An ID at the Java integer boundary should be printed in full.
        assertTrue(new EmployeePayrollException(Integer.MAX_VALUE).getMessage().endsWith("2147483647"));
    }
}
