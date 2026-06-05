# Utility Billing System Backend

Spring Boot backend for the WASAC/REG integrated utility billing situation. The system manages users, customers, meters, meter readings, tariff versions, postpaid bills, payments, and notification messages.

## Technology

- Java 21
- Spring Boot 3.3.5
- Spring Data JPA / Hibernate
- Spring Security with JWT
- PostgreSQL
- Swagger UI / OpenAPI

## Run

Create the PostgreSQL database first:

```sql
CREATE DATABASE wasac_billing;
```

Default database settings are in `src/main/resources/application.yml`:

```text
url: jdbc:postgresql://localhost:5432/wasac_billing
username: postgres
password: olga
```

Run on the default port:

```powershell
java -jar target\utility-billing-system-1.0.0.jar
```

Run on another port, for example 8081:

```powershell
java -jar target\utility-billing-system-1.0.0.jar --server.port=8081
```

Open Swagger UI:

```text
http://localhost:8001/swagger-ui.html
```

If using port 8081:

```text
http://localhost:8081/swagger-ui.html
```

## Seeded Users

The application seeds these users when it starts:

| Role | Email | Password |
| --- | --- | --- |
| ROLE_ADMIN | admin@wasac.rw | Admin@123 |
| ROLE_OPERATOR | operator@wasac.rw | Operator@123 |
| ROLE_FINANCE | finance@wasac.rw | Finance@123 |

## Smoke Test

Start the application, then run:

```powershell
.\smoke-test.ps1
```

The smoke test is already configured for:

```text
http://localhost:8001
```

If you change the server port, update `$base` inside `smoke-test.ps1`.

## Task Coverage

| Task | Implementation |
| --- | --- |
| Task 1: User Management and JWT | Signup/login, BCrypt passwords, JWT auth, role-based authorization, active/inactive status, phone country code default `+250`, 8+ character password with uppercase, lowercase, number, and symbol. |
| Task 2: Customer and Meter Management | Customer CRUD, unique national ID, active/inactive status, one or more meters per customer, unique meter number, water/electricity meter type, installation date validation. |
| Task 3: Meter Reading Management | Operator reading capture, active meter check, current reading greater than previous reading, only one reading per meter per month/year. |
| Task 4: Tariff, Tax, and Penalty | Admin tariff configuration, flat or tiered tariffs, service charge, VAT, penalty percentage, tariff versioning, future billing-cycle effective dates. |
| Task 5: Payment Processing | Bill reference payments, payment amount/method/date, partial and full payments, outstanding balance update, bill marked PAID when balance is zero. |
| Task 6: Database Routines and Messaging | PostgreSQL trigger on bill generation, trigger on full payment, stored procedure with explicit cursor for late penalties. |

## ERD

```mermaid
erDiagram
    USERS {
        bigint id PK
        string full_name
        string email UK
        string country_code
        string phone_number
        string password
        string status
        bigint customer_id FK
        instant created_at
    }

    USER_ROLES {
        bigint user_id FK
        string role
    }

    CUSTOMERS {
        bigint id PK
        string full_name
        string national_id UK
        string email
        string phone_number
        string address
        string status
        instant created_at
    }

    METERS {
        bigint id PK
        string meter_number UK
        string meter_type
        date installation_date
        string status
        bigint customer_id FK
    }

    METER_READINGS {
        bigint id PK
        bigint meter_id FK
        decimal previous_reading
        decimal current_reading
        decimal consumption
        date reading_date
        int billing_month
        int billing_year
        boolean billed
        instant created_at
    }

    TARIFFS {
        bigint id PK
        string meter_type
        int version
        string tariff_type
        decimal flat_rate_per_unit
        decimal service_charge
        decimal vat_percentage
        decimal penalty_percentage
        date effective_from
        boolean active
        instant created_at
    }

    TARIFF_TIERS {
        bigint id PK
        bigint tariff_id FK
        decimal from_unit
        decimal to_unit
        decimal rate_per_unit
    }

    BILLS {
        bigint id PK
        string bill_reference UK
        bigint customer_id FK
        bigint meter_reading_id FK
        bigint tariff_id FK
        int billing_month
        int billing_year
        decimal consumption
        decimal consumption_charge
        decimal service_charge
        decimal vat_amount
        decimal penalty_amount
        decimal total_amount
        decimal amount_paid
        decimal outstanding_balance
        string status
        string bill_type
        date generated_date
        date due_date
        instant created_at
    }

    PAYMENTS {
        bigint id PK
        bigint bill_id FK
        decimal amount_paid
        string payment_method
        date payment_date
        decimal balance_after
        instant created_at
    }

    NOTIFICATIONS {
        bigint id PK
        bigint customer_id FK
        bigint bill_id FK
        string message
        string notification_type
        boolean is_read
        instant created_at
    }

    CUSTOMERS ||--o{ METERS : owns
    METERS ||--o{ METER_READINGS : has
    CUSTOMERS ||--o{ BILLS : receives
    METER_READINGS ||--o| BILLS : generates
    TARIFFS ||--o{ TARIFF_TIERS : contains
    TARIFFS ||--o{ BILLS : prices
    BILLS ||--o{ PAYMENTS : receives
    CUSTOMERS ||--o{ NOTIFICATIONS : receives
    BILLS ||--o{ NOTIFICATIONS : creates
    USERS ||--o{ USER_ROLES : has
    CUSTOMERS ||--o| USERS : linked_account
```

## Spring Boot Flow Diagram

```mermaid
flowchart LR
    Client["Postman / Swagger UI"] --> Auth["AuthController"]
    Auth --> Jwt["JWT token"]
    Client --> Sec["Spring Security JWT Filter"]
    Jwt --> Sec
    Sec --> Controllers["REST Controllers"]
    Controllers --> Services["Service Layer"]
    Services --> Repos["Spring Data JPA Repositories"]
    Repos --> Db["PostgreSQL"]
    Db --> Triggers["DB triggers and procedure"]
    Triggers --> Notifications["Notifications"]
```

## Main API Paths

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/users`
- `POST /api/customers`
- `POST /api/meters`
- `POST /api/readings`
- `POST /api/tariffs`
- `POST /api/bills/generate`
- `POST /api/bills/{id}/approve`
- `POST /api/payments`
- `GET /api/bills/my`
- `GET /api/payments/my`
- `GET /api/notifications/customer/{customerId}`

## What To Submit

Collect/submit the whole project folder:

```text
C:\Users\RCA\Desktop\J1AVA
```

The runnable JAR is here:

```text
C:\Users\RCA\Desktop\J1AVA\target\utility-billing-system-1.0.0.jar
```

For grading/demo, include the source code, `pom.xml`, `README.md`, `smoke-test.ps1`, and the `target` JAR.
