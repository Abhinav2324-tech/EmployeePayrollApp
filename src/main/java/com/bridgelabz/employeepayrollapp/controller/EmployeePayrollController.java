package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.dto.ResponseDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Returns payroll responses as JSON without storing employee records yet.
 */
@RestController
@RequestMapping("/employeepayrollservice")
public class EmployeePayrollController {

    @GetMapping({"", "/", "/get"})
    public ResponseEntity<ResponseDTO> getEmployeePayrollData() {
        // Build the HTTP response from the result of this operation.
        EmployeePayrollData employee = new EmployeePayrollData(1, "Pankaj", 30000);
        // Build the HTTP response from the operation's result.
        return ResponseEntity.ok(new ResponseDTO("Get Call Successful", employee));
    }

    @GetMapping("/get/{empId}")
    public ResponseEntity<ResponseDTO> getEmployeePayrollData(
            @PathVariable("empId") int empId) {
        // Build the HTTP response from the result of this operation.
        EmployeePayrollData employee = new EmployeePayrollData(empId, "Pankaj", 30000);
        // Build the HTTP response from the operation's result.
        return ResponseEntity.ok(new ResponseDTO("Get Call for ID Successful", employee));
    }

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> addEmployeePayrollData(
            @RequestBody EmployeePayrollDTO request) {
        // Build the HTTP response from the result of this operation.
        EmployeePayrollData employee = new EmployeePayrollData(1, request);
        // Build the HTTP response from the operation's result.
        return ResponseEntity.ok(new ResponseDTO("Created Employee Payroll Data", employee));
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseDTO> updateEmployeePayrollData(
            @RequestBody EmployeePayrollDTO request) {
        // Find the existing entry before replacing its details with the values from the request.
        EmployeePayrollData employee = new EmployeePayrollData(1, request);
        // Build the HTTP response from the operation's result.
        return ResponseEntity.ok(new ResponseDTO("Updated Employee Payroll Data", employee));
    }

    @DeleteMapping("/delete/{empId}")
    public ResponseEntity<ResponseDTO> deleteEmployeePayrollData(
            @PathVariable("empId") int empId) {
        // Resolve the requested employee ID before removing its record.
        return ResponseEntity.ok(new ResponseDTO("Deleted Successfully", empId));
    }
}