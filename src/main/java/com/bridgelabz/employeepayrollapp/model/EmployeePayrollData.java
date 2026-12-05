/*
 * Represents the employee ID, name, and salary returned by the payroll service.
 */
package com.bridgelabz.employeepayrollapp.model;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;

public class EmployeePayrollData {
    private int employeeId;
    private String name;
    private long salary;

    public EmployeePayrollData(int employeeId, String name, long salary) {
        this.employeeId = employeeId;
        this.name = name;
        this.salary = salary;
    }

    public EmployeePayrollData(int employeeId, EmployeePayrollDTO employee) {
        // Copy request values so changes to the DTO do not change the employee.
        this(employeeId, employee.getName(), employee.getSalary());
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public long getSalary() {
        return salary;
    }
}