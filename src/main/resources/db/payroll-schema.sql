/*
 * Creates the employee payroll table in the selected MySQL database.
 */
-- Assign new employee IDs in MySQL and require a name and salary for each record.
CREATE TABLE IF NOT EXISTS employee_payroll (
    employee_id INT NOT NULL AUTO_INCREMENT,
    employee_name LONGTEXT NOT NULL,
    salary BIGINT NOT NULL,
    PRIMARY KEY (employee_id)
);
