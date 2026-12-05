/*
 * Defines database access for employee payroll records.
 */
package com.bridgelabz.employeepayrollapp.repository;

import com.bridgelabz.employeepayrollapp.model.EmployeePayrollData;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeePayrollRepository extends JpaRepository<EmployeePayrollData, Integer> {
    // Hold a lock until update or delete commits so concurrent writers cannot change the same row midway.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select employee from EmployeePayrollData employee where employee.employeeId = :employeeId")
    Optional<EmployeePayrollData> findByIdForUpdate(@Param("employeeId") int employeeId);
}
