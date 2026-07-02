# Beginner's Implementation Guide

This guide walks you through the platform module by module, explaining how each piece fits together.

---

## Module 1: Common Library (`common-lib`)

**Purpose:** Shared code used by all microservices to avoid duplication.

### What's Inside

| Package | Contents |
|---------|----------|
| `enums` | `Role`, `IndustryType`, `BrandTone`, `ReviewSource`, `ReplyStatus`, `AuditAction` |
| `dto` | `ApiResponse<T>`, `PageResponse<T>` — standard API response wrappers |
| `exception` | `ResourceNotFoundException`, `BusinessException`, `GlobalExceptionHandler` |
| `security` | `JwtTokenProvider` — creates and validates JWT tokens |
| `util` | `PageMapper` — converts Spring `Page` to `PageResponse` |

### Key Concept: ApiResponse

Every API returns the same JSON shape:

```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": "2026-07-02T10:00:00"
}
```

This makes frontend code predictable — always check `response.data.success`.

---

## Module 2: Authentication Service (`auth-service`)

**Port:** 8081 | **Database:** `auth_db`

### Step-by-Step Flow: User Registration

1. Client sends `POST /api/auth/register` with username, email, password, role
2. `AuthController` validates input with `@Valid` + Jakarta Validation annotations
3. `AuthService.register()` checks username/email uniqueness
4. Password is hashed with `BCryptPasswordEncoder` (never store plain text!)
5. User saved to `users` table
6. JWT access + refresh tokens generated via `JwtTokenProvider`
7. Refresh token stored in `refresh_tokens` table
8. Audit log entry created asynchronously
9. `AuthResponse` returned with tokens

### JWT Token Structure

```json
{
  "sub": "superadmin",
  "userId": 1,
  "roles": ["SUPER_ADMIN"],
  "businessId": null,
  "type": "access",
  "iat": 1719900000,
  "exp": 1719903600
}
```

### Security Filter Chain

```
Request → JwtAuthenticationFilter → SecurityContext → Controller
```

The filter extracts the Bearer token, validates it, and sets the authenticated user in Spring Security's context.

---

## Module 3: Business Service (`business-service`)

**Port:** 8082 | **Database:** `business_db`

### Entity: Business

Stores everything needed for AI reply personalization:
- **Industry** → affects reply context (restaurant vs hotel language)
- **Brand Tone** → FRIENDLY, PROFESSIONAL, LUXURY, etc.
- **AI Instructions** → custom rules like "mention our brunch specials"
- **Auto Reply Enabled** → whether to auto-post approved replies

### Access Control

```java
SUPER_ADMIN    → sees all businesses
BUSINESS_ADMIN → sees businesses where ownerId = their userId
EMPLOYEE       → sees business matching JWT businessId claim
```

### Dashboard Aggregation

`DashboardService` calls other services via `RestTemplate`:
- `GET review-service:8083/api/reviews/stats?businessId=1`
- `GET ai-reply-service:8085/api/replies/stats?businessId=1`

Combines results into a single dashboard response.

---

## Module 4: Review Service (`review-service`)

**Port:** 8083 | **Database:** `review_db`

### Search & Filter with JPA Specifications

`ReviewSpecification` builds dynamic queries:

```java
// Combines: businessId AND rating AND date range AND text search
Specification<Review> spec = ReviewSpecification.withFilters(
    businessId, rating, startDate, endDate, search
);
Page<Review> page = reviewRepository.findAll(spec, pageable);
```

### Statistics Calculation

- **Positive reviews:** rating >= 4
- **Negative reviews:** rating <= 2
- **Monthly trends:** GROUP BY year-month with COUNT and AVG(rating)

---

## Module 5: AI Reply Service (`ai-reply-service`)

**Port:** 8085 | **Database:** `ai_reply_db`

### AI Reply Generation Flow

```
1. Receive reviewId + businessId
2. Fetch business details from business-service
3. Fetch review from review-service
4. Build prompt with PromptBuilderService
5. Call OpenAI API (chat/completions)
6. Save reply with status GENERATED
7. Return reply to client
```

### Prompt Template

```
You are a customer support expert.

Business Name: Sunrise Bistro
Industry: RESTAURANT
Brand Tone: FRIENDLY
Business Instructions: Always thank guests warmly.

Customer Review:
Amazing food and wonderful service!
Rating: 5/5

Generate a professional reply in en.
```

### Reply Workflow States

```
GENERATED → APPROVED → POSTED
         ↘ REJECTED
```

### Sentiment-Based Replies

| Rating | Type | AI Guidance |
|--------|------|-------------|
| 4-5 | Positive | Thank customer, reinforce positives |
| 3 | Neutral | Acknowledge feedback, invite return |
| 1-2 | Negative | Apologize sincerely, offer resolution |

---

## Module 6: Notification Service (`notification-service`)

**Port:** 8086 | **Database:** `notification_db`

### Email Flow

1. `NotificationService` creates a `Notification` record (sent=false)
2. `EmailService` sends via `JavaMailSender`
3. On success, updates `sent=true` and `sentAt=now()`

### Scheduled Daily Summary

```java
@Scheduled(cron = "0 0 8 * * *")  // Every day at 8 AM
public void sendDailySummaries() { ... }
```

---

## Module 7: API Gateway (`api-gateway`)

**Port:** 2000

### Why a Gateway?

- **Single entry point** for the frontend
- **Centralized JWT validation** — microservices trust pre-validated requests
- **CORS handling** — browser security for cross-origin requests
- **Route mapping** — `/api/auth/**` → auth-service:8081

### Route Configuration

```yaml
spring.cloud.gateway.routes:
  - id: auth-service
    uri: http://localhost:8081
    predicates:
      - Path=/api/auth/**, /api/audit/**
```

---

## Module 8: React Frontend (`frontend`)

### Architecture

```
App.jsx
├── AuthContext (global auth state)
├── ProtectedRoute (redirect if not logged in)
└── Layout (sidebar + content)
    ├── Dashboard
    ├── Businesses
    ├── Reviews
    ├── AI Replies
    ├── Notifications
    └── Audit Logs
```

### API Client (`api.js`)

Axios instance with interceptors:
1. **Request:** Attach `Authorization: Bearer {token}` header
2. **Response 401:** Try refresh token, retry original request

### Token Storage

```javascript
localStorage.setItem('accessToken', token);
localStorage.setItem('refreshToken', refreshToken);
```

---

## Database Design Summary

| Database | Tables | Service |
|----------|--------|---------|
| auth_db | users, refresh_tokens, audit_logs | auth-service |
| business_db | businesses | business-service |
| review_db | reviews | review-service |
| ai_reply_db | replies | ai-reply-service |
| notification_db | notifications | notification-service |

Each service owns its database (database-per-service pattern) — a core microservices principle.

---

## Testing Strategy

| Type | Where | Tool |
|------|-------|------|
| Unit Tests | Service layer | JUnit 5 + Mockito |
| Integration Tests | Controller + DB | @SpringBootTest + H2 |
| API Tests | Full stack | Postman collection |

---

## Deployment with Docker

```bash
docker-compose up --build
```

Docker Compose orchestrates:
1. MySQL starts first (with health check)
2. All microservices start after MySQL is healthy
3. API Gateway starts after all services
4. Frontend (nginx) starts last

Each service has its own `Dockerfile` with multi-stage build:
- **Stage 1:** Maven builds the JAR
- **Stage 2:** JRE-only image runs the JAR (smaller image)

---

## Next Steps for Learning

1. Start auth-service alone and test with Postman
2. Add a business via business-service
3. Create reviews and generate AI replies
4. Explore Swagger UI at each service's `/swagger-ui.html`
5. Read the unit tests to understand expected behavior
6. Modify `aiInstructions` on a business and see how replies change
