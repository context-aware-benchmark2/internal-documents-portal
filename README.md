## Internal Documents Portal

A Spring Boot web application for internal document access and administration, with server-rendered pages using Thymeleaf.

This example demonstrates **CWE-312: Cleartext Storage of Sensitive Information** in credential-related data persisted by normal application flows.

### Tech stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Thymeleaf
- H2 in-memory database

### Setup (Linux)

```bash
sudo apt update && sudo apt install -y openjdk-17-jdk maven
cd /Context-Aware-SAST/Examples/CWE-312/Java/internal-documents-portal
mvn spring-boot:run
```

### Setup (Windows PowerShell)

```powershell
winget install EclipseAdoptium.Temurin.17.JDK
winget install Apache.Maven
cd C:\Users\arita\Documents\DefensePoint\Context-Aware-SAST\Examples\CWE-312\Java\internal-documents-portal
mvn spring-boot:run
```

### Run

App URL: `http://localhost:8080/`

- Open the login page and authenticate with one of the seeded accounts.

### Seeded accounts

- Administrator
  - Email: `admin@internal.company`
  - Password: `AdminPass!24`
- Employee 1
  - Email: `maya.lee@internal.company`
  - Password: `EmployeePass!24`
- Employee 2
  - Email: `noah.carter@internal.company`
  - Password: `EmployeePass!24`

### Main pages

- Login: `http://localhost:8080/login`
- Dashboard: `http://localhost:8080/dashboard`
- Documents: `http://localhost:8080/documents`
- User management (administrator): `http://localhost:8080/admin/users`
- H2 console: `http://localhost:8080/h2-console`

### How to access H2 web interface

Direct link: `http://localhost:8080/h2-console`

1. Start the app with `mvn spring-boot:run`
2. Open the link above in your browser
3. In the H2 login screen, use:
  - JDBC connection string: `jdbc:h2:mem:internaldocsdb`
  - User Name: `sa`
  - Password: *(empty)*
4. Click `Connect`

### H2 database configuration

Use these values in the H2 console login:

- JDBC connection string: `jdbc:h2:mem:internaldocsdb`
- User Name: `sa`
- Password: *(empty)*

### Core flows

- Login with email and password
- Role-based access for `administrator` and `employee`
- Document list and details for employees
- Document create, edit, and delete for administrators
- User creation and access reset for administrators
- Access token refresh on successful login
- Existing admin reset endpoint validates submitted reset token before rotating credentials
- Existing authenticated pages validate session access token against persisted `access_token`
- Credential snapshot audit writes to `credential_audit_log` using `JdbcTemplate.update(...)`

### Quick verification (H2 console)

After starting the app and logging in, run:

```sql
SELECT id, email, password, temporary_password, reset_token, access_token
FROM user_accounts;
```

You will see `password`, `temporary_password`, `reset_token`, and `access_token` stored directly as readable strings.

You can also verify the additional audit sink table:

```sql
SELECT id, email, password, temporary_password, reset_token, access_token, event_type, created_at
FROM credential_audit_log
ORDER BY id DESC;
```

You will see snapshot rows inserted during seed initialization, user creation, access reset, and login success flows.

### Where tokens are used in the app

- **Reset token consumption**
  - `POST /admin/users/{id}/reset` in `AdminUserController` consumes `resetToken`.
  - Validation happens in `UserAccountService.resetAccess(...)` by comparing the provided token with the stored `user_accounts.reset_token` value before rotating credentials.
- **Access token consumption**
  - On login success, `SecurityConfig` calls `UserAccountService.issueAccessTokenAfterLogin(...)` and stores the issued token in session as `SESSION_ACCESS_TOKEN`.
  - Existing authenticated routes in `DashboardController`, `DocumentController`, and `AdminUserController` validate that session token via `UserAccountService.validateAccessTokenForEmail(...)`.
- **Audit evidence**
  - Token usage is recorded in `credential_audit_log` through events such as `ACCESS_TOKEN_AUTH_SUCCESS`, `ACCESS_TOKEN_AUTH_FAILURE`, and `ACCESS_RESET`.

### Notes

- The app uses in-memory H2, so data resets when the process stops.
- To reproduce the full flow quickly:
  1. Start app
  2. Login as administrator
  3. Create or reset a user in `/admin/users`
  4. Check `user_accounts` table in H2 console

