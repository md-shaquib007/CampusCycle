# CampusCycle – Student Marketplace & Barter Exchange Platform

![Build Status](https://img.shields.io/badge/build-passing-brightgreen) ![Java](https://img.shields.io/badge/java-21-orange) ![Servlets](https://img.shields.io/badge/servlet-4.0.1-blue) ![PostgreSQL](https://img.shields.io/badge/postgresql-15-blue) ![License](https://img.shields.io/badge/license-MIT-green) ![Vercel](https://img.shields.io/badge/vercel-live-black) ![Docker](https://img.shields.io/badge/docker-ready-blue)

**Tagline:** *Reuse. Exchange. Save Money. Build a Sustainable Campus.*

🌐 **Live Demo:** [https://campus-cycle-q556.vercel.app/](https://campus-cycle-q556.vercel.app/)

![CampusCycle Marketplace Preview](docs/preview.png)

CampusCycle is a college-exclusive marketplace where verified students can **sell**, **buy**, **donate**, or **barter** items securely. Unlike traditional marketplaces, it encourages a circular campus economy through barter exchanges, donations, and sustainability tracking.

---

## 🔑 Test Credentials & Role Permissions

The application includes pre-seeded roles for campus administrators and student traders:

| Role | Email | Password | Permissions & Walkthrough Scope |
|---|---|---|---|
| **ADMIN** | `admin@college.edu` | `admin123` | **Campus Administration:** Moderate marketplace listings, approve student college verifications, resolve spam/fraud reports, and review environmental sustainability metrics. |
| **STUDENT** | `rohan@college.edu` | `admin123` | **Marketplace Participant:** Post listings (Sell / Barter / Donate / Buy Request), propose 1:1 item barter trades, connect with sellers via direct WhatsApp chat, and claim free student donations. |

> 💡 **Live Interactive Demo:** The live Vercel deployment features client-side persistence and sample listings across textbooks, calculators, dorm furniture, bicycles, and electronics. Evaluators can filter by category, submit barter trade offers, post new items, and test the `/api/health` JSON probe live.

---

## 💼 Resume Highlights (Why This Project Stands Out)

- **Pure Java MVC Architecture:** Engineered with high-performance Java Servlets, JSP/JSTL views, and Data Access Object (DAO) patterns without bulky third-party bloat.
- **Barter Engine & State Machine:** Implemented asynchronous item-for-item exchange workflows (`PENDING` ➔ `ACCEPTED` / `REJECTED`) with transactional safety.
- **Sustainability Metrics:** Tracks campus carbon footprint reduction, student monetary savings, and cubic meters of landfill diverted in real-time.
- **Secure Persistence:** BCrypt password salting and hashing, parameterized SQL queries preventing SQL injection, and automated schema migration scripts.

---

## Barter Exchange Architecture

```mermaid
sequenceDiagram
    autonumber
    actor StudentA as Student A (Proposer)
    participant App as CampusCycle Web App
    participant DB as PostgreSQL DB
    actor StudentB as Student B (Item Owner)

    StudentA->>App: Submits Barter Proposal (Offers Item A for Item B)
    App->>DB: Save Proposal (Status: PENDING)
    App-->>StudentB: Notify via Chat / Proposal Dashboard
    alt Proposal Accepted
        StudentB->>App: Accept Proposal
        App->>DB: Update Proposal (Status: ACCEPTED) & Update Listings
        App-->>StudentA: Reveal Contact Details & Exchange Instructions
    else Proposal Rejected
        StudentB->>App: Reject Proposal
        App->>DB: Update Proposal (Status: REJECTED)
    end
```

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Backend** | Java Servlets (Java 21), Session-based Auth, JDBC |
| **View Engine** | JSP + JSTL, CSS3, JavaScript |
| **Database** | PostgreSQL (Neon / Docker) |
| **Architecture** | MVC + Data Access Object (DAO) Pattern |
| **Testing** | JUnit 5, Mockito, Surefire, H2 (In-Memory) |
| **Containers & Deployment** | Docker Multi-Stage, Docker Compose, Tomcat 9, Vercel (`vercel.json`) |

---

## Features

- **Listing Types** – **Sell**, **Buy Request**, **Barter Exchange**, **Donation Corner**
- **Barter Engine** – Item-for-item trade proposal workflow
- **Sustainability Dashboard** – Tracks money saved, items reused, and waste prevented
- **Student Verification** – Session auth with BCrypt password hashing
- **Admin Moderation** – Report flagging and listing moderation

---

## Setup & Deployment

### Option 1: Vercel Deployment (Static Web Assets)

CampusCycle includes a custom `vercel.json` for web asset hosting on Vercel:

1. Import the repository into [Vercel Dashboard](https://vercel.com/new).
2. Set Root Directory to `CampusCycle`.
3. Deploy!

### Option 2: Docker Compose (Full Stack Tomcat + PostgreSQL)

Run application and PostgreSQL container with 1 command:

```bash
docker compose up --build -d
```
Access at `http://localhost:10000/`.

### Option 3: Local Manual Setup

#### 1. Database
Run `sql/schema.sql` on your local PostgreSQL database.

#### 2. Configuration
`DBConnection` automatically detects environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`). Set environment variables:
```bash
export DB_URL="jdbc:postgresql://localhost:5432/campuscycle"
export DB_USER="postgres"
export DB_PASSWORD="your_password"
```

#### 3. Build & Test
```bash
mvn clean test package
```
Deploy `target/campuscycle.war` to Apache Tomcat 9/10.

---

## Testing

Run unit tests locally:

```bash
mvn test
```

Test coverage includes:
- `ListingTest`: Free item rules (`DONATE` / price = 0) & property getters/setters.
- `PasswordUtilTest`: BCrypt password hashing & verification.
- `DBConnectionTest`: Connection pool configuration & error handling.
- `TokenUtilTest`: Token generation logic.

---

## License

Educational / Portfolio project under MIT License.
