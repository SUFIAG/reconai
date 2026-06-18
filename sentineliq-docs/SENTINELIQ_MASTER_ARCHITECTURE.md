# SentinelIQ — AI-Powered Fraud Intelligence Platform
## 🏗️ Master Architecture Document

---

## 📋 Table of Contents

1. [System Overview](#system-overview)
2. [Architecture Principles](#architecture-principles)
3. [Performance Requirements](#performance-requirements)
4. [Module Structure](#module-structure)
5. [Implementation Phases](#implementation-phases)
6. [Technical Stack](#technical-stack)
7. [Database Design](#database-design)
8. [API Design](#api-design)
9. [Security Architecture](#security-architecture)
10. [Deployment Strategy](#deployment-strategy)

---

## 🎯 System Overview

### Purpose
SentinelIQ is an enterprise-grade fraud intelligence platform that detects, analyzes, and prevents fraudulent financial transactions using AI-powered risk scoring and explainable intelligence.

### Core Value Proposition
- **Real-time Detection**: Process transactions in <100ms
- **High Accuracy**: 95%+ fraud detection rate with <5% false positives
- **Explainable AI**: Every decision is transparent and auditable
- **Scalability**: Handle 10k+ TPS on single instance
- **Low Latency**: P99 response time <200ms

---

## 🏛️ Architecture Principles

### 1. Hexagonal Architecture (Ports & Adapters)
```
┌─────────────────────────────────────────┐
│           Application Layer             │
│   (Use Cases / Business Logic)          │
└──────────┬──────────────────────┬───────┘
           │                      │
    ┌──────▼──────┐        ┌─────▼──────┐
    │   Ports     │        │   Ports    │
    │  (Inbound)  │        │ (Outbound) │
    └──────┬──────┘        └─────┬──────┘
           │                     │
    ┌──────▼──────┐        ┌─────▼──────┐
    │  Adapters   │        │  Adapters  │
    │   (REST)    │        │ (Database) │
    └─────────────┘        └────────────┘
```

### 2. Domain-Driven Design
- **Bounded Contexts**: Clear module boundaries
- **Domain Models**: Rich, behavior-centric models
- **Value Objects**: Immutable, validated types
- **Aggregates**: Transaction roots with invariants

### 3. Performance-First Design
- **Async Processing**: Non-blocking I/O everywhere
- **Connection Pooling**: HikariCP with optimized settings
- **Batch Processing**: Bulk inserts for high throughput
- **Caching Strategy**: Multi-level caching (L1: Caffeine, L2: Redis)
- **Memory Optimization**: Streaming for large datasets

### 4. Modular Monolith
- **Module Independence**: Each module is a separate Maven/Gradle module
- **Loose Coupling**: Communication via ports/interfaces
- **Easy Migration**: Can extract to microservices later
- **Shared Kernel**: Minimal shared code (common DTOs, utils)

---

## ⚡ Performance Requirements

### Latency Targets
```
Transaction Processing:
- P50: <50ms
- P95: <100ms
- P99: <200ms

Fraud Analysis:
- Simple Rules: <30ms
- AI Scoring: <150ms
- Complete Pipeline: <200ms

Dashboard Queries:
- KPIs: <100ms
- Charts: <500ms
- Reports: <2s
```

### Throughput Targets
```
MVP (Phase 1):
- 1,000 TPS sustained
- 5,000 TPS peak

Production (Phase 6):
- 10,000 TPS sustained
- 50,000 TPS peak
```

### Memory Budget
```
JVM Heap: 2GB-4GB
Per Request: <1MB
Connection Pool: 50 connections
Cache: 512MB max
```

---

## 📦 Module Structure (Hexagonal)

### Root Structure
```
sentineliq-backend/
├── pom.xml (parent)
├── shared-kernel/          # Shared types, minimal
├── auth-module/
├── transaction-module/
├── rules-module/
├── risk-module/
├── alert-module/
├── case-module/
├── ai-module/
├── analytics-module/
├── notification-module/
├── audit-module/
└── api-gateway/            # REST controllers
```

### Module Internal Structure (Hexagonal)
```
{module-name}/
├── domain/
│   ├── model/              # Entities, Value Objects
│   ├── service/            # Domain Services
│   ├── event/              # Domain Events
│   └── exception/          # Domain Exceptions
├── application/
│   ├── port/
│   │   ├── in/             # Input Ports (Use Cases)
│   │   └── out/            # Output Ports (Interfaces)
│   └── service/            # Application Services (Orchestration)
├── adapter/
│   ├── in/
│   │   ├── rest/           # REST Controllers
│   │   └── messaging/      # Message Consumers (later)
│   └── out/
│       ├── persistence/    # JPA Repositories
│       ├── external/       # External API Clients
│       └── cache/          # Cache Implementations
└── infrastructure/
    ├── config/             # Module Configuration
    └── mapper/             # DTO Mappers
```

---

## 🎯 Implementation Phases (Detailed)

---

### ✅ PHASE 1: CORE FRAUD ENGINE (Week 1-2)

#### Goals
- Working fraud detection system
- Can process transactions through full pipeline
- Generate alerts with AI explanations
- Basic dashboard

#### Modules to Build
1. **shared-kernel** (Common types)
2. **auth-module** (JWT authentication)
3. **transaction-module** (Ingestion + storage)
4. **rules-module** (Detection rules)
5. **risk-module** (Scoring engine)
6. **alert-module** (Alert management)
7. **ai-module** (Explanation generation)
8. **analytics-module** (Dashboard APIs)
9. **api-gateway** (REST endpoints)

#### Database Tables (Phase 1)
```sql
-- Auth
users (id, email, password_hash, role, org_id)
organizations (id, name, plan_type)

-- Core
transactions (id, user_id, merchant_id, amount, currency, timestamp, status)
fraud_rules (id, name, rule_type, threshold, enabled)
risk_scores (id, transaction_id, score, level, factors_json)
fraud_alerts (id, transaction_id, severity, status, reason, created_at)
ai_explanations (id, alert_id, cause, explanation, suggestion, confidence)
```

#### Key Features
✅ Upload CSV transactions (streaming)
✅ Real-time API ingestion
✅ Rule-based detection (5+ rules)
✅ Risk scoring (0-100)
✅ Alert generation
✅ AI explanations (rule-based initially)
✅ Dashboard APIs (KPIs + charts)

#### Performance Targets
- Transaction ingestion: 1000 TPS
- Fraud analysis: <100ms P95
- CSV processing: Streaming (constant memory)

---

### ✅ PHASE 2: BEHAVIOR INTELLIGENCE (Week 3)

#### Goals
- Add user profiling
- Device fingerprinting
- Velocity tracking
- Anomaly detection

#### New Modules
1. **profile-module** (User behavior)
2. **device-module** (Device tracking)
3. **velocity-module** (Transaction velocity)

#### Database Tables (Phase 2)
```sql
user_profiles (user_id, avg_transaction, transaction_count, countries_json)
devices (id, fingerprint, user_id, first_seen, risk_score)
ip_addresses (id, ip, country, city, proxy_detected, risk_score)
transaction_metadata (transaction_id, device_id, ip_id, session_id)
velocity_metrics (user_id, window_minutes, count, total_amount)
```

#### Key Features
✅ User behavior profiling
✅ Device fingerprinting
✅ Velocity rules (5 transactions in 10 minutes)
✅ Anomaly detection (statistical)
✅ Improved risk scoring with context

#### Performance Targets
- Profile lookup: <10ms
- Velocity calculation: <20ms
- Total analysis: <150ms P95

---

### ✅ PHASE 3: CASE MANAGEMENT (Week 4)

#### Goals
- Investigation workflows
- Case lifecycle management
- Team collaboration

#### New Modules
1. **case-module** (Case management)
2. **workflow-module** (Lifecycle)
3. **notification-module** (Alerts)

#### Database Tables (Phase 3)
```sql
fraud_cases (id, alert_id, title, priority, status, assigned_to, created_at)
case_comments (id, case_id, user_id, comment, timestamp)
case_history (id, case_id, status_from, status_to, user_id, timestamp)
case_attachments (id, case_id, file_name, file_path, uploaded_by)
```

#### Key Features
✅ Create case from alert
✅ Case assignment
✅ Status workflow (Open → Investigating → Resolved)
✅ Comments & collaboration
✅ File attachments
✅ Case search & filtering

---

### ✅ PHASE 4: ADVANCED ANALYTICS (Week 5)

#### Goals
- Business intelligence
- Trend analysis
- Performance metrics

#### New Modules
1. **reporting-module** (Report generation)
2. **metrics-module** (Performance tracking)

#### Database Tables (Phase 4)
```sql
fraud_metrics (date, fraud_count, total_amount, false_positive_rate)
merchant_risk_profiles (merchant_id, fraud_rate, risk_score, updated_at)
country_risk_profiles (country, fraud_rate, risk_score)
daily_summaries (date, total_transactions, fraud_detected, avg_amount)
```

#### Key Features
✅ Fraud trends (time series)
✅ Geographic analysis
✅ Merchant risk ranking
✅ False positive tracking
✅ Custom reports
✅ Export to PDF/Excel

---

### ✅ PHASE 5: AI AGENTS (Week 6)

#### Goals
- Real AI-powered investigation
- Automated recommendations
- Pattern discovery

#### New Modules
1. **ai-agent-module** (LLM integration)
2. **pattern-module** (Pattern detection)

#### Integration
- OpenAI API / Claude API
- Local LLM (Ollama) for cost optimization
- RAG for context-aware analysis

#### Key Features
✅ Investigation Agent (analyzes fraud patterns)
✅ Recommendation Agent (suggests actions)
✅ Summary Agent (case summarization)
✅ Pattern Discovery (ML-based)
✅ Risk prediction model

---

### ✅ PHASE 6: EVENT-DRIVEN SCALE (Week 7-8)

#### Goals
- High-volume processing
- Async architecture
- Horizontal scaling

#### New Components
1. **Kafka Integration**
2. **Event Store**
3. **CQRS Pattern**

#### Architecture Changes
```
Transaction Event → Kafka → [Fraud Engine Workers] → Alert Event → Dashboard
```

#### Key Features
✅ Event sourcing
✅ Async processing
✅ Event replay
✅ Multi-instance deployment
✅ 10k+ TPS capability

---

## 🛠️ Technical Stack

### Backend
```
Core:
- Java 21 (Virtual Threads)
- Spring Boot 3.2+ (Native compilation ready)
- Spring WebFlux (Reactive)
- Project Reactor
- Maven (Multi-module)

Persistence:
- PostgreSQL 16
- Spring Data JPA
- Hibernate 6.4+
- Flyway (Migrations)

Caching:
- Caffeine (L1)
- Redis (L2, optional)

Security:
- Spring Security
- JWT (jjwt)
- BCrypt

Observability:
- Micrometer
- Prometheus
- Grafana
- Spring Boot Actuator

Testing:
- JUnit 5
- Mockito
- TestContainers
- REST Assured
```

### Frontend
```
- Next.js 14+ (App Router)
- TypeScript
- Tailwind CSS
- Shadcn/ui
- TanStack Query
- Recharts
- Zustand (State)
```

---

## 🗄️ Database Design (Optimized)

### Performance Optimizations

#### Indexing Strategy
```sql
-- High-read indexes
CREATE INDEX idx_transactions_user_timestamp ON transactions(user_id, timestamp DESC);
CREATE INDEX idx_transactions_status ON transactions(status) WHERE status != 'COMPLETED';
CREATE INDEX idx_alerts_status_severity ON fraud_alerts(status, severity, created_at DESC);

-- Partial indexes for active data
CREATE INDEX idx_active_alerts ON fraud_alerts(created_at) 
WHERE status IN ('OPEN', 'INVESTIGATING');

-- Composite indexes for common queries
CREATE INDEX idx_risk_scores_level_score ON risk_scores(level, score DESC);
```

#### Partitioning Strategy
```sql
-- Partition transactions by month
CREATE TABLE transactions_2026_06 PARTITION OF transactions
FOR VALUES FROM ('2026-06-01') TO ('2026-07-01');

-- Auto-partition with pg_partman
```

#### Connection Pool Settings
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
      connection-timeout: 10000
      idle-timeout: 300000
      max-lifetime: 600000
      leak-detection-threshold: 60000
```

---

## 🔌 API Design

### RESTful Conventions
```
Resource-based URLs
HTTP methods for actions
Standard status codes
Pagination for lists
Versioning via header
```

### Key Endpoints (Phase 1)

#### Authentication
```
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
GET    /api/v1/auth/me
```

#### Transactions
```
POST   /api/v1/transactions/upload       # CSV upload (streaming)
POST   /api/v1/transactions              # Single transaction
GET    /api/v1/transactions              # List (paginated)
GET    /api/v1/transactions/{id}
POST   /api/v1/transactions/{id}/analyze # Trigger analysis
```

#### Fraud Analysis
```
POST   /api/v1/fraud/analyze              # Batch analysis
GET    /api/v1/fraud/rules                # List active rules
POST   /api/v1/fraud/rules                # Create rule
PATCH  /api/v1/fraud/rules/{id}           # Update rule
```

#### Alerts
```
GET    /api/v1/alerts                     # List (filtered)
GET    /api/v1/alerts/{id}
PATCH  /api/v1/alerts/{id}/status
POST   /api/v1/alerts/{id}/review
GET    /api/v1/alerts/{id}/explanation    # AI explanation
```

#### Dashboard
```
GET    /api/v1/dashboard/summary          # KPIs
GET    /api/v1/dashboard/fraud-trend      # Time series
GET    /api/v1/dashboard/risk-distribution
GET    /api/v1/dashboard/top-merchants
```

### Response Format
```json
{
  "success": true,
  "data": { ... },
  "meta": {
    "timestamp": "2026-06-17T10:30:00Z",
    "requestId": "uuid",
    "page": 1,
    "totalPages": 10
  }
}
```

### Error Format
```json
{
  "success": false,
  "error": {
    "code": "INVALID_TRANSACTION",
    "message": "Transaction amount exceeds limit",
    "details": { ... },
    "timestamp": "2026-06-17T10:30:00Z",
    "requestId": "uuid"
  }
}
```

---

## 🔒 Security Architecture

### Authentication Flow
```
1. User Login → JWT Token (15min)
2. Refresh Token (30 days)
3. Token includes: userId, orgId, role
4. Multi-tenancy via orgId in token
```

### Authorization (RBAC)
```
Roles:
- ADMIN: Full access
- ANALYST: View + Investigate
- REVIEWER: View only
- API_CLIENT: System integration

Permissions:
- transaction:read
- transaction:write
- alert:read
- alert:update
- case:manage
- admin:manage
```

### Security Measures
- Input validation (Bean Validation)
- SQL injection prevention (Prepared statements)
- XSS protection (Content Security Policy)
- CSRF protection (SameSite cookies)
- Rate limiting (Bucket4j)
- API key rotation
- Audit logging

---

## 🚀 Deployment Strategy

### MVP (Phase 1-3)
```
Single EC2 instance:
- t3.large (2 vCPU, 8GB RAM)
- Docker Compose
- PostgreSQL on same instance
- 1000 TPS capacity
- Cost: ~$70/month
```

### Production (Phase 6)
```
AWS ECS Fargate:
- 3+ instances (auto-scaling)
- RDS PostgreSQL (Multi-AZ)
- ElastiCache Redis
- S3 for file storage
- CloudFront CDN
- ALB for load balancing
- 10k+ TPS capacity
- Cost: ~$500-1000/month
```

---

## 📊 Monitoring & Observability

### Metrics to Track
```
Business Metrics:
- Transactions processed
- Fraud detected
- False positive rate
- Average investigation time

Technical Metrics:
- Request latency (P50, P95, P99)
- Throughput (TPS)
- Error rate
- JVM heap usage
- GC pause time
- Database connection pool
- Cache hit rate

Alerts:
- P99 latency > 500ms
- Error rate > 1%
- Fraud detection > baseline + 20%
- Database connections > 80%
```

### Logging Strategy
```java
// Structured logging with logback
{
  "timestamp": "2026-06-17T10:30:00Z",
  "level": "INFO",
  "service": "fraud-engine",
  "requestId": "uuid",
  "userId": "123",
  "orgId": "org-456",
  "event": "FRAUD_DETECTED",
  "transactionId": "txn-789",
  "riskScore": 85,
  "processingTimeMs": 45
}
```

---

## 🎯 Success Criteria

### Phase 1 (MVP)
✅ Process 1000 transactions/second
✅ P95 latency < 100ms
✅ Detect 5+ fraud patterns
✅ Generate AI explanations
✅ Working dashboard
✅ CSV upload with streaming

### Phase 6 (Production)
✅ Process 10,000 transactions/second
✅ P99 latency < 200ms
✅ 95%+ fraud detection rate
✅ <5% false positive rate
✅ Full case management
✅ Real-time analytics

---

## 📚 Next Steps

1. **Read**: Spring Initializr setup guide (next document)
2. **Setup**: Project structure
3. **Implement**: Phase 1 modules
4. **Test**: Performance benchmarks
5. **Deploy**: MVP to production

---

**End of Master Architecture Document**

