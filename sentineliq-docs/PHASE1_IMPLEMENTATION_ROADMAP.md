# Phase 1: Implementation Roadmap
## 🗺️ Step-by-Step Build Guide

---

## 📋 OVERVIEW

This document breaks down Phase 1 implementation into **manageable stages**.

Each stage builds upon the previous, ensuring you have a **working system** at every checkpoint.

---

## 🎯 STAGE BREAKDOWN

```
Stage 1: Foundation (Common + Database)     → 2-3 hours
Stage 2: Authentication Module              → 3-4 hours
Stage 3: Transaction Module                 → 4-5 hours
Stage 4: Fraud Rules Engine                 → 5-6 hours
Stage 5: Risk Scoring Engine                → 3-4 hours
Stage 6: Alert System                       → 3-4 hours
Stage 7: AI Explanation (Rule-Based)        → 4-5 hours
Stage 8: Analytics & Dashboard              → 3-4 hours
Stage 9: Integration & Testing              → 4-5 hours
Stage 10: Performance Optimization          → 3-4 hours
───────────────────────────────────────────────────────
Total: ~35-45 hours (1-2 weeks full-time)
```

---

## ✅ STAGE 1: FOUNDATION (2-3 hours)

### Goals
- Setup project structure
- Create common DTOs and exceptions
- Configure database migrations
- Setup global security and error handling

### Tasks

#### 1.1 Create Common DTOs

**File**: `common/dto/ApiResponse.java`
```java
@Getter
@Builder
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private ErrorDetails error;
    private MetaData meta;
    
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .data(data)
            .meta(MetaData.create())
            .build();
    }
    
    public static <T> ApiResponse<T> error(ErrorDetails error) {
        return ApiResponse.<T>builder()
            .success(false)
            .error(error)
            .meta(MetaData.create())
            .build();
    }
}
```

**File**: `common/dto/ErrorResponse.java`
```java
@Getter
@Builder
public class ErrorDetails {
    private String code;
    private String message;
    private Map<String, String> details;
    private String timestamp;
    private String requestId;
    private String path;
}
```

**File**: `common/dto/MetaData.java`
```java
@Getter
@Builder
public class MetaData {
    private String timestamp;
    private String requestId;
    private Integer page;
    private Integer totalPages;
    private Long totalElements;
    
    public static MetaData create() {
        return MetaData.builder()
            .timestamp(Instant.now().toString())
            .requestId(UUID.randomUUID().toString())
            .build();
    }
}
```

#### 1.2 Create Exception Classes

**File**: `common/exception/BusinessException.java`
```java
@Getter
public class BusinessException extends RuntimeException {
    private final String code;
    private final Map<String, String> details;
    
    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
        this.details = new HashMap<>();
    }
    
    public BusinessException(String code, String message, Map<String, String> details) {
        super(message);
        this.code = code;
        this.details = details;
    }
}
```

**File**: `common/exception/GlobalExceptionHandler.java`
```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
        BusinessException ex,
        HttpServletRequest request
    ) {
        log.error("Business exception: {}", ex.getMessage());
        
        ErrorDetails error = ErrorDetails.builder()
            .code(ex.getCode())
            .message(ex.getMessage())
            .details(ex.getDetails())
            .timestamp(Instant.now().toString())
            .requestId(MDC.get("requestId"))
            .path(request.getRequestURI())
            .build();
            
        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(ApiResponse.error(error));
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        ErrorDetails error = ErrorDetails.builder()
            .code("VALIDATION_ERROR")
            .message("Invalid request data")
            .details(errors)
            .timestamp(Instant.now().toString())
            .requestId(MDC.get("requestId"))
            .path(request.getRequestURI())
            .build();
            
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(error));
    }
    
    // Add more handlers...
}
```

#### 1.3 Database Migration (Flyway)

**File**: `src/main/resources/db/migration/V1__initial_schema.sql`

```sql
-- Organizations
CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    plan_type VARCHAR(50) NOT NULL DEFAULT 'BASIC',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'ANALYST',
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_org ON users(organization_id);
CREATE INDEX idx_users_email ON users(email);

-- Transactions
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    transaction_external_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    merchant_id VARCHAR(255) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    country VARCHAR(2),
    device_id VARCHAR(255),
    ip_address VARCHAR(45),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transactions_org ON transactions(organization_id);
CREATE INDEX idx_transactions_ext_id ON transactions(organization_id, transaction_external_id);
CREATE INDEX idx_transactions_user_ts ON transactions(user_id, timestamp DESC);
CREATE INDEX idx_transactions_status ON transactions(status) WHERE status != 'COMPLETED';

-- Idempotency
CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    transaction_id UUID NOT NULL REFERENCES transactions(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_idempotency_key ON idempotency_keys(idempotency_key);

-- Risk Scores
CREATE TABLE risk_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id UUID NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
    score INT NOT NULL CHECK (score >= 0 AND score <= 100),
    level VARCHAR(20) NOT NULL,
    amount_risk INT NOT NULL,
    velocity_risk INT NOT NULL,
    location_risk INT NOT NULL,
    device_risk INT NOT NULL,
    history_risk INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_risk_scores_transaction ON risk_scores(transaction_id);
CREATE INDEX idx_risk_scores_level_score ON risk_scores(level, score DESC);

-- Fraud Alerts
CREATE TABLE fraud_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    transaction_id UUID NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    reason TEXT NOT NULL,
    triggered_rules JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by UUID REFERENCES users(id),
    reviewed_at TIMESTAMP
);

CREATE INDEX idx_alerts_org ON fraud_alerts(organization_id);
CREATE INDEX idx_alerts_status_severity ON fraud_alerts(status, severity, created_at DESC);
CREATE INDEX idx_alerts_transaction ON fraud_alerts(transaction_id);

-- AI Explanations
CREATE TABLE ai_explanations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_id UUID NOT NULL REFERENCES fraud_alerts(id) ON DELETE CASCADE,
    cause TEXT NOT NULL,
    explanation TEXT NOT NULL,
    suggestion TEXT NOT NULL,
    confidence DECIMAL(3, 2) NOT NULL CHECK (confidence >= 0 AND confidence <= 1),
    provider VARCHAR(50) NOT NULL DEFAULT 'rule-based',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_explanations_alert ON ai_explanations(alert_id);

-- Audit Trail
CREATE TABLE audit_trail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    decision_factors JSONB,
    reasoning TEXT,
    ip_address VARCHAR(45),
    result VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_org_ts ON audit_trail(organization_id, timestamp DESC);
CREATE INDEX idx_audit_entity ON audit_trail(entity_type, entity_id);
```

#### 1.4 Global Configuration

**File**: `common/config/WebConfig.java`
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Bean
    public FilterRegistrationBean<RequestIdFilter> requestIdFilter() {
        FilterRegistrationBean<RequestIdFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestIdFilter());
        registrationBean.addUrlPatterns("/api/*");
        return registrationBean;
    }
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000")
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true);
    }
}
```

**File**: `common/util/RequestIdFilter.java`
```java
public class RequestIdFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
        }
    }
}
```

### ✅ Checkpoint 1
- [ ] Common DTOs created
- [ ] Exception handling configured
- [ ] Database schema created
- [ ] Application starts successfully
- [ ] Health endpoint returns 200

---

## ✅ STAGE 2: AUTHENTICATION MODULE (3-4 hours)

### Goals
- User registration and login
- JWT token generation
- Role-based access control
- Multi-tenancy support

### Implementation Details

**Next Document**: `PHASE1_STAGE2_AUTH_MODULE.md`

---

## ✅ STAGE 3: TRANSACTION MODULE (4-5 hours)

### Goals
- Single transaction ingestion
- CSV batch upload (streaming)
- Idempotency handling
- Transaction validation

---

## ✅ STAGE 4: FRAUD RULES ENGINE (5-6 hours)

### Goals
- Rule interface and base classes
- 5 fraud detection rules:
  1. High Amount Rule
  2. Rapid Transaction Rule
  3. Off-Hours Rule
  4. Geographic Anomaly Rule
  5. Blacklisted Merchant Rule
- Rule engine orchestration

---

## ✅ STAGE 5: RISK SCORING ENGINE (3-4 hours)

### Goals
- Risk score calculation
- Component risk calculators:
  - Amount Risk (30%)
  - Velocity Risk (20%)
  - Location Risk (20%)
  - Device Risk (15%)
  - History Risk (15%)
- Risk level classification

---

## ✅ STAGE 6: ALERT SYSTEM (3-4 hours)

### Goals
- Alert creation from high-risk transactions
- Alert management (status updates)
- Alert querying and filtering

---

## ✅ STAGE 7: AI EXPLANATION (4-5 hours)

### Goals
- Rule-based explanation generation (Phase 1)
- Prompt building
- Context aggregation
- Confidence scoring

---

## ✅ STAGE 8: ANALYTICS & DASHBOARD (3-4 hours)

### Goals
- Dashboard summary API
- Fraud trend analysis
- Risk distribution
- Top merchants by fraud

---

## ✅ STAGE 9: INTEGRATION & TESTING (4-5 hours)

### Goals
- End-to-end workflow testing
- Integration tests
- Manual API testing

---

## ✅ STAGE 10: PERFORMANCE OPTIMIZATION (3-4 hours)

### Goals
- Database query optimization
- Connection pool tuning
- Load testing (JMeter/Gatling)
- Achieve 1000 TPS target

---

## 📊 PROGRESS TRACKING

### Week 1
```
Day 1: Stage 1 + Stage 2   (Foundation + Auth)
Day 2: Stage 3             (Transactions)
Day 3: Stage 4             (Rules Engine)
Day 4: Stage 5 + Stage 6   (Risk + Alerts)
Day 5: Stage 7             (AI Explanation)
```

### Week 2
```
Day 6: Stage 8             (Analytics)
Day 7: Stage 9             (Integration)
Day 8: Stage 10            (Performance)
Day 9-10: Buffer/Polish
```

---

## 🎯 SUCCESS CRITERIA (Phase 1 Complete)

### Functional Requirements
- ✅ User can register and login
- ✅ User can upload transactions (CSV or API)
- ✅ System detects fraud in real-time
- ✅ System generates AI explanations
- ✅ Dashboard shows KPIs and charts

### Non-Functional Requirements
- ✅ Process 1,000 TPS
- ✅ P95 latency < 100ms
- ✅ P99 latency < 200ms
- ✅ Zero data loss
- ✅ Idempotent operations

### Code Quality
- ✅ Hexagonal architecture maintained
- ✅ Domain logic in domain layer
- ✅ Clear separation of concerns
- ✅ Unit tests for critical logic
- ✅ Integration tests for workflows

---

## 📚 NEXT DOCUMENTS

1. **PHASE1_STAGE2_AUTH_MODULE.md** - Complete auth implementation
2. **PHASE1_STAGE3_TRANSACTION_MODULE.md** - Transaction ingestion
3. **PHASE1_STAGE4_RULES_ENGINE.md** - Fraud detection rules
4. **PHASE1_STAGE5_RISK_SCORING.md** - Risk calculation
5. ... (and so on)

---

## 🚀 LET'S BUILD!

Start with:
```powershell
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq\sentineliq-backend

# Start database
docker-compose up -d postgres

# Build project
mvn clean install -DskipTests

# Run application
mvn spring-boot:run
```

**You're ready to start Stage 1! 🔥**

---

**End of Implementation Roadmap**

