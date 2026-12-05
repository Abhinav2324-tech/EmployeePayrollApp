/*
 * Implements payroll CRUD over the employee repository and defines transaction boundaries.
 */
package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.exception.EmployeePayrollException;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import com.bridgelabz.employeepayrollapp.repository.EmployeePayrollRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeePayrollService implements IEmployeePayrollService {
    private final EmployeePayrollRepository repository;

    public EmployeePayrollService(EmployeePayrollRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<EmployeePayrollData> getEmployeePayrollData() {
        // Return an immutable snapshot in ID order, matching the original creation order.
        return List.copyOf(repository.findAll(Sort.by("employeeId")));
    }

    @Override
    public EmployeePayrollData getEmployeePayrollDataById(int empId) {
        return repository.findById(empId).orElseThrow(() -> new EmployeePayrollException(empId));
    }

    @Override
    @Transactional
    public EmployeePayrollData createEmployeePayrollData(EmployeePayrollDTO request) {
        return repository.save(new EmployeePayrollData(request));
    }

    @Override
    @Transactional
    public EmployeePayrollData updateEmployeePayrollData(int empId, EmployeePayrollDTO request) {
        // Hibernate writes the changed fields of the managed employee when the transaction commits.
        EmployeePayrollData employee = findForWrite(empId);
        employee.updatePayroll(request);
        return employee;
    }

    @Override
    @Transactional
    public void deleteEmployeePayrollData(int empId) {
        repository.delete(findForWrite(empId));
    }

    @Override
    public Object updateEmployeePayrollData(EmployeePayrollDTO request) {
        // Keep the legacy no-ID overload side-effect free.
        return null;
    }

    private EmployeePayrollData findForWrite(int empId) {
        // Find and lock the employee inside the mutation transaction.
        return repository.findByIdForUpdate(empId).orElseThrow(() -> new EmployeePayrollException(empId));
    }
}
