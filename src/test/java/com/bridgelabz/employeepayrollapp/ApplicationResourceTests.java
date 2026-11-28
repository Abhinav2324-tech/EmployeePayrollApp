package com.bridgelabz.employeepayrollapp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class ApplicationResourceTests {

    private Properties properties() throws IOException {
        var properties = new Properties();
        try (var input = getClass().getResourceAsStream("/application.properties")) {
            properties.load(input);
        }
        return properties;
    }

    @Test
    void packagesApplicationProperties() throws Exception {
        try (var input = EmployeePayrollAppApplication.class.getResourceAsStream("/application.properties")) {
            assertNotNull(input);
        }
    }

    @Test
    void declaresTheExpectedApplicationName() throws Exception {
        assertEquals("EmployeePayrollApp", properties().getProperty("spring.application.name"));
    }

    @Test
    void canLoadTheApplicationClassFromItsPackage() throws Exception {
        assertSame(EmployeePayrollAppApplication.class, Class.forName(EmployeePayrollAppApplication.class.getName()));
    }

    @Test
    void declaresAVoidStaticMainMethod() throws Exception {
        var main = EmployeePayrollAppApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, main.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(main.getModifiers()));
    }

    @Test
    void doesNotOverrideSpringBootServletMode() throws Exception {
        assertNull(properties().getProperty("spring.main.web-application-type"));
    }
}
