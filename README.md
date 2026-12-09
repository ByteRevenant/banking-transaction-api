# Banking Transaction API

RESTful Banking API built with Spring Boot, Spring Security, JWT, and MySQL — supports account management, deposits, withdrawals, and fund transfers with transactional data integrity, JWT-based authentication, role-based access control (RBAC), and centralized exception handling.

## Tech Stack
- Java 17
- Spring Boot 3.3 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT (jjwt 0.11.5)
- Lombok
- Maven

## Project Structure
```
com.bank.api
├── config          -> SecurityConfig
├── controller       -> AuthController, AccountController, TransactionController
├── dto              -> Request/Response DTOs
├── entity           -> User, Account, Transaction, Role, TransactionType
├── exception        -> Custom exceptions + GlobalExceptionHandler
├── repository       -> JPA repositories
├── security         -> JwtUtil, JwtAuthFilter, UserDetailsServiceImpl
└── service           -> AuthService, AccountService, TransactionService
```

## Setup

1. Create a MySQL database (or let it auto-create):
   ```
   spring.datasource.url in application.properties already has
   createDatabaseIfNotExist=true, so it will create `banking_db` automatically.
   ```

2. Update `src/main/resources/application.properties` with your MySQL username/password.

3. Run:
   ```bash
   mvn spring-boot:run
   ```

App starts on `http://localhost:8080`.

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user (default role: ROLE_USER) |
| POST | `/api/auth/login` | Login, returns JWT |

### Accounts (JWT required)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/accounts` | Open a new account for the logged-in user |
| GET | `/api/accounts/me` | List all accounts owned by the logged-in user |
| GET | `/api/accounts/{accountNumber}` | Get account details |

### Transactions (JWT required)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/{accountNumber}/deposit` | Deposit money |
| POST | `/api/transactions/{accountNumber}/withdraw` | Withdraw money |
| POST | `/api/transactions/{accountNumber}/transfer` | Transfer to another account |
| GET | `/api/transactions/{accountNumber}/history` | Transaction history for an account |

## Sample Flow (curl)

```bash
# 1. Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"tanmaya","email":"tanmaya@example.com","password":"pass123"}'

# 2. Login (copy the token from response)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tanmaya","password":"pass123"}'

# 3. Open account (replace TOKEN)
curl -X POST http://localhost:8080/api/accounts \
  -H "Authorization: Bearer TOKEN"

# 4. Deposit (replace ACC_NUMBER and TOKEN)
curl -X POST http://localhost:8080/api/transactions/ACC_NUMBER/deposit \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount": 5000}'

# 5. Transfer
curl -X POST http://localhost:8080/api/transactions/ACC_NUMBER/transfer \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"toAccountNumber": "OTHER_ACC", "amount": 1000}'

# 6. Transaction history
curl -X GET http://localhost:8080/api/transactions/ACC_NUMBER/history \
  -H "Authorization: Bearer TOKEN"
```

## Design notes (for interview defense)

- **Transactional integrity**: `deposit`, `withdraw`, and `transfer` are wrapped in `@Transactional` — if any step fails mid-way (e.g. saving the second account in a transfer), the whole operation rolls back. No half-completed transfers.
- **Optimistic locking**: `Account` has a `@Version` field, so concurrent updates to the same account are detected instead of silently overwriting each other (lost update problem).
- **RBAC**: roles are stored on `User` and mapped to Spring Security authorities (`ROLE_USER`, `ROLE_ADMIN`) via `UserDetailsServiceImpl`. `SecurityConfig` restricts `/api/accounts/**` and `/api/transactions/**` to authenticated users with those roles.
- **Stateless JWT auth**: no server-side session; `JwtAuthFilter` validates the token on every request and populates the `SecurityContext`.
- **Global exception handling**: `GlobalExceptionHandler` (`@RestControllerAdvice`) converts exceptions (not found, insufficient balance, duplicate user, validation errors) into consistent JSON error responses with proper HTTP status codes.

## What was intentionally left out (and why)

This is scoped for a fresher-level interview — kept minimal on purpose:
- No microservices / message queues — unnecessary complexity for this scope.
- No Redis caching — not needed at this data volume; would raise questions about cache invalidation you'd need to defend.
- No refresh tokens — single JWT with expiry is enough to demonstrate the concept.

If asked "how would you scale this," you can *talk about* Redis for caching account balances, read replicas for MySQL, or idempotency keys for transfers — without having built it, which is a fine answer at this level.
