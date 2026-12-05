<!--
Documents the Spring profiles, required MySQL schema and environment variables, and local test command.
-->
# EmployeePayrollApp

## Run the application

Create a MySQL database named `payroll_service` and run [the payroll schema](src/main/resources/db/payroll-schema.sql) in it. Grant the application user permission to select, insert, update, and delete rows in the `employee_payroll` table. Set the connection variables in the same environment that launches Maven.

<!-- Keep real database credentials in the launch environment. -->
| Variable | Example or purpose |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/payroll_service` |
| `DB_USERNAME` | Your MySQL application user |
| `DB_PASSWORD` | The password for that user |
| `SPRING_PROFILES_ACTIVE` | Optional. Use `dev` (default), `staging`, or `prod`. |
| `PAYROLL_LOG_FILE` | Optional override for the `prod` log file. |

Use Java 21. Run `./mvnw spring-boot:run` on macOS or Linux, or `.\mvnw.cmd spring-boot:run` in PowerShell.

## Run the tests

Run `./mvnw test` or `.\mvnw.cmd test`. The automated tests use the `test` profile with H2.
