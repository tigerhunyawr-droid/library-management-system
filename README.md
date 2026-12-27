# Library Management System

Day 7 of the [30-day portfolio challenge](https://github.com/tigerhunyawr-droid) — a production-ready library management system in Java 17 + Spring Boot 3 with a React admin panel.

Manage a book catalogue, register members, issue and return books with due-date tracking, get reminders for books due soon or already overdue, and charge fines automatically when a book comes back late. An admin dashboard shows totals, active loans, overdue loans and fines collected.

## Features

- **Books** — full CRUD plus search across title, author, ISBN and category; copy counts are tracked, so a book can only be issued while a copy is free. A book with copies on loan cannot be deleted, and total copies cannot drop below the number on loan.
- **Members** — registration with unique email, update, suspend / reactivate. A suspended member cannot borrow, and each member can hold at most 5 active loans.
- **Issue / return** — issuing a book sets a 14-day due date and decrements the available copies; returning restores the copy. Returning twice is rejected.
- **Fine calculation** — Rs 10 per day late by default (configurable with `LIBRARY_FINE_PER_DAY`); on-time and early returns cost nothing.
- **Due-date reminders** — `GET /api/v1/admin/reminders` lists books due within 3 days and books already overdue, with the member's name and email. A scheduled check runs every morning at 08:00 and logs the same reminders.
- **Admin dashboard** — `GET /api/v1/admin/stats` returns totals for books, copies, members, active loans, overdue loans and fines collected.
- **API-key auth** — every `/api/**` route requires a valid `X-API-Key` header, compared in constant time. No sessions, no cookies.
- **RFC 7807 errors** — every error is a Problem Detail with `type`, `title`, `status`, `detail`, `instance`; validation errors list the offending fields.
- **Swagger UI** at `/swagger-ui.html`, health at `/actuator/health`.
- **React admin panel** — dashboard cards, book search and add, member registration, issue / return loans, overdue highlighting (see `frontend/`).

## Architecture

```
controller/   REST endpoints (Book, Member, Loan, Admin) — thin, validation only
service/      business rules: issue/return, fine calculation, reminders, admin stats
repository/   Spring Data JPA (Book, Member, Loan) — search and overdue queries
model/        JPA entities: Book, Member, Loan
filter/       API-key filter for /api/**
```

The backend never trusts the client for money or dates: the due date is computed on issue, and the fine is computed on return from the stored due date.

## Quick start

```bash
# Build and test (needs Java 17)
mvn test

# Run (H2 in-memory database)
mvn spring-boot:run
# or: java -jar target/library-management-system-1.0.0.jar
```

The API listens on `http://localhost:8080`. The dev API key is
`dev-secret-key-change-me` — set `APP_API_KEY` to change it.

### With Docker and Postgres

```bash
docker compose up
# App on :8080, Postgres on :5432
```

### Frontend (React admin panel)

```bash
cd frontend
npm install
npm run dev
# Admin panel on http://localhost:5173 (proxies /api to the backend on :8080)
```

### Production

Use the `prod` profile with Postgres:

```bash
APP_API_KEY=<a long random value>
DATABASE_URL=jdbc:postgresql://localhost:5432/library
DATABASE_USER=library
DATABASE_PASSWORD=<redacted>
SPRING_PROFILES_ACTIVE=prod
java -jar target/library-management-system-1.0.0.jar
```

## API

All endpoints require `X-API-Key: <your key>`.

### Books

```bash
# Add a book
curl -X POST http://localhost:8080/api/v1/books \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert C. Martin","isbn":"978-0132350884","category":"Programming","totalCopies":3}'

# Search (title, author, ISBN, category) — paged
curl "http://localhost:8080/api/v1/books?q=martin&page=0&size=20" -H "X-API-Key: dev-secret-key-change-me"

# Get, update, delete
curl http://localhost:8080/api/v1/books/1 -H "X-API-Key: dev-secret-key-change-me"
curl -X PUT http://localhost:8080/api/v1/books/1 -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"title":"Clean Code","author":"Robert C. Martin","isbn":"978-0132350884","category":"Programming","totalCopies":5}'
curl -X DELETE http://localhost:8080/api/v1/books/1 -H "X-API-Key: dev-secret-key-change-me"
```

### Members

```bash
curl -X POST http://localhost:8080/api/v1/members \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"name":"Taimoor","email":"taimoor@example.com","phone":"03001234567"}'

curl http://localhost:8080/api/v1/members -H "X-API-Key: dev-secret-key-change-me"

# Suspend a member (they cannot borrow until reactivated with "ACTIVE")
curl -X PATCH http://localhost:8080/api/v1/members/1/status \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"status":"SUSPENDED"}'
```

### Loans — issue and return

```bash
# Issue book 1 to member 1 (due date = today + 14 days)
curl -X POST http://localhost:8080/api/v1/loans/issue \
  -H "X-API-Key: dev-secret-key-change-me" \
  -H "Content-Type: application/json" \
  -d '{"bookId":1,"memberId":1}'

# Return it (fineAmount is 0 on time, 10 per day late)
curl -X POST http://localhost:8080/api/v1/loans/1/return -H "X-API-Key: dev-secret-key-change-me"

# List loans, filter by member or status; list overdue loans
curl "http://localhost:8080/api/v1/loans?status=ACTIVE" -H "X-API-Key: dev-secret-key-change-me"
curl http://localhost:8080/api/v1/loans/overdue -H "X-API-Key: dev-secret-key-change-me"
```

### Admin

```bash
curl http://localhost:8080/api/v1/admin/stats -H "X-API-Key: dev-secret-key-change-me"
curl http://localhost:8080/api/v1/admin/reminders -H "X-API-Key: dev-secret-key-change-me"
```

## Configuration

| Property | Env var | Default | Meaning |
| --- | --- | --- | --- |
| `library.loan-days` | `LIBRARY_LOAN_DAYS` | 14 | Days before a loan is due |
| `library.fine-per-day` | `LIBRARY_FINE_PER_DAY` | 10 | Fine per day late |
| `library.max-active-loans-per-member` | `LIBRARY_MAX_LOANS` | 5 | Max books one member can hold |
| `library.reminder-days-ahead` | `LIBRARY_REMINDER_DAYS` | 3 | "Due soon" window for reminders |
| `library.api-key` | `APP_API_KEY` | dev-secret-key-change-me | API key for `/api/**` |

## Screenshots

_Add screenshots of the admin dashboard, book list and loan list here._

## About

Built by Taimoor, a BS Software Engineering student at UCP Lahore, as part of a 30-day Java / full-stack portfolio challenge. MIT licensed.
