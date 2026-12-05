/*
 * Checks startup, packaged settings, logging, MVC wiring, and the H2 test database.
 */
package com.bridgelabz.employeepayrollapp;

import java.io.IOException;
import java.util.Properties;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.support.DefaultHandlerExceptionResolver;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class EmployeePayrollAppApplicationTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    Environment environment;

    @Autowired
    DataSource source;

    private MockMvc mvc;

    @BeforeEach
    void buildMvc() {
        // Use the running application's MVC configuration for the error-route checks.
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private Properties properties() throws IOException {
        return properties("/application.properties");
    }

    private Properties properties(String path) throws IOException {
        // Load the packaged defaults independently of the running test profile.
        var properties = new Properties();
        try (var input = getClass().getResourceAsStream(path)) {
            properties.load(input);
        }
        return properties;
    }

    @Test
    void loadsTheApplicationConfiguration() throws Exception {
        // Check that the code loads the application configuration.
        assertNotNull(context.getBean(EmployeePayrollAppApplication.class));
    }

    @Test
    void declaresSpringBootApplication() throws Exception {
        // Exercise declares spring boot application and check the expected outcome.
        assertTrue(EmployeePayrollAppApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    void usesTheApplicationName() throws Exception {
        // Check that the code uses the application name.
        assertEquals("EmployeePayrollApp", environment.getProperty("spring.application.name"));
    }

    @Test
    void startsWithTheServletContext() throws Exception {
        // Exercise starts with the servlet context and check the expected outcome.
        assertInstanceOf(WebApplicationContext.class, context);
    }

    @Test
    void usesTheIsolatedTestProfile() throws Exception {
        // Check that the code uses the isolated test profile.
        assertTrue(environment.matchesProfiles("test"));
    }

    @Test
    void packagesApplicationProperties() throws Exception {
        // Open the classpath resource that supplies the application defaults.
        try (var input = EmployeePayrollAppApplication.class.getResourceAsStream("/application.properties")) {
            assertNotNull(input);
        }
    }

    @Test
    void declaresTheExpectedApplicationName() throws Exception {
        // Check the packaged application name before any test overrides are applied.
        assertEquals("EmployeePayrollApp", properties().getProperty("spring.application.name"));
    }

    @Test
    void canLoadTheApplicationClassFromItsPackage() throws Exception {
        // Resolve the class by its qualified name to check the package entry point.
        assertSame(EmployeePayrollAppApplication.class, Class.forName(EmployeePayrollAppApplication.class.getName()));
    }

    @Test
    void declaresAVoidStaticMainMethod() throws Exception {
        // Use reflection to check the main method has a JVM-compatible signature.
        var main = EmployeePayrollAppApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, main.getReturnType());
        assertTrue(java.lang.reflect.Modifier.isStatic(main.getModifiers()));
    }

    @Test
    void doesNotOverrideSpringBootServletMode() throws Exception {
        // Check that the packaged settings leave the Spring web mode at its default.
        assertNull(properties().getProperty("spring.main.web-application-type"));
    }

    @Test
    void returnsNotFoundForUnmappedRoutes() throws Exception {
        // Request a path with no registered handler and expect HTTP 404.
        mvc.perform(get("/no-such-application-route")).andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundForUnmappedStaticResources() throws Exception {
        // Request an absent static asset and expect HTTP 404.
        mvc.perform(get("/no-such-test-file.css")).andExpect(status().isNotFound());
    }

    @Test
    void usesServerErrorForUnclassifiedError() throws Exception {
        // Reach the error endpoint without a status override and expect the default HTTP 500.
        mvc.perform(get("/error").accept("application/json")).andExpect(status().isInternalServerError());
    }

    @Test
    void reportsStatusFromTheServletErrorDispatch() throws Exception {
        // Supply the servlet error status and check that both the HTTP status and body report it.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 403).accept("application/json"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void omitsInternalExceptionDetailsFromPublicErrors() throws Exception {
        // Simulate an internal failure and check the public response omits exception internals.
        mvc.perform(get("/error").requestAttr("jakarta.servlet.error.status_code", 500)
                .requestAttr("jakarta.servlet.error.message", "internal database detail").accept("application/json"))
            .andExpect(jsonPath("$.trace").doesNotExist()).andExpect(jsonPath("$.exception").doesNotExist());
    }

    @Test
    void configuresAnnotatedRequestMapping() throws Exception {
        // Confirm Spring has registered the handler mapping used by annotated controllers.
        assertNotNull(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class));
    }

    @Test
    void installsTheHandlerAdapter() throws Exception {
        // Check that the MVC adapter supports a handler registered by the application.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).supports(context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods().values().iterator().next()));
    }

    @Test
    void canWritePlainTextResponses() throws Exception {
        // Find a converter that can write the plain-text response used by the early controller.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter instanceof StringHttpMessageConverter && converter.canWrite(String.class, MediaType.TEXT_PLAIN)));
    }

    @Test
    void canWriteJsonResponses() throws Exception {
        // Find a converter that can write structured JSON responses.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter.canWrite(java.util.Map.class, MediaType.APPLICATION_JSON)));
    }

    @Test
    void registersDefaultMvcExceptionResolver() throws Exception {
        // Check the MVC resolver chain handles framework request errors.
        var resolver = (org.springframework.web.servlet.handler.HandlerExceptionResolverComposite) context.getBean("handlerExceptionResolver");
        assertTrue(resolver.getExceptionResolvers().stream().anyMatch(DefaultHandlerExceptionResolver.class::isInstance));
    }

    @Test
    void connectsToTheEmbeddedDatabase() throws Exception {
        // Open a test connection and verify the database engine is H2.
        try (var connection = source.getConnection()) {
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
        }
    }

    @Test
    void usesAnInMemoryDatabase() throws Exception {
        // Inspect the JDBC URL to confirm the suite uses an in-memory database.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }
    }

    @Test
    void executesAQueryThroughThePool() throws Exception {
        // Execute a deterministic query to verify the test connection can return a result.
        try (var connection = source.getConnection(); var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT 42")) {
            assertTrue(rows.next());
            assertEquals(42, rows.getInt(1));
            assertFalse(rows.next());
        }
    }

    @Test
    void supportsTransactions() throws Exception {
        // Disable autocommit and roll back a test transaction.
        try (var connection = source.getConnection()) {
            assertTrue(connection.getMetaData().supportsTransactions());
            connection.setAutoCommit(false);
            assertFalse(connection.getAutoCommit());
            connection.rollback();
        }
    }

    @Test
    void returnsClosedConnectionsToThePool() throws Exception {
        // Close one connection and check that another valid connection remains available.
        var connection = source.getConnection();
        connection.close();
        assertTrue(connection.isClosed());
        // Keep the database resources scoped to this operation so they close when it finishes.
        try (var replacement = source.getConnection()) {
            assertTrue(replacement.isValid(1));
        }
    }

    @Test
    void setsTheDefaultLoggingLevelAndConsolePattern() throws IOException {
        // Check the packaged defaults include a level and a pattern that prints the message.
        var defaults = properties();
        assertEquals("INFO", defaults.getProperty("logging.level.root"));
        assertTrue(defaults.getProperty("logging.pattern.console").contains("%msg"));
    }

    @Test
    void defaultsToDevelopmentWhenNoProfileIsSelected() throws IOException {
        // Use an overridable default so the test and deployed profiles can run independently.
        assertEquals("dev", properties().getProperty("spring.profiles.default"));
    }

    @Test
    void enablesDebugLoggingOnlyForPayrollInDevelopment() throws IOException {
        // Keep framework logging at the shared level while surfacing payroll diagnostics.
        var development = properties("/application-dev.properties");
        assertEquals("DEBUG", development.getProperty("logging.level.com.bridgelabz.employeepayrollapp"));
        assertNull(development.getProperty("logging.level.root"));
    }

    @Test
    void configuresConsoleLoggingForStaging() throws IOException {
        // Staging uses the shared console format without a local log file.
        var staging = properties("/application-staging.properties");
        assertEquals("INFO", staging.getProperty("logging.level.root"));
        assertNull(staging.getProperty("logging.file.name"));
    }

    @Test
    void configuresAnOverridableLogFileForProduction() throws IOException {
        // Production can supply a deployment-specific filename and retains a default.
        var production = properties("/application-prod.properties");
        assertEquals("INFO", production.getProperty("logging.level.root"));
        assertEquals("${PAYROLL_LOG_FILE:logs/employee-payroll.log}", production.getProperty("logging.file.name"));
        assertTrue(production.getProperty("logging.pattern.file").contains("%msg"));
    }

    @Test
    void readsAllMysqlConnectionSettingsFromTheEnvironment() throws IOException {
        // Require external settings for the URL, username, and password in every runtime profile.
        var defaults = properties();
        assertEquals("${DB_URL}", defaults.getProperty("spring.datasource.url"));
        assertEquals("${DB_USERNAME}", defaults.getProperty("spring.datasource.username"));
        assertEquals("${DB_PASSWORD}", defaults.getProperty("spring.datasource.password"));
    }

    @Test
    void validatesTheInstalledSchemaOutsideTests() throws IOException {
        // Use the checked-in SQL schema for deployments and Hibernate's isolated schema for tests.
        assertEquals("validate", properties().getProperty("spring.jpa.hibernate.ddl-auto"));
        assertEquals("create-drop", environment.getProperty("spring.jpa.hibernate.ddl-auto"));
    }
}
