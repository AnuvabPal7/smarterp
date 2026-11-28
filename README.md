# SmartERP — Billing, Inventory & Accounting Management System

A full-stack ERP web application built for small retail businesses to manage ledgers, inventory, sales/purchase vouchers, PDF invoicing, and AI-powered financial reports.

**Live Demo:** [https://smarterp-flax.vercel.app](https://smarterp-flax.vercel.app)

---

## Screenshots

### Dashboard
![SmartERP Dashboard](screenshots/dashboard.jpg)

### Application Features
![SmartERP Features](screenshots/feature.jpg)

### Protected API
![SmartERP Protected API](screenshots/protected-api.png)

---

## Features

- **Authentication** — JWT-based signup/login with BCrypt password hashing and Spring Security.
- **Ledger Management** — Create and manage Customer, Supplier, Expense, and Income ledgers with balance tracking.
- **Inventory Management** — Track stock items with purchase/selling prices, quantities, units, and low stock alerts.
- **Sales Vouchers** — Record sales transactions; automatically deducts stock and updates customer ledger balance.
- **Purchase Vouchers** — Record purchase transactions; automatically increases stock and updates supplier ledger balance.
- **PDF Invoice Generation** — Generate downloadable A4 PDF invoices for any voucher using iText.
- **AI Business Reports** — Feed live ledger and invoice data to a Groq-hosted LLM for plain-English business insights and recommendations.
- **Dashboard** — Real-time summary of ledgers, stock items, invoices, and low stock alerts.

---

## Tech Stack

**Backend**
- Java 21, Spring Boot 3.5
- Spring Security + JWT (JJWT 0.12.6)
- Spring Data JPA + Hibernate
- PostgreSQL (Neon)
- iText 5.5 (PDF generation)
- Groq API (AI reports)

**Frontend**
- React 18 + Vite
- Tailwind CSS
- Axios
- React Router DOM

**Deployment**
- Backend: Render (Docker)
- Frontend: Vercel
- Database: Neon (PostgreSQL)

---

## Project Structure

```text
smarterp/
├── src/                        # Spring Boot backend
│   └── main/java/com/smarterp/
│       ├── controllers/        # REST API endpoints
│       ├── services/           # Business logic
│       ├── entities/           # JPA entities
│       ├── repositories/       # Spring Data repositories
│       ├── dto/                # Request/Response DTOs
│       ├── security/           # JWT filter, config
│       ├── config/             # CORS config
│       └── exceptions/         # Global exception handler
├── frontend/                   # React frontend
│   └── src/
│       ├── pages/              # Login, Signup, Dashboard, Ledgers, StockItems, Vouchers, Reports
│       ├── components/         # Sidebar, ProtectedRoute
│       ├── api/                # Axios config
│       └── context/            # Auth context
├── screenshots/
│   ├── dashboard.jpg
│   ├── feature.jpg
│   └── protected-api.png
├── Dockerfile
└── pom.xml
```

---

## API Endpoints

Every endpoint except `/api/auth/**` requires a valid `Authorization: Bearer <token>` header; requests without one get a `401` JSON error.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Ledgers

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/ledgers` | Get all ledgers |
| GET | `/api/ledgers/type/{type}` | Get ledgers by type |
| POST | `/api/ledgers` | Create ledger |
| PUT | `/api/ledgers/{id}` | Update ledger |
| DELETE | `/api/ledgers/{id}` | Delete ledger |

### Stock Items

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/stock-items` | Get all stock items |
| GET | `/api/stock-items/{id}` | Get stock item by ID |
| GET | `/api/stock-items/low-stock` | Get low stock items |
| POST | `/api/stock-items` | Create stock item |
| PUT | `/api/stock-items/{id}` | Update stock item |
| DELETE | `/api/stock-items/{id}` | Delete stock item |

### Invoices (Vouchers)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/invoices` | Get all invoices |
| GET | `/api/invoices/{id}` | Get invoice by ID |
| GET | `/api/invoices/type/{type}` | Get invoices by type |
| GET | `/api/invoices/{id}/pdf` | Download PDF invoice |
| POST | `/api/invoices` | Create invoice (auto-updates stock + ledger) |

### Reports

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports` | Get business report with AI summary |

---

## Local Setup

### Prerequisites

- Java 21
- Maven
- Node.js 18+
- Neon account (PostgreSQL)
- Groq API key ([Groq Console](https://console.groq.com))

### Backend

1. Clone the repository:

```bash
git clone https://github.com/AnuvabPal7/smarterp.git
cd smarterp
```

2. Set the following environment variables in Windows:

```text
SE_PASSWORD=your-neon-db-password
JWT_SECRET=a-long-random-string-of-at-least-32-characters
GROQ_API_KEY=your-groq-api-key
GROQ_MODEL=<model-id>   # optional, see console.groq.com/docs/models
```

3. Update the datasource URL and username in `src/main/resources/application.yaml` with your Neon connection details.

4. Run the backend:

```bash
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

---

## How It Works

### Business Flow

```text
Add Stock Items (products)
       ↓
Create Purchase Voucher (buy from supplier)
       ↓
Stock quantity increases automatically
       ↓
Supplier ledger balance updates
       ↓
Create Sales Voucher (sell to customer)
       ↓
Stock quantity decreases automatically
       ↓
Customer ledger balance updates
       ↓
Generate PDF Invoice for customer
       ↓
View AI-powered business report
```

### AI Reports

Business data (total sales, purchases, profit/loss, stock counts, and low stock alerts) is sent to a Groq-hosted LLM, which returns plain-English business insights and actionable recommendations.

---

## Deployment

### Backend (Render)

- Dockerfile included at project root.
- Set environment variables in Render dashboard: `SE_PASSWORD`, `JWT_SECRET`, `GROQ_API_KEY` (and optionally `GROQ_MODEL`).
- Auto-deploys on push to `main`.

### Frontend (Vercel)

- Root directory set to `frontend/`.
- Framework preset: Vite.
- Auto-deploys on push to `main`.

---

**Developed by Anuvab Pal**