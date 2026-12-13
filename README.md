# CampusCycle – Student Marketplace & Barter Exchange Platform

![Build Status](https://img.shields.io/badge/build-passing-brightgreen) ![Java](https://img.shields.io/badge/java-21-orange) ![Servlets](https://img.shields.io/badge/servlet-4.0.1-blue) ![PostgreSQL](https://img.shields.io/badge/postgresql-neon-blue) ![License](https://img.shields.io/badge/license-MIT-green) ![Vercel](https://img.shields.io/badge/vercel-live-black) ![Render](https://img.shields.io/badge/render-tomcat9-46E3B7)

**Reuse. Exchange. Save Money. Build a Sustainable Campus.**

- **Vercel Marketplace + Offline Demo App:** [https://campuscycle-six.vercel.app/](https://campuscycle-six.vercel.app/) *(also proxies `/api/*` and SSR servlet routes to Render)*
- **Render Full-Stack Java WAR App (Tomcat 9 + Neon PostgreSQL):** [https://campuscycle-5m5g.onrender.com/](https://campuscycle-5m5g.onrender.com/)
- **Live PostgreSQL Health Endpoint:** [https://campuscycle-5m5g.onrender.com/api/health](https://campuscycle-5m5g.onrender.com/api/health) (proxied at `/api/health` on Vercel)

![CampusCycle Marketplace Preview](docs/preview.png)

CampusCycle is a college-exclusive circular marketplace where verified students **buy**, **sell**, **donate**, and **barter** textbooks, calculators, dorm essentials, and lab gear safely while tracking reuse and sustainability impact.

---

## Test Credentials & Role Permissions

Both the **Render PostgreSQL database** (auto-seeded at startup via `SeedDataListener`) and the **Vercel Offline Demo Portal** (`Sign In / Demo`) share matching roles and workflows:

| Environment | Role | Email | Password | Capabilities |
|---|---|---|---|---|
| **Render Live DB & Vercel Demo** | **ADMIN** | `admin@college.edu` | `admin123` | **Admin Moderation Console:** Approve or reject pending student listings, verify/suspend/unsuspend student accounts, resolve abuse reports, and inspect marketplace sustainability stats. |
| **Render Live DB & Vercel Demo** | **STUDENT** | `rohan@college.edu` | `admin123` | **Student Portal:** Post Sell/Barter/Donate/Buy Wanted listings, toggle Wishlist items, submit 1:1 Barter proposals with fair-value `$` calculator, report listings, claim free donations, and chat via WhatsApp. |
| **Vercel Offline Demo (1-Click)** | **ADMIN** | `admin@campus.edu` | `Admin@123` | Same Admin moderation workflows via **Quick Demo Sign-In → Admin Moderator** or manual login. |
| **Vercel Offline Demo (1-Click)** | **STUDENT** | `student@campus.edu` | `Test@123` | Same Student marketplace workflows via **Quick Demo Sign-In → Student Demo** (plus full student self-registration persisted in `localStorage`). |

> **Dual Architecture (Vercel + Render):** Opening `/` on Vercel loads an instantaneous SPA marketplace with automatic backend fallback (`campuscycle_demo_v1` + `campuscycle_listings` in `localStorage`), while clicking **Live Java App** (`/home`), **API Status** (`/api/health`), or visiting Render directly serves the live Tomcat 9 JSP + PostgreSQL backend.

---

## Barter Exchange & Moderation Architecture

```mermaid
sequenceDiagram
    autonumber
    actor StudentA as Student A (Proposer)
    participant App as CampusCycle App (Tomcat 9 / Vercel SPA)
    participant DB as PostgreSQL (Neon) / localStorage Demo
    actor Admin as Campus Admin Moderator

    StudentA->>App: Register / Login & Post Listing
    App->>DB: Save Listing & Hash Password (BCrypt)
    Admin->>App: Open Admin Moderation Queue
    Admin->>DB: Approve Pending Listing / Verify Student / Resolve Report
    StudentA->>App: Submit Barter Proposal ($ Fair-Value Diff)
    App->>DB: Store Barter Offer (PENDING -> ACCEPTED / REJECTED)
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Backend** | Java 21, Java Servlets 4.0.1, JSP + JSTL, JDBC, Apache Tomcat 9 |
| **Security** | BCrypt password hashing (`jbcrypt`), session-based `AuthFilter` & `AdminFilter`, `SecurityHeadersFilter` |
| **Database** | PostgreSQL (Neon serverless in production; auto-seeded by `@WebListener SeedDataListener`), H2 in-memory DB for tests |
| **Frontend (Vercel + SSR)** | Responsive HTML5/CSS3/JS Marketplace SPA + Offline Demo Engine, JSP/JSTL views (`/WEB-INF/jsp/*`) |
| **Testing & Containers** | JUnit 5, Mockito, Python Playwright E2E, Multi-stage `Dockerfile`, Docker Compose, Vercel (`vercel.json`) |

---

## Features & Endpoints

- **Marketplace Categories & Filters:** Browse, Search, Sort (Lowest/Highest Price), and filter by **Barter Exchange**, **For Sale**, **Free / Donate**, and **Buying Wanted**.
- **Interactive Barter Calculator:** Estimates fair-value cash top-up difference before submitting barter proposals (`Propose Trade`).
- **Role-Scoped Portal (`/home`, `/listings`, `/login`, `/register`, `/admin/dashboard`, `/sustainability`):**
  - Student Wishlist, Barter Offers, My Listings, and Abuse Reporting.
  - Admin Moderation Queue (Approve/Reject listings), User Directory (Verify/Suspend/Unsuspend), and Report Resolution.
- **Health Telemetry (`/api/health`, `/api/live`):** Real-time PostgreSQL connectivity and JVM memory JSON endpoint.

---

## Setup & Deployment

### Environment Variables (`DBConnection` & `AppConfig`)

| Variable | Description |
|---|---|
| `DB_URL` / `dbUrl` | PostgreSQL URI (`postgresql://user:pass@host/db?sslmode=require`) or `jdbc:postgresql://...` |
| `DB_USER` / `dbUsername` | Database username (optional when embedded in `postgresql://` URI) |
| `DB_PASSWORD` / `dbPassword` | Database password |
| `PORT` | Tomcat HTTP port (`10000` default in container) |

### Option 1: Docker / Render (Full-Stack Tomcat 9 WAR)

Builds `campuscycle.war` into `/usr/local/tomcat/webapps/ROOT.war`:

```bash
docker compose up --build -d
```

### Option 2: Vercel (`vercel.json`)

Serves `src/main/webapp/` static UI + offline demo engine at `/`, and proxies `/api/*`, `/home`, `/listings`, `/listing`, `/login`, `/register`, `/admin/*`, and `/sustainability` directly to `https://campuscycle-5m5g.onrender.com/`.

### Option 3: Local Build & Database

1. Optionally apply `sql/schema.sql` to PostgreSQL (or let `SeedDataListener` populate initial `ADMIN`, `STUDENT`, and 4 sample listings on an initialized schema).
2. Configure `db.properties` or set `DB_URL` / `DB_USER` / `DB_PASSWORD`.
3. Build WAR:
   ```bash
   mvn clean test package
   ```

---

## Testing

Run the Maven JUnit 5 suite locally:

```bash
mvn test
```

Verified **11/11 tests passing** across:
- `ListingTest`
- `BarterAndListingServiceTest`
- `ListingAndTokenApiContractTest`
- `DBConnectionTest`
- `PasswordUtilTest`
- `TokenUtilTest`

---

## License

MIT License – Built for full-stack Java portfolio evaluation.
