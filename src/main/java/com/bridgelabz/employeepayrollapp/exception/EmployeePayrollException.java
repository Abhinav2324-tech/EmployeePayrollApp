/*
 * Represents a failed payroll operation for an employee ID that does not exist.
 */
package com.bridgelabz.employeepayrollapp.exception;

public class EmployeePayrollException extends RuntimeException {
    private final int employeeId;

    public EmployeePayrollException(int employeeId) {
        // Keep the ID available for the API error body as well as the message.
        super("Employee not found with ID " + employeeId);
        this.employeeId = employeeId;
    }

    public int getEmployeeId() {
        return employeeId;
    }
}
