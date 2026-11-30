/*
 * Verify Spring Boot starts the payroll application with an isolated test
 * profile and registers the expected web application configuration.
 */
package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
class EmployeePayrollAppApplicationTests {

    @Autowired
    ApplicationContext context;

    @Autowired
    Environment environment;

    @Test
    void loadsTheApplicationConfiguration() throws Exception {
        // Check that Spring registers the main application class as a bean.
        assertNotNull(context.getBean(EmployeePayrollAppApplication.class));
    }

    @Test
    void declaresSpringBootApplication() throws Exception {
        // Confirm the application class enables Spring Boot configuration.
        assertTrue(EmployeePayrollAppApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void usesTheApplicationName() throws Exception {
        // Read the application name from the running Spring environment.
        assertEquals("EmployeePayrollApp", environment.getProperty("spring.application.name"));
    }

    @Test
    void startsWithTheServletContext() throws Exception {
        // Check that the application starts with servlet support.
        assertInstanceOf(WebApplicationContext.class, context);
    }

    @Test
    void usesTheIsolatedTestProfile() throws Exception {
        // Confirm that the context uses the separate test profile.
        assertTrue(environment.matchesProfiles("test"));
    }
}
