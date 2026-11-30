/*
 * Starts the Spring Boot application and loads the Employee Payroll HTTP
 * service.
 */
package com.bridgelabz.employeepayrollapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeePayrollAppApplication {

	public static void main(String[] args) {
		// Pass startup arguments to Spring Boot to create the application context.
		SpringApplication.run(EmployeePayrollAppApplication.class, args);
	}

}
