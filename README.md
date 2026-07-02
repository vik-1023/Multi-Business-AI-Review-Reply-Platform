# Multi-Business AI Review Reply Platform

A production-ready SaaS application that lets multiple businesses manage customer reviews and generate AI-powered replies based on their unique brand voice, industry, and business rules.

## Architecture Overview

```
┌─────────────┐     ┌──────────────┐     ┌─────────────────────────────────────────┐
│   React     │────▶│  API Gateway │────▶│  Microservices                          │
│  Frontend   │     │   :2000      │     │  auth:8081 | business:8082 | review:8083│
│   :3000     │     └──────────────┘     │  ai-reply:8085 | notification:8086      │
└─────────────┘                          └──────────────────┬──────────────────────┘
                                                            │
                                                   ┌────────▼────────┐
                                                   │   MySQL 8.0     │
                                                   │  (5 databases)  │
                                                   └─────────────────┘
```

### Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| **API Gateway** | 2000 | Single entry point, JWT validation, CORS, routing |
| **Auth Service** | 8081 | Registration, login, JWT/refresh tokens, RBAC, audit logs |
| **Business Service** | 8082 | Business CRUD, profiles, dashboard aggregation |
| **Review Service** | 8083 | Review CRUD, search, filters, statistics |
| **AI Reply Service** | 8085 | OpenAI integration, reply generation, approval workflow |
| **Notification Service** | 8086 | Email notifications, daily summaries |

## Technology Stack

- **Backend:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Spring Cloud Gateway
- **Database:** MySQL 8.0
- **Frontend:** React 18, Vite, React Router, Axios
- **AI:** Groq / Gemini / OpenAI / mock (configurable via `AI_PROVIDER`)
- **DevOps:** Docker, Docker Compose, Maven
- **Docs:** Swagger/OpenAPI 3

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+ (for frontend development)
- MySQL 8.0 (or use Docker Compose)
- **Groq API key** (free, recommended) — [console.groq.com/keys](https://console.groq.com/keys)

## Quick Start with Docker

```bash
# Copy env template and add your Groq key
cp .env.example .env
# Edit .env: GROQ_API_KEY=gsk_your_key_here

# Start all services
docker compose up --build
```

See **[docs/DEPLOY.md](docs/DEPLOY.md)** for GitHub push and live VPS deployment.

Access:
- **Frontend:** http://localhost:3000
- **API Gateway:** http://localhost:2000
- **Swagger (Auth):** http://localhost:8081/swagger-ui.html

### Default Credentials

| Username | Password | Role |
|----------|----------|------|
| superadmin | Admin@123 | SUPER_ADMIN |
| bizadmin | Admin@123 | BUSINESS_ADMIN |
| employee1 | Admin@123 | EMPLOYEE |

## Local Development (Without Docker)

### 1. Database Setup

```bash
mysql -u root -p < sql/init-databases.sql
mysql -u root -p < sql/sample-data.sql
```

### 2. Build Common Library

```bash
mvn install -pl common-lib -am -DskipTests
```

### 3. Start Each Service (separate terminals)

```bash
mvn spring-boot:run -pl auth-service
mvn spring-boot:run -pl business-service
mvn spring-boot:run -pl review-service
mvn spring-boot:run -pl ai-reply-service
mvn spring-boot:run -pl notification-service
mvn spring-boot:run -pl api-gateway
```

### 4. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

## Project Structure (Layered Architecture)

Each microservice follows the same package structure:

```
com.reviewreply.{service}/
├── config/          # Security, OpenAPI, RestTemplate
├── controller/      # REST endpoints (presentation layer)
├── dto/             # Request/Response objects
├── entity/          # JPA entities (data layer)
├── repository/      # Spring Data JPA repositories
├── service/         # Business logic layer
├── security/        # JWT filters, user details
└── {Service}Application.java
```

### Beginner Guide: Request Flow

1. **Client** sends HTTP request to API Gateway (`:2000`)
2. **Gateway** validates JWT token (except public auth endpoints)
3. **Gateway** routes to the correct microservice
4. **Controller** receives request, validates input with Jakarta Validation
5. **Service** applies business logic, calls repositories or other services
6. **Repository** interacts with MySQL database
7. **Response** wrapped in `ApiResponse<T>` and returned to client

## API Endpoints

### Authentication (`/api/auth`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, get JWT tokens |
| POST | `/api/auth/refresh` | Refresh access token |
| GET | `/api/auth/me` | Get current user profile |

### Businesses (`/api/businesses`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/businesses` | Create business |
| GET | `/api/businesses` | List businesses (paginated) |
| GET | `/api/businesses/{id}` | Get business by ID |
| PUT | `/api/businesses/{id}` | Update business |
| DELETE | `/api/businesses/{id}` | Delete business |
| GET | `/api/businesses/{id}/profile` | Business profile |
| GET | `/api/businesses/{id}/dashboard-stats` | Dashboard statistics |

### Reviews (`/api/reviews`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reviews` | Add review |
| GET | `/api/reviews` | List with search, filter, pagination |
| GET | `/api/reviews/{id}` | Get review by ID |
| PUT | `/api/reviews/{id}` | Update review |
| DELETE | `/api/reviews/{id}` | Delete review |
| GET | `/api/reviews/stats` | Review statistics |

### AI Replies (`/api/replies`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/replies/generate` | Generate AI reply |
| POST | `/api/replies/{id}/regenerate` | Regenerate reply |
| POST | `/api/replies/{id}/adjust-tone` | Adjust tone |
| PUT | `/api/replies/{id}` | Edit reply |
| POST | `/api/replies/{id}/approve` | Approve reply |
| POST | `/api/replies/{id}/reject` | Reject reply |
| POST | `/api/replies/auto-reply` | Auto-generate and approve |
| GET | `/api/replies/history` | Reply history |

### Notifications (`/api/notifications`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/notifications/email` | Send email |
| POST | `/api/notifications/reply-approval` | Reply approval notification |
| POST | `/api/notifications/daily-summary` | Daily summary report |
| GET | `/api/notifications` | Notification history |

## Security

- **JWT Authentication:** Stateless tokens with 1-hour access / 24-hour refresh
- **BCrypt Password Hashing:** All passwords encrypted before storage
- **Role-Based Access Control:**
  - `SUPER_ADMIN` — Full system access
  - `BUSINESS_ADMIN` — Manage own businesses
  - `EMPLOYEE` — Access assigned business only

## Running Tests

```bash
mvn test -pl common-lib,auth-service,business-service,review-service,ai-reply-service,notification-service
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | JWT signing key (min 256 bits) | (see application.yml) |
| `OPENAI_API_KEY` | OpenAI API key | required for AI |
| `SPRING_MAIL_HOST` | SMTP host | smtp.gmail.com |
| `SPRING_MAIL_USERNAME` | SMTP username | — |
| `SPRING_MAIL_PASSWORD` | SMTP password | — |

## API Collection

Import `docs/postman/Review-Reply-Platform.postman_collection.json` into Postman for ready-to-use API examples.

## License

MIT License
