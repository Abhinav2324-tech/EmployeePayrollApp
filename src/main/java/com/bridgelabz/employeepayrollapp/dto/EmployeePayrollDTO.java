/*
 * Defines the JSON request fields for creating or updating an employee.
 */
package com.bridgelabz.employeepayrollapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeePayrollDTO {
    // Require a name that starts with a capital and has at least three letters.
    @NotBlank(message = "Name is required")
    @Pattern(
            regexp = "(?=(?:[^\\p{L}]*\\p{L}){3})\\p{Lu}\\p{L}*(?:[ '-]\\p{L}+)*",
            message = "Name must start with a capital letter and contain at least three letters, with only spaces, apostrophes, or hyphens as separators")
    private String name;
    private long salary;

    @Override
    public String toString() {
        return "name=" + name + ", salary=" + salary;
    }
}