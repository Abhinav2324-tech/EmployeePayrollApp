/*
 * Maps an employee payroll record to the database and exposes its existing API fields.
 */
package com.bridgelabz.employeepayrollapp.model;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee_payroll")
public class EmployeePayrollData {
    // Use a database-assigned ID for every new employee record.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private int employeeId;

    @Lob
    @Column(name = "employee_name", nullable = false)
    private String name;

    @Column(nullable = false)
    private long salary;

    protected EmployeePayrollData() {
        // JPA uses this constructor when it reads an existing employee.
    }

    public EmployeePayrollData(EmployeePayrollDTO employee) {
        updatePayroll(employee);
    }

    public EmployeePayrollData(int employeeId, String name, long salary) {
        this.employeeId = employeeId;
        this.name = name;
        this.salary = salary;
    }

    public EmployeePayrollData(int employeeId, EmployeePayrollDTO employee) {
        this(employee);
        this.employeeId = employeeId;
    }

    public void updatePayroll(EmployeePayrollDTO employee) {
        // Only the submitted name and salary may change during an update.
        this.name = employee.getName();
        this.salary = employee.getSalary();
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