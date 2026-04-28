# Loan Origination System

This is a Spring Boot backend application that simulates loan application processing.
It focuses on concurrent processing, agent-based review flow, and clean system design.

---

## Overview

* Accept loan applications through REST APIs
* Process loans asynchronously using a thread pool
* Apply system rules to approve, reject, or send for review
* Assign under-review loans to agents
* Support agent-manager hierarchy
* Send mock notifications (logs)
* Provide APIs for monitoring and reporting

---

## Tech Stack

* Java 21
* Spring Boot
* Spring Data JPA
* MySQL
* Maven

---

## Setup Instructions
Requires MySQL running on localhost:3306
### 1. Create database

```sql
CREATE DATABASE los;
```

### 2. Configure database

Update `src/main/resources/application.properties` if needed:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Mac/Linux:

```bash
./mvnw spring-boot:run
```

### 4. Base URL

```
http://localhost:8080
```

---

## Notes

A `DataSeeder` class is included to insert sample agents for testing.
It can be removed or restricted to a development profile if not required.

---

## APIs

### Submit Loan

`POST /api/v1/loans`

```json
{
  "customer_name": "Pratheeksh B",
  "customer_phone": "9535416976",
  "loan_amount": 250000,
  "loan_type": "PERSONAL"
}
```

Loan types:

* PERSONAL
* HOME
* AUTO
* BUSINESS

---

### Agent Decision

`PUT /api/v1/agents/{agent_id}/loans/{loan_id}/decision`

```json
{
  "decision": "APPROVE"
}
```

Decisions:

* APPROVE
* REJECT

---

### Loan Status Count

`GET /api/v1/loans/status-count`

---

### Top Customers

`GET /api/v1/customers/top`

Returns the top 3 customers with the highest number of approved loans.

---

### Fetch Loans (Pagination)

`GET /api/v1/loans?status=UNDER_REVIEW&page=0&size=10`

* `status` is optional
* supports pagination

---

## Loan Processing Flow

1. Loan is created with status `APPLIED`

2. Background workers pick the loan and mark it as `PROCESSING`

3. System waits for a short delay (simulating checks)

4. Based on rules:

    * Approved → `APPROVED_BY_SYSTEM`
    * Rejected → `REJECTED_BY_SYSTEM`
    * Needs review → `UNDER_REVIEW`

5. If under review:

    * Assigned to an agent
    * Agent and manager are notified
    * Agent makes the final decision

---

## Loan Statuses

* APPLIED
* PROCESSING
* APPROVED_BY_SYSTEM
* REJECTED_BY_SYSTEM
* UNDER_REVIEW
* APPROVED_BY_AGENT
* REJECTED_BY_AGENT

---

## System Rules

* Loan amount > 1,000,000 → Rejected
* Home loan or amount > 500,000 → Under review
* Otherwise → Approved

---

## Thread Safety

* Loans are selected using database locking
* Status is updated from `APPLIED` to `PROCESSING` within a transaction
* This prevents multiple threads from processing the same loan

---

## Running Tests

```powershell
.\mvnw.cmd test
```

---

## Postman Collection

Import:

```
postman/loan-origination-system.postman_collection.json
```
## Submission
GitHub:  
https://github.com/PratheekshB/loan-origination-system
