# API Reference — Banking Transaction API

Base URL: `http://localhost:8080`

All request/response bodies are JSON. Endpoints under `/api/accounts/**` and `/api/transactions/**` require a JWT in the `Authorization` header:

```
Authorization: Bearer <token>
```

---

## Auth

### Register
`POST /api/auth/register`

**Auth required:** No

**Request body**
```json
{
  "username": "tanmaya",
  "email": "tanmaya@example.com",
  "password": "pass123"
}
```

| Field | Type | Rules |
|---|---|---|
| username | string | required |
| email | string | required, valid email format |
| password | string | required |

**Success response** — `201 Created`
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "tanmaya",
  "role": "ROLE_USER"
}
```

**Error responses**
| Status | Cause |
|---|---|
| 400 | Validation failed (missing/invalid field) |
| 409 | Username already taken / Email already registered |

---

### Login
`POST /api/auth/login`

**Auth required:** No

**Request body**
```json
{
  "username": "tanmaya",
  "password": "pass123"
}
```

**Success response** — `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "tanmaya",
  "role": "ROLE_USER"
}
```

**Error responses**
| Status | Cause |
|---|---|
| 400 | Validation failed |
| 401 | Invalid username or password |

---

## Accounts

### Open account
`POST /api/accounts`

**Auth required:** Yes (ROLE_USER or ROLE_ADMIN)

Opens a new account for the currently logged-in user (identity taken from the JWT, not the request body). Starting balance is always `0.00`.

**Request body:** none

**Success response** — `201 Created`
```json
{
  "id": 1,
  "accountNumber": "4827193650",
  "ownerUsername": "tanmaya",
  "balance": 0.00
}
```

---

### List my accounts
`GET /api/accounts/me`

**Auth required:** Yes

Returns every account owned by the logged-in user.

**Success response** — `200 OK`
```json
[
  {
    "id": 1,
    "accountNumber": "4827193650",
    "ownerUsername": "tanmaya",
    "balance": 5000.00
  }
]
```

---

### Get account by number
`GET /api/accounts/{accountNumber}`

**Auth required:** Yes

| Path param | Type | Description |
|---|---|---|
| accountNumber | string | 10-digit account number |

**Success response** — `200 OK`
```json
{
  "id": 1,
  "accountNumber": "4827193650",
  "ownerUsername": "tanmaya",
  "balance": 5000.00
}
```

**Error responses**
| Status | Cause |
|---|---|
| 404 | Account not found |

---

## Transactions

### Deposit
`POST /api/transactions/{accountNumber}/deposit`

**Auth required:** Yes

**Request body**
```json
{ "amount": 5000 }
```

| Field | Type | Rules |
|---|---|---|
| amount | decimal | required, must be > 0 |

**Success response** — `200 OK`
```json
{
  "id": 10,
  "type": "DEPOSIT",
  "amount": 5000.00,
  "fromAccountNumber": null,
  "toAccountNumber": "4827193650",
  "timestamp": "2026-08-18T10:15:30",
  "status": "SUCCESS"
}
```

**Error responses**
| Status | Cause |
|---|---|
| 400 | Amount missing or ≤ 0 |
| 404 | Account not found |

---

### Withdraw
`POST /api/transactions/{accountNumber}/withdraw`

**Auth required:** Yes

**Request body**
```json
{ "amount": 1000 }
```

**Success response** — `200 OK`
```json
{
  "id": 11,
  "type": "WITHDRAWAL",
  "amount": 1000.00,
  "fromAccountNumber": "4827193650",
  "toAccountNumber": null,
  "timestamp": "2026-08-18T10:20:05",
  "status": "SUCCESS"
}
```

**Error responses**
| Status | Cause |
|---|---|
| 400 | Amount missing or ≤ 0 |
| 400 | Insufficient balance |
| 404 | Account not found |

---

### Transfer
`POST /api/transactions/{accountNumber}/transfer`

**Auth required:** Yes

Transfers money from the account in the path to `toAccountNumber` in the body. Both account updates and the transaction record are committed atomically — if either fails, the whole operation rolls back.

**Request body**
```json
{
  "toAccountNumber": "9081726354",
  "amount": 1000
}
```

| Field | Type | Rules |
|---|---|---|
| toAccountNumber | string | required |
| amount | decimal | required, must be > 0 |

**Success response** — `200 OK`
```json
{
  "id": 12,
  "type": "TRANSFER",
  "amount": 1000.00,
  "fromAccountNumber": "4827193650",
  "toAccountNumber": "9081726354",
  "timestamp": "2026-08-18T10:25:40",
  "status": "SUCCESS"
}
```

**Error responses**
| Status | Cause |
|---|---|
| 400 | Amount missing or ≤ 0 |
| 400 | Source and destination account are the same |
| 400 | Insufficient balance |
| 404 | Source or destination account not found |

---

### Transaction history
`GET /api/transactions/{accountNumber}/history`

**Auth required:** Yes

Returns all transactions where the account was either the source or destination, most recent first.

**Success response** — `200 OK`
```json
[
  {
    "id": 12,
    "type": "TRANSFER",
    "amount": 1000.00,
    "fromAccountNumber": "4827193650",
    "toAccountNumber": "9081726354",
    "timestamp": "2026-08-18T10:25:40",
    "status": "SUCCESS"
  },
  {
    "id": 10,
    "type": "DEPOSIT",
    "amount": 5000.00,
    "fromAccountNumber": null,
    "toAccountNumber": "4827193650",
    "timestamp": "2026-08-18T10:15:30",
    "status": "SUCCESS"
  }
]
```

**Error responses**
| Status | Cause |
|---|---|
| 404 | Account not found |

---

## Error response format

All errors (from `GlobalExceptionHandler`) share this shape:

```json
{
  "timestamp": "2026-08-18T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Insufficient balance in account 4827193650",
  "path": "/api/transactions/4827193650/withdraw",
  "validationErrors": null
}
```

For validation failures (`400`), `validationErrors` is populated per field instead of a single message:

```json
{
  "timestamp": "2026-08-18T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/auth/register",
  "validationErrors": {
    "email": "Email must be valid",
    "password": "Password is required"
  }
}
```

## Status code summary

| Code | Meaning |
|---|---|
| 200 | Success |
| 201 | Resource created (register, open account) |
| 400 | Validation error / insufficient balance / bad request |
| 401 | Invalid credentials |
| 404 | Resource not found |
| 409 | Duplicate username/email |
| 500 | Unexpected server error |