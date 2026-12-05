/*
 * Verifies payroll storage and the packaged schema against H2 in MySQL compatibility mode.
 */
package com.bridgelabz.employeepayrollapp.repository;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import jakarta.persistence.EntityManager;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeePayrollRepositoryTest {
    @Autowired
    private EmployeePayrollRepository repository;

    @Autowired
    private EntityManager entityManager;

    private EmployeePayrollDTO request(String name, long salary) {
        // Build the same input object used by the payroll service.
        var request = new EmployeePayrollDTO();
        request.setName(name);
        request.setSalary(salary);
        return request;
    }

    @Test
    void savesAndReloadsTheSubmittedFields() {
        // Clear the persistence context so the lookup must read the saved row.
        var employee = repository.saveAndFlush(new EmployeePayrollData(request("Mira", 3_000_000_000L)));
        entityManager.clear();
        var saved = repository.findById(employee.getEmployeeId()).orElseThrow();
        assertTrue(saved.getEmployeeId() > 0);
        assertEquals("Mira", saved.getName());
        assertEquals(3_000_000_000L, saved.getSalary());
    }

    @Test
    void assignsDistinctIdsToEmployeesWithTheSameName() {
        // Identity comes from the database rather than any of the submitted fields.
        var first = repository.save(new EmployeePayrollData(request("Mira", 41_000)));
        var second = repository.saveAndFlush(new EmployeePayrollData(request("Mira", 41_000)));
        assertNotEquals(first.getEmployeeId(), second.getEmployeeId());
    }

    @Test
    void updatesTheLockedRowWithoutChangingItsId() {
        // Acquire the same write lock used by the service and reload the stored changes.
        var saved = repository.saveAndFlush(new EmployeePayrollData(request("Mira", 41_000)));
        int id = saved.getEmployeeId();
        entityManager.clear();
        var locked = repository.findByIdForUpdate(id).orElseThrow();
        locked.updatePayroll(request("Nila", 53_000));
        repository.flush();
        entityManager.clear();
        var reloaded = repository.findById(id).orElseThrow();
        assertEquals("Nila", reloaded.getName());
        assertEquals(53_000L, reloaded.getSalary());
        assertEquals(1L, repository.count());
    }

    @Test
    void reportsARequestedIdAsAbsentAfterDeletingIt() {
        // A database row remains absent after flushing the delete and dropping cached entities.
        var saved = repository.saveAndFlush(new EmployeePayrollData(request("Mira", 41_000)));
        repository.delete(saved);
        repository.flush();
        entityManager.clear();
        assertTrue(repository.findById(saved.getEmployeeId()).isEmpty());
    }

    @Test
    void findsNoRowToLockForAnUnknownId() {
        // A missing update or delete target must not produce a placeholder entity.
        assertTrue(repository.findByIdForUpdate(Integer.MAX_VALUE).isEmpty());
    }

    @Test
    void packagedSchemaCreatesTheExpectedTable() throws SQLException {
        // Run the MySQL setup script on a fresh compatible database and check its generated columns.
        try (var connection = DriverManager.getConnection("jdbc:h2:mem:payroll_schema;MODE=MySQL", "sa", "")) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/payroll-schema.sql"));
            try (var statement = connection.createStatement()) {
                statement.executeUpdate("INSERT INTO employee_payroll (employee_name, salary) VALUES ('Mira', 41000)");
                try (var rows = statement.executeQuery("SELECT employee_id, employee_name, salary FROM employee_payroll")) {
                    assertTrue(rows.next());
                    assertEquals(1, rows.getInt("employee_id"));
                    assertEquals("Mira", rows.getString("employee_name"));
                    assertEquals(41_000L, rows.getLong("salary"));
                }
            }
        }
    }
}
