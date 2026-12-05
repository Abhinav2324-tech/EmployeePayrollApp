/*
 * Defines the JSON request fields for creating or updating an employee.
 */
package com.bridgelabz.employeepayrollapp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeePayrollDTO {
    // The accessors preserve the name and salary properties used by JSON clients.
    private String name;
    private long salary;

    @Override
    public String toString() {
        return "name=" + name + ", salary=" + salary;
    }
}