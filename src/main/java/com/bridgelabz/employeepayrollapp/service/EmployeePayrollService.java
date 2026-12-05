/*
 * Implements payroll CRUD and reports employee IDs absent from the in-memory store.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import com.bridgelabz.employeepayrollapp.exception.EmployeePayrollException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeePayrollService implements IEmployeePayrollService {

    private final List<EmployeePayrollData> employees = new ArrayList<>();
    private int nextEmployeeId = 1;

    @Override
    public synchronized List<EmployeePayrollData> getEmployeePayrollData() {
        return List.copyOf(employees);
    }

    @Override
    public synchronized EmployeePayrollData getEmployeePayrollDataById(int empId) {
        return employees.get(findEmployeeIndex(empId));
    }

    @Override
    public synchronized EmployeePayrollData createEmployeePayrollData(
            EmployeePayrollDTO request) {
        EmployeePayrollData employee = new EmployeePayrollData(nextEmployeeId++, request);
        employees.add(employee);
        return employee;
    }

    @Override
    public synchronized EmployeePayrollData updateEmployeePayrollData(
            int empId, EmployeePayrollDTO request) {
        int index = findEmployeeIndex(empId);
        EmployeePayrollData updatedEmployee = new EmployeePayrollData(empId, request);
        employees.set(index, updatedEmployee);
        return updatedEmployee;
    }

    @Override
    public synchronized void deleteEmployeePayrollData(int empId) {
        employees.remove(findEmployeeIndex(empId));
    }

    @Override
    public Object updateEmployeePayrollData(EmployeePayrollDTO request) {
        return null;
    }

    private int findEmployeeIndex(int empId) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId() == empId) {
                return i;
            }
        }

        // Use the same missing-employee error for lookup, update, and delete.
        throw new EmployeePayrollException(empId);
    }
}