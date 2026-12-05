/*
 * Maps payroll HTTP requests to the service and records the requested operations.
 */
package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.dto.ResponseDTO;
import com.bridgelabz.employeepayrollapp.service.IEmployeePayrollService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/employeepayrollservice")
public class EmployeePayrollController {

    private final IEmployeePayrollService employeePayrollService;

    @Autowired
    public EmployeePayrollController(IEmployeePayrollService employeePayrollService) {
        this.employeePayrollService = employeePayrollService;
    }

    // Log operation names at debug level without recording payroll request data.
    @GetMapping({"", "/", "/get"})
    public ResponseEntity<ResponseDTO> getEmployeePayrollData() {
        log.debug("List employee payroll records");
        return ResponseEntity.ok(new ResponseDTO(
                "Get Call Successful", employeePayrollService.getEmployeePayrollData()));
    }

    @GetMapping("/get/{empId}")
    public ResponseEntity<ResponseDTO> getEmployeePayrollDataById(
            @PathVariable("empId") int empId) {
        log.debug("Read an employee payroll record");
        return ResponseEntity.ok(new ResponseDTO(
                "Get Call for ID Successful",
                employeePayrollService.getEmployeePayrollDataById(empId)));
    }

    // Validate create and update bodies before passing them to the payroll service.
    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> addEmployeePayrollData(
            @Valid @RequestBody EmployeePayrollDTO request) {
        log.debug("Create an employee payroll record");
        return ResponseEntity.ok(new ResponseDTO(
                "Created Employee Payroll Data",
                employeePayrollService.createEmployeePayrollData(request)));
    }

    @PutMapping("/update/{empId}")
    public ResponseEntity<ResponseDTO> updateEmployeePayrollData(
            @PathVariable("empId") int empId,
            @Valid @RequestBody EmployeePayrollDTO request) {
        log.debug("Update an employee payroll record");
        return ResponseEntity.ok(new ResponseDTO(
                "Updated Employee Payroll Data",
                employeePayrollService.updateEmployeePayrollData(empId, request)));
    }
    @DeleteMapping("/delete/{empId}")
    public ResponseEntity<ResponseDTO> deleteEmployeePayrollData(
            @PathVariable("empId") int empId) {
        log.debug("Delete an employee payroll record");
        employeePayrollService.deleteEmployeePayrollData(empId);
        return ResponseEntity.ok(new ResponseDTO("Deleted Successfully", empId));
    }
}