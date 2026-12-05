/*
 * Converts payroll validation failures and missing employees into readable API responses.
 */
package com.bridgelabz.employeepayrollapp.exception;

import com.bridgelabz.employeepayrollapp.controller.EmployeePayrollController;
import com.bridgelabz.employeepayrollapp.dto.ResponseDTO;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(assignableTypes = EmployeePayrollController.class)
public class EmployeePayrollExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDTO> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (var fieldError : exception.getBindingResult().getFieldErrors()) {
            // Give required fields a single message even when they also fail the name pattern.
            if ("NotBlank".equals(fieldError.getCode())) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else {
                errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
            }
        }
        return ResponseEntity.badRequest().body(new ResponseDTO("Payroll request validation failed", errors));
    }

    @ExceptionHandler(EmployeePayrollException.class)
    public ResponseEntity<ResponseDTO> handleEmployeeNotFound(EmployeePayrollException exception) {
        // Report the missing ID without exposing implementation details.
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ResponseDTO(exception.getMessage(), Map.of("employeeId", exception.getEmployeeId())));
    }
}
