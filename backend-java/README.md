# ApproveIQ — Java Spring Boot Backend

REST API backend for ApproveIQ, the digital leave approval system. Built with
**Java 17, Spring Boot 3, Spring Data MongoDB, Bean Validation and Actuator**.

> Note on stack: this backend uses **Spring Data MongoDB** for persistence.
> Hibernate/JPA is for relational databases and is not used with MongoDB, so it
> is intentionally not claimed here.

## Architecture

```
Controller (REST) -> Service (business rules) -> Repository (Spring Data) -> MongoDB
                          |
                    ApprovalPolicy (pure approval-flow rules, unit tested)
```

- **Roles:** `EMPLOYEE`, `MANAGER`, `HR`
- **Approval flow:** Employee applies → Manager approves → HR approves → `APPROVED`.
  A rejection at any stage ends the request as `REJECTED`.
- **Status tracking:** employees poll `GET /api/leaves/my` (no websockets).
- **Errors:** consistent JSON from a global exception handler
  (`timestamp`, `status`, `error`, `message`).

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create user (name, email, department, role) |
| GET | `/api/users?role=MANAGER` | List users, optionally filtered by role |
| GET | `/api/users/{id}` | Get one user |
| DELETE | `/api/users/{id}` | Delete user (admin) |
| POST | `/api/leaves` | Apply for leave |
| GET | `/api/leaves/my?employeeId={id}` | My leave requests with status/history |
| GET | `/api/leaves/{id}` | One leave request |
| GET | `/api/leaves/pending?role=MANAGER` | Manager approval queue |
| GET | `/api/leaves/pending?role=HR` | HR approval queue |
| POST | `/api/leaves/{id}/approve` | Approve (body: approverId, comment) |
| POST | `/api/leaves/{id}/reject` | Reject (body: approverId, comment) |
| GET | `/api/dashboard/stats` | Totals: pending/approved/rejected, waiting queues |
| GET | `/actuator/health` | Health check |

## Run locally

Prerequisites: Java 17+, Maven, MongoDB running locally (or Docker).

```bash
# MongoDB with Docker (optional)
docker run -d -p 27017:27017 --name approveiq-mongo mongo:7

# Start the backend (port 8081)
mvn spring-boot:run
```

Configuration via environment variables: `MONGODB_URI`, `PORT`.

Docker image:

```bash
docker build -t approveiq-backend .
docker run -p 8081:8081 -e MONGODB_URI=mongodb://host.docker.internal:27017/approveiq approveiq-backend
```

## Try it with Postman

1. `POST /api/users` — create one EMPLOYEE, one MANAGER, one HR. Note their ids.
2. `POST /api/leaves` — apply as the employee.
3. `GET /api/leaves/pending?role=MANAGER` — see the request in the Manager queue.
4. `POST /api/leaves/{id}/approve` — approve as Manager, then again as HR.
5. `GET /api/leaves/my?employeeId={id}` — status is now `APPROVED` with full history.

Testing note: the project was validated with 50+ Postman test scenarios across
role-based access, approval stages and error cases; 8 critical bugs found during
testing were fixed before the final demonstration.

## Tests

```bash
mvn test
```

`ApprovalPolicyTest` covers the full flow without needing MongoDB:
Manager approve → HR pending → HR approve → APPROVED, rejection at both stages,
role checks (employee cannot approve, HR cannot skip Manager), and
already-decided requests.
