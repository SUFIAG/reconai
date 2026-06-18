# SentinelIQ — Production-Grade Architecture
## 🏗️ Elite-Level Fraud Intelligence Platform

---

## 🎯 ARCHITECTURE PHILOSOPHY

**SentinelIQ is designed as a modular monolithic system using Hexagonal Architecture.**

The system processes transactions through a **deterministic fraud detection pipeline**:

```
Ingestion → Validation → Rule Evaluation → Risk Scoring → Alert Generation → AI Explanation → Dashboard
```

### Core Guarantees

✅ **Loose coupling** via ports and adapters  
✅ **High performance** via optimized synchronous processing  
✅ **Scalability readiness** via event-driven extension points  
✅ **Explainability** via structured AI outputs  
✅ **Auditability** via comprehensive decision tracking  

---

## ⚡ PERFORMANCE TARGETS (REALISTIC)

### Phase 1 (MVP)
```
Throughput:      1,000 TPS sustained
Latency P95:     <100ms
Latency P99:     <200ms
Memory:          2GB JVM heap
Database Pool:   50 connections
```

### Phase 6 (Event-Driven)
```
Throughput:      10,000 TPS sustained
Latency P95:     <80ms
Latency P99:     <150ms
Memory:          4GB JVM heap
Horizontal Scale: 3+ instances
```

---

## 🛠️ TECHNICAL STACK (CORRECTED)

### Backend Core
```yaml
Framework:       Spring Boot 3.2.6 (Spring MVC, NOT WebFlux)
Language:        Java 21
Build:           Maven (Single module, package-based modular)
Architecture:    Hexagonal (Ports & Adapters)
```

**❌ REMOVED: Spring WebFlux** (conflicts with JPA blocking I/O)  
**✅ USING: Spring MVC** (thread-per-request, proven, stable)

### Persistence
```yaml
Database:        PostgreSQL 16
ORM:             Spring Data JPA + Hibernate
Migrations:      Flyway
Connection Pool: HikariCP (optimized)
```

### Security
```yaml
Auth:            JWT (access + refresh tokens)
Password:        BCrypt
RBAC:            Role-based access control
Multi-tenancy:   Organization-based isolation
```

### Caching Strategy (Phase-Based)
```yaml
Phase 1:         ❌ No cache (keep simple)
Phase 2:         ✅ Caffeine (in-memory L1)
Phase 6:         ✅ Redis (distributed L2)
```

**Rationale**: Don't over-engineer early. Add cache when performance testing proves need.

### Observability
```yaml
Metrics:         Micrometer → Prometheus
Logging:         Logback (structured JSON)
Tracing:         Spring Boot Actuator
Visualization:   Grafana (optional)
```

---

## 📦 PROJECT STRUCTURE (SIMPLIFIED)

### ❌ OLD (Too Complex)
```
Multi-module Maven
api-gateway module
notification module
shared-kernel module
```

### ✅ NEW (Phase 1 - Package-Based Modular Monolith)
```
sentineliq-backend/
├── pom.xml                                    # Single Maven project
├── src/main/java/com/sentineliq/
│   ├── SentinelIqApplication.java            # Main class
│   │
│   ├── common/                                # Shared utilities
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── util/
│   │   └── config/                           # Global config
│   │
│   ├── auth/                                  # Auth module (package)
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   └── exception/
│   │   ├── application/
│   │   │   ├── port/in/
│   │   │   ├── port/out/
│   │   │   └── service/
│   │   └── adapter/
│   │       ├── in/rest/
│   │       └── out/persistence/
│   │
│   ├── transaction/                           # Transaction module
│   │   ├── domain/
│   │   ├── application/
│   │   └── adapter/
│   │
│   ├── fraud/                                 # Fraud detection (rules + risk)
│   │   ├── rules/
│   │   │   ├── domain/
│   │   │   ├── application/
│   │   │   └── adapter/
│   │   └── risk/
│   │       ├── domain/
│   │       ├── application/
│   │       └── adapter/
│   │
│   ├── alert/                                 # Alert management
│   │   ├── domain/
│   │   ├── application/
│   │   └── adapter/
│   │
│   ├── ai/                                    # AI explanation engine
│   │   ├── domain/
│   │   ├── application/
│   │   │   ├── prompt/                       # Prompt builder
│   │   │   ├── context/                      # Context builder
│   │   │   └── parser/                       # Response parser
│   │   └── adapter/
│   │       └── out/llm/                      # LLM client
│   │
│   └── analytics/                             # Dashboard & reporting
│       ├── application/
│       └── adapter/
│
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── db/migration/
│       └── V1__initial_schema.sql
│
└── src/test/
```

**Migration Path**: When system grows, extract modules to separate Maven modules. Structure supports this.

---

## 🔄 FRAUD DETECTION PIPELINE (DETAILED)

### Complete Transaction Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                    1. TRANSACTION INGESTION                      │
│  - API Endpoint / CSV Upload                                     │
│  - Idempotency Check (via Idempotency-Key header)               │
│  - Deduplication (transaction_id)                               │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    2. DATA VALIDATION                            │
│  - Schema validation (amount > 0, currency valid)               │
│  - Business rules (user exists, merchant exists)                │
│  - Data quality checks (outlier filtering)                      │
│  - Failure → Return 400 Bad Request                             │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    3. RULE ENGINE EVALUATION                     │
│  - Load active fraud rules                                       │
│  - Evaluate each rule against transaction                       │
│  - Each rule returns: {triggered, weight, message}              │
│  - Examples:                                                     │
│    • High Amount Rule (>$10k)                                   │
│    • Rapid Transaction Rule (5 in 10 min)                       │
│    • Off-Hours Rule (2am-5am)                                   │
│    • Geographic Anomaly (country mismatch)                      │
│    • Merchant Risk Rule (blacklisted merchant)                  │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    4. RISK SCORING ENGINE                        │
│  Formula:                                                        │
│  Risk Score = 30% amount_risk                                   │
│             + 20% velocity_risk                                 │
│             + 20% location_risk                                 │
│             + 15% device_risk                                   │
│             + 15% history_risk                                  │
│                                                                  │
│  Score Range: 0-100                                             │
│  Levels: LOW (0-30) | MEDIUM (31-60) | HIGH (61-80) |          │
│          CRITICAL (81-100)                                      │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    5. ALERT GENERATION                           │
│  - IF risk_score > threshold (60) → Create Alert                │
│  - Alert contains:                                              │
│    • Severity (medium/high/critical)                            │
│    • Triggered rules                                            │
│    • Risk factors                                               │
│    • Suggested action                                           │
│  - Persist to database                                          │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    6. AI EXPLANATION ENGINE                      │
│  Architecture:                                                   │
│  ┌────────────────────────────────────────────────────────────┐│
│  │ Context Builder                                            ││
│  │ - Transaction data                                         ││
│  │ - User history (last 10 transactions)                      ││
│  │ - Triggered rules                                          ││
│  │ - Risk factors                                             ││
│  └────────────────────────────────────────────────────────────┘│
│  ┌────────────────────────────────────────────────────────────┐│
│  │ Prompt Builder                                             ││
│  │ - System prompt (fraud analyst role)                       ││
│  │ - Context injection                                        ││
│  │ - Output format specification (JSON)                       ││
│  └────────────────────────────────────────────────────────────┘│
│  ┌────────────────────────────────────────────────────────────┐│
│  │ LLM Client (Phase 1: Rule-Based, Phase 5: OpenAI)         ││
│  │ - Call AI model                                            ││
│  │ - Retry logic (3 attempts)                                 ││
│  │ - Timeout handling (5s)                                    ││
│  └────────────────────────────────────────────────────────────┘│
│  ┌────────────────────────────────────────────────────────────┐│
│  │ Response Parser                                            ││
│  │ - Parse AI response                                        ││
│  │ - Extract: cause, explanation, suggestion, confidence      ││
│  │ - Validate output                                          ││
│  └────────────────────────────────────────────────────────────┘│
│  ┌────────────────────────────────────────────────────────────┐│
│  │ Confidence Scorer                                          ││
│  │ - Compute confidence (0.0 - 1.0)                           ││
│  │ - Based on: rule matches, data completeness                ││
│  └────────────────────────────────────────────────────────────┘│
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    7. AUDIT TRAIL                                │
│  Record decision metadata:                                       │
│  - WHO: user_id / system                                        │
│  - WHAT: fraud_detected / alert_created                         │
│  - WHY: rules_triggered + risk_score                            │
│  - WHEN: timestamp                                              │
│  - WHERE: IP address, location                                  │
└─────────────────┬───────────────────────────────────────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                    8. RESPONSE / DASHBOARD                       │
│  - API returns: transaction_id, risk_score, alert_id            │
│  - Dashboard updates in real-time                               │
│  - Analyst can review alert                                     │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🧮 RISK SCORING FORMULA (DETAILED)

### Formula Breakdown

```java
Risk Score = 
    (0.30 × amount_risk) +
    (0.20 × velocity_risk) +
    (0.20 × location_risk) +
    (0.15 × device_risk) +
    (0.15 × history_risk)
```

### Component Calculations

#### 1. Amount Risk (30% weight)
```java
if (amount > 10000) {
    amount_risk = 100;
} else if (amount > 5000) {
    amount_risk = 70;
} else if (amount > 2000) {
    amount_risk = 40;
} else {
    amount_risk = 10;
}
```

#### 2. Velocity Risk (20% weight)
```java
int txnCount = countTransactionsInWindow(userId, 10 minutes);

if (txnCount >= 5) {
    velocity_risk = 100;
} else if (txnCount >= 3) {
    velocity_risk = 60;
} else {
    velocity_risk = 0;
}
```

#### 3. Location Risk (20% weight)
```java
String userCountry = getUserPrimaryCountry(userId);
String txnCountry = transaction.getCountry();

if (!txnCountry.equals(userCountry)) {
    location_risk = 80;
} else if (isHighRiskCountry(txnCountry)) {
    location_risk = 60;
} else {
    location_risk = 10;
}
```

#### 4. Device Risk (15% weight)
```java
boolean deviceRecognized = isDeviceKnown(deviceId, userId);
boolean deviceBlacklisted = isDeviceBlacklisted(deviceId);

if (deviceBlacklisted) {
    device_risk = 100;
} else if (!deviceRecognized) {
    device_risk = 70;
} else {
    device_risk = 10;
}
```

#### 5. History Risk (15% weight)
```java
int fraudCount = getUserFraudCount(userId);
double avgAmount = getUserAvgTransactionAmount(userId);

if (fraudCount > 0) {
    history_risk = 100;
} else if (transaction.amount > avgAmount * 3) {
    history_risk = 60;
} else {
    history_risk = 10;
}
```

### Risk Level Classification

```java
public enum RiskLevel {
    LOW(0, 30, "Low risk, auto-approve"),
    MEDIUM(31, 60, "Moderate risk, monitor"),
    HIGH(61, 80, "High risk, review required"),
    CRITICAL(81, 100, "Critical risk, block immediately");
}
```

---

## 🔧 RULE ENGINE (DETAILED)

### Rule Interface

```java
public interface FraudRule {
    RuleResult evaluate(Transaction transaction, TransactionContext context);
}

public record RuleResult(
    boolean triggered,
    int weight,
    String message,
    Map<String, Object> metadata
) {}
```

### Example Rules

#### 1. High Amount Rule
```java
@Component
public class HighAmountRule implements FraudRule {
    
    @Value("${fraud.rules.high-amount-threshold}")
    private BigDecimal threshold; // 10000
    
    @Override
    public RuleResult evaluate(Transaction txn, TransactionContext ctx) {
        if (txn.getAmount().compareTo(threshold) > 0) {
            return new RuleResult(
                true,
                30,
                "Transaction amount exceeds threshold",
                Map.of("amount", txn.getAmount(), "threshold", threshold)
            );
        }
        return RuleResult.notTriggered();
    }
}
```

#### 2. Rapid Transaction Rule
```java
@Component
public class RapidTransactionRule implements FraudRule {
    
    @Override
    public RuleResult evaluate(Transaction txn, TransactionContext ctx) {
        int recentCount = ctx.getRecentTransactionCount(10, MINUTES);
        
        if (recentCount >= 5) {
            return new RuleResult(
                true,
                25,
                "Too many transactions in short time",
                Map.of("count", recentCount, "window", "10 minutes")
            );
        }
        return RuleResult.notTriggered();
    }
}
```

#### 3. Off-Hours Rule
```java
@Component
public class OffHoursRule implements FraudRule {
    
    @Override
    public RuleResult evaluate(Transaction txn, TransactionContext ctx) {
        LocalTime txnTime = txn.getTimestamp().toLocalTime();
        
        if (txnTime.isAfter(LocalTime.of(2, 0)) && 
            txnTime.isBefore(LocalTime.of(5, 0))) {
            return new RuleResult(
                true,
                15,
                "Transaction during unusual hours",
                Map.of("time", txnTime)
            );
        }
        return RuleResult.notTriggered();
    }
}
```

#### 4. Geographic Anomaly Rule
```java
@Component
public class GeographicAnomalyRule implements FraudRule {
    
    @Override
    public RuleResult evaluate(Transaction txn, TransactionContext ctx) {
        String userCountry = ctx.getUserPrimaryCountry();
        String txnCountry = txn.getCountry();
        
        if (!userCountry.equals(txnCountry)) {
            // Check if physically possible
            Optional<Transaction> lastTxn = ctx.getLastTransaction();
            if (lastTxn.isPresent()) {
                long minutesDiff = minutesBetween(lastTxn.get(), txn);
                if (minutesDiff < 60) { // Can't travel between countries in 1 hour
                    return new RuleResult(
                        true,
                        35,
                        "Impossible geographic transition detected",
                        Map.of("from", lastTxn.get().getCountry(), 
                               "to", txnCountry,
                               "minutes", minutesDiff)
                    );
                }
            }
        }
        return RuleResult.notTriggered();
    }
}
```

#### 5. Blacklisted Merchant Rule
```java
@Component
public class BlacklistedMerchantRule implements FraudRule {
    
    @Override
    public RuleResult evaluate(Transaction txn, TransactionContext ctx) {
        if (ctx.isMerchantBlacklisted(txn.getMerchantId())) {
            return new RuleResult(
                true,
                50,
                "Transaction with blacklisted merchant",
                Map.of("merchantId", txn.getMerchantId())
            );
        }
        return RuleResult.notTriggered();
    }
}
```

---

## 🛡️ FAILURE HANDLING STRATEGY

### 1. Retry Logic

```java
@Configuration
public class RetryConfig {
    
    @Bean
    public RetryTemplate retryTemplate() {
        return RetryTemplate.builder()
            .maxAttempts(3)
            .exponentialBackoff(100, 2, 1000)
            .retryOn(TransientException.class)
            .traversingCauses()
            .build();
    }
}
```

### 2. Error Categorization

```java
public enum ErrorCategory {
    VALIDATION_ERROR(400, true),      // Client error, don't retry
    BUSINESS_RULE_ERROR(422, true),   // Business logic, don't retry
    EXTERNAL_SERVICE_ERROR(503, true), // Transient, retry
    DATABASE_ERROR(500, true),        // Transient, retry
    UNKNOWN_ERROR(500, false);        // Unknown, don't retry
    
    private final int httpStatus;
    private final boolean retryable;
}
```

### 3. Dead Letter Queue (Phase 6)

```java
// Future: Messages that fail after all retries go to DLQ
@KafkaListener(topics = "fraud-analysis-dlq")
public void handleFailedMessages(Transaction transaction) {
    // Manual investigation or reprocessing
    log.error("Transaction failed all retries: {}", transaction.getId());
}
```

---

## 📊 DATA QUALITY LAYER

### Validation Rules

```java
public class TransactionValidator {
    
    public ValidationResult validate(Transaction txn) {
        List<ValidationError> errors = new ArrayList<>();
        
        // Schema validation
        if (txn.getAmount() == null || txn.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add(new ValidationError("amount", "must be positive"));
        }
        
        if (!isValidCurrency(txn.getCurrency())) {
            errors.add(new ValidationError("currency", "invalid currency code"));
        }
        
        // Business validation
        if (!userExists(txn.getUserId())) {
            errors.add(new ValidationError("userId", "user not found"));
        }
        
        if (!merchantExists(txn.getMerchantId())) {
            errors.add(new ValidationError("merchantId", "merchant not found"));
        }
        
        // Outlier detection
        if (isOutlier(txn.getAmount())) {
            errors.add(new ValidationError("amount", "statistical outlier detected"));
        }
        
        return errors.isEmpty() ? 
            ValidationResult.valid() : 
            ValidationResult.invalid(errors);
    }
}
```

### Schema Enforcement

```java
@Entity
@Table(name = "transactions")
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @Column(nullable = false)
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    @Column(nullable = false, length = 3)
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String currency;
    
    @Column(nullable = false)
    @NotNull(message = "Timestamp is required")
    @PastOrPresent(message = "Timestamp cannot be in future")
    private Instant timestamp;
    
    // ... other fields
}
```

---

## 📝 AUDITABILITY (CRITICAL FOR FRAUD SYSTEMS)

### Audit Trail Entity

```java
@Entity
@Table(name = "audit_trail")
public class AuditTrail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // WHO
    private UUID userId;
    private String userRole;
    private String ipAddress;
    
    // WHAT
    @Enumerated(EnumType.STRING)
    private AuditAction action; // TRANSACTION_ANALYZED, ALERT_CREATED, CASE_UPDATED
    
    private UUID entityId;
    
    @Enumerated(EnumType.STRING)
    private EntityType entityType; // TRANSACTION, ALERT, CASE
    
    // WHY
    @Column(columnDefinition = "jsonb")
    private String decisionFactors; // JSON: {rules: [...], score: 85}
    
    @Column(columnDefinition = "text")
    private String reasoning;
    
    // WHEN
    @Column(nullable = false)
    private Instant timestamp;
    
    // WHERE
    private String country;
    private String city;
    
    // RESULT
    @Enumerated(EnumType.STRING)
    private AuditResult result; // SUCCESS, FAILURE, PENDING
}
```

### Audit Events

```java
@Component
public class AuditService {
    
    @Async
    public void logFraudAnalysis(
        Transaction transaction,
        RiskScore riskScore,
        List<RuleResult> triggeredRules,
        String userId
    ) {
        AuditTrail audit = AuditTrail.builder()
            .userId(UUID.fromString(userId))
            .action(AuditAction.TRANSACTION_ANALYZED)
            .entityId(transaction.getId())
            .entityType(EntityType.TRANSACTION)
            .decisionFactors(buildDecisionJson(riskScore, triggeredRules))
            .reasoning(buildReasoning(triggeredRules))
            .timestamp(Instant.now())
            .result(AuditResult.SUCCESS)
            .build();
            
        auditRepository.save(audit);
    }
    
    private String buildDecisionJson(RiskScore score, List<RuleResult> rules) {
        return """
        {
            "riskScore": %d,
            "riskLevel": "%s",
            "triggeredRules": [%s]
        }
        """.formatted(
            score.getScore(),
            score.getLevel(),
            rules.stream()
                .map(r -> "\"%s\"".formatted(r.message()))
                .collect(Collectors.joining(", "))
        );
    }
}
```

---

## 🔐 IDEMPOTENCY (PREVENT DUPLICATES)

### Idempotency Key Header

```java
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    
    @PostMapping
    public ResponseEntity<TransactionResponse> ingestTransaction(
        @RequestBody @Valid TransactionRequest request,
        @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {
        // Check if already processed
        Optional<Transaction> existing = 
            transactionService.findByIdempotencyKey(idempotencyKey);
            
        if (existing.isPresent()) {
            // Return cached response
            return ResponseEntity.ok()
                .header("X-Idempotent-Replay", "true")
                .body(TransactionResponse.from(existing.get()));
        }
        
        // Process new transaction
        Transaction transaction = transactionService.ingest(request, idempotencyKey);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(TransactionResponse.from(transaction));
    }
}
```

### Idempotency Storage

```java
@Entity
@Table(name = "idempotency_keys", indexes = {
    @Index(name = "idx_idempotency_key", columnList = "idempotency_key", unique = true)
})
public class IdempotencyRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String idempotencyKey;
    
    @Column(nullable = false)
    private UUID transactionId;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant expiresAt; // 24 hours
}
```

---

## 🗄️ DATABASE SCHEMA (PHASE 1)

### Core Tables

```sql
-- Organizations (Multi-tenancy)
CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    plan_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_org ON users(organization_id);
CREATE INDEX idx_users_email ON users(email);

-- Transactions
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID NOT NULL,
    merchant_id UUID NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    country VARCHAR(2),
    status VARCHAR(50) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_org ON transactions(organization_id);
CREATE INDEX idx_transactions_user_ts ON transactions(user_id, timestamp DESC);
CREATE INDEX idx_transactions_status ON transactions(status) WHERE status != 'COMPLETED';
CREATE INDEX idx_transactions_timestamp ON transactions(timestamp DESC);

-- Idempotency Keys
CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    transaction_id UUID NOT NULL REFERENCES transactions(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_idempotency_key ON idempotency_keys(idempotency_key);
CREATE INDEX idx_idempotency_expires ON idempotency_keys(expires_at);

-- Fraud Rules
CREATE TABLE fraud_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name VARCHAR(255) NOT NULL,
    rule_type VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    priority INT NOT NULL DEFAULT 0,
    config JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_fraud_rules_org ON fraud_rules(organization_id);
CREATE INDEX idx_fraud_rules_enabled ON fraud_rules(enabled) WHERE enabled = true;

-- Risk Scores
CREATE TABLE risk_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id UUID NOT NULL REFERENCES transactions(id),
    score INT NOT NULL CHECK (score >= 0 AND score <= 100),
    level VARCHAR(20) NOT NULL,
    factors JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_risk_scores_transaction ON risk_scores(transaction_id);
CREATE INDEX idx_risk_scores_level_score ON risk_scores(level, score DESC);

-- Fraud Alerts
CREATE TABLE fraud_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    transaction_id UUID NOT NULL REFERENCES transactions(id),
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    reason TEXT NOT NULL,
    triggered_rules JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_alerts_org ON fraud_alerts(organization_id);
CREATE INDEX idx_alerts_status_severity ON fraud_alerts(status, severity, created_at DESC);
CREATE INDEX idx_alerts_transaction ON fraud_alerts(transaction_id);

-- AI Explanations
CREATE TABLE ai_explanations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_id UUID NOT NULL REFERENCES fraud_alerts(id),
    cause TEXT NOT NULL,
    explanation TEXT NOT NULL,
    suggestion TEXT NOT NULL,
    confidence DECIMAL(3, 2) NOT NULL CHECK (confidence >= 0 AND confidence <= 1),
    provider VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_explanations_alert ON ai_explanations(alert_id);

-- Audit Trail
CREATE TABLE audit_trail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    decision_factors JSONB,
    reasoning TEXT,
    ip_address VARCHAR(45),
    country VARCHAR(2),
    result VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_org_ts ON audit_trail(organization_id, timestamp DESC);
CREATE INDEX idx_audit_entity ON audit_trail(entity_type, entity_id);
CREATE INDEX idx_audit_action ON audit_trail(action, timestamp DESC);
```

### Performance Optimizations

```sql
-- Partition transactions by month (for high volume)
CREATE TABLE transactions_2026_06 PARTITION OF transactions
FOR VALUES FROM ('2026-06-01') TO ('2026-07-01');

-- Partial indexes for active alerts
CREATE INDEX idx_active_alerts ON fraud_alerts(created_at DESC) 
WHERE status IN ('OPEN', 'INVESTIGATING');

-- Materialized view for dashboard (refresh every 5 minutes)
CREATE MATERIALIZED VIEW dashboard_summary AS
SELECT 
    organization_id,
    DATE(created_at) as date,
    COUNT(*) as total_transactions,
    SUM(CASE WHEN status = 'FLAGGED' THEN 1 ELSE 0 END) as flagged_count,
    AVG(amount) as avg_amount
FROM transactions
GROUP BY organization_id, DATE(created_at);

CREATE UNIQUE INDEX ON dashboard_summary(organization_id, date);
```

---

## 🔌 API DESIGN (PRODUCTION-READY)

### Authentication

```http
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
GET  /api/v1/auth/me
```

### Transactions

```http
POST   /api/v1/transactions
Headers: Idempotency-Key: <uuid>

GET    /api/v1/transactions?page=0&size=20&status=FLAGGED

GET    /api/v1/transactions/{id}

POST   /api/v1/transactions/upload
Content-Type: multipart/form-data
Body: CSV file (streaming)

POST   /api/v1/transactions/{id}/analyze
```

### Fraud Analysis

```http
POST   /api/v1/fraud/analyze
Body: { transactionIds: [uuid1, uuid2, ...] }

GET    /api/v1/fraud/rules

POST   /api/v1/fraud/rules
Body: { name, ruleType, config, enabled }

PATCH  /api/v1/fraud/rules/{id}
Body: { enabled: false }
```

### Alerts

```http
GET    /api/v1/alerts?status=OPEN&severity=HIGH&page=0&size=20

GET    /api/v1/alerts/{id}

PATCH  /api/v1/alerts/{id}/status
Body: { status: "INVESTIGATING" }

POST   /api/v1/alerts/{id}/review
Body: { decision: "FALSE_POSITIVE", notes: "..." }

GET    /api/v1/alerts/{id}/explanation
```

### Dashboard

```http
GET    /api/v1/dashboard/summary
Query: startDate, endDate

GET    /api/v1/dashboard/fraud-trend
Query: period (day|week|month), startDate, endDate

GET    /api/v1/dashboard/risk-distribution

GET    /api/v1/dashboard/top-merchants?limit=10
```

### Response Format (Consistent)

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "riskScore": 85,
    "level": "HIGH"
  },
  "meta": {
    "timestamp": "2026-06-17T10:30:00Z",
    "requestId": "req-uuid",
    "page": 1,
    "totalPages": 5,
    "totalElements": 100
  }
}
```

### Error Format

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid transaction data",
    "details": {
      "amount": "must be positive",
      "currency": "invalid currency code"
    },
    "timestamp": "2026-06-17T10:30:00Z",
    "requestId": "req-uuid",
    "path": "/api/v1/transactions"
  }
}
```

---

## 🚀 PHASE-BY-PHASE IMPLEMENTATION

### ✅ PHASE 1: CORE ENGINE (Week 1-2)

**Goal**: Working fraud detection system

**Modules**:
- ✅ Auth (JWT)
- ✅ Transaction ingestion (API + CSV)
- ✅ Rule engine (5 rules)
- ✅ Risk scoring
- ✅ Alert generation
- ✅ AI explanation (rule-based)
- ✅ Dashboard APIs

**Success Criteria**:
- Process 1,000 TPS
- P95 latency < 100ms
- 5+ fraud rules working
- Dashboard showing KPIs

---

### ✅ PHASE 2: BEHAVIOR INTELLIGENCE (Week 3)

**Add**:
- User profiling
- Device tracking
- Velocity calculations
- ❌ No cache yet (premature)

---

### ✅ PHASE 3: CASE MANAGEMENT (Week 4)

**Add**:
- Case creation from alerts
- Investigation workflow
- Team collaboration

---

### ✅ PHASE 4: ANALYTICS (Week 5)

**Add**:
- ✅ Caffeine cache (proven need)
- Trend analysis
- Reports

---

### ✅ PHASE 5: REAL AI (Week 6)

**Add**:
- OpenAI integration
- Pattern discovery
- ML risk prediction

---

### ✅ PHASE 6: EVENT-DRIVEN (Week 7-8)

**Add**:
- Kafka
- ✅ Redis cache (distributed)
- Event sourcing
- 10k TPS capability

---

## 📊 MONITORING & OBSERVABILITY

### Key Metrics

```yaml
Business Metrics:
  - transactions_processed_total
  - fraud_detected_total
  - false_positive_rate
  - average_investigation_time_seconds

Technical Metrics:
  - http_request_duration_seconds (P50, P95, P99)
  - fraud_analysis_duration_seconds
  - database_connection_pool_active
  - database_connection_pool_idle
  - jvm_memory_used_bytes
  - jvm_gc_pause_seconds

Alerts:
  - P99 latency > 500ms
  - Error rate > 1%
  - Database connections > 40
  - Fraud spike > baseline + 20%
```

### Structured Logging

```json
{
  "timestamp": "2026-06-17T10:30:00.123Z",
  "level": "INFO",
  "logger": "com.sentineliq.fraud.FraudAnalysisService",
  "requestId": "req-abc-123",
  "userId": "user-456",
  "organizationId": "org-789",
  "event": "FRAUD_DETECTED",
  "transactionId": "txn-xyz",
  "riskScore": 85,
  "triggeredRules": ["HIGH_AMOUNT", "RAPID_TRANSACTION"],
  "processingTimeMs": 45,
  "message": "High-risk transaction detected"
}
```

---

## ✅ WHAT MAKES THIS ELITE?

### 1. **Realistic Performance Targets**
- Phase 1: 1k TPS (achievable)
- Phase 6: 10k TPS (with proper architecture)

### 2. **Proper Technology Choices**
- ✅ Spring MVC (not WebFlux - correct for blocking I/O)
- ✅ PostgreSQL + JPA (proven, stable)
- ✅ Gradual caching (add when needed)

### 3. **Production-Grade Features**
- Idempotency keys
- Audit trail
- Retry logic
- Error categorization
- Data quality layer

### 4. **Explainable AI**
- Structured prompts
- Context building
- Confidence scoring
- Transparent decisions

### 5. **Interview Gold**
- Clear formulas
- Defined behaviors
- Realistic complexity
- Fintech-grade thinking

---

## 🎯 NEXT STEPS

1. ✅ **Architecture**: Complete (this document)
2. 🔄 **Setup**: Spring Initializr (simplified single module)
3. 🔄 **Build**: Phase 1 implementation
4. 🔄 **Test**: Performance benchmarks
5. 🔄 **Deploy**: MVP to production

---

## 🚀 FINAL STATEMENT

**This is not just a fraud detection system.**

**This is a production-grade, fintech-level, interview-ready fraud intelligence platform.**

✅ Realistic  
✅ Explainable  
✅ Scalable  
✅ Enterprise-ready  

**Now go build it.** 🔥

---

**End of Production Architecture Document**

