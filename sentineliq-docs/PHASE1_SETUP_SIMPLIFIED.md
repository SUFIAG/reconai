# Phase 1: Spring Setup Guide (Simplified)
## 🚀 Building SentinelIQ Backend - Production Approach

---

## 📋 CRITICAL CHANGES FROM PREVIOUS VERSION

### ❌ REMOVED (Over-engineered)
- Spring WebFlux (conflicts with JPA)
- Multi-module Maven (too complex for Phase 1)
- Separate API Gateway module
- Redis caching (premature)

### ✅ ADDED (Production-ready)
- Spring MVC (correct for blocking I/O)
- Single-module project with package-based modules
- Simplified structure (faster to build)
- Phase-based caching strategy

---

## 🎯 Step 1: Spring Initializr

### Using Web Interface (start.spring.io)

```
Project:      Maven Project
Language:     Java
Spring Boot:  3.2.6
Packaging:    Jar
Java:         21

Group:        com.sentineliq
Artifact:     sentineliq-backend
Name:         sentineliq-backend
Description:  AI-Powered Fraud Intelligence Platform
Package Name: com.sentineliq
```

### Dependencies

```
✅ Spring Web (NOT WebFlux!)
✅ Spring Data JPA
✅ PostgreSQL Driver
✅ Spring Security
✅ Validation
✅ Lombok
✅ Spring Boot Actuator
✅ Spring Boot DevTools
✅ Flyway Migration
```

**Critical**: Do NOT add WebFlux. We're using Spring MVC.

### Download & Extract

Click "Generate" → Extract to:
```
C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq\sentineliq-backend
```

---

## 🏗️ Step 2: Project Structure (Package-Based Modular)

### ✅ SIMPLIFIED STRUCTURE

```
sentineliq-backend/
├── pom.xml                              # Single Maven project
├── src/
│   ├── main/
│   │   ├── java/com/sentineliq/
│   │   │   ├── SentinelIqApplication.java
│   │   │   │
│   │   │   ├── common/                  # Shared utilities
│   │   │   │   ├── dto/
│   │   │   │   │   ├── ApiResponse.java
│   │   │   │   │   ├── ErrorResponse.java
│   │   │   │   │   └── PageResponse.java
│   │   │   │   ├── exception/
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   └── ResourceNotFoundException.java
│   │   │   │   ├── util/
│   │   │   │   │   ├── DateUtils.java
│   │   │   │   │   └── JsonUtils.java
│   │   │   │   └── config/
│   │   │   │       ├── SecurityConfig.java
│   │   │   │       ├── WebConfig.java
│   │   │   │       └── DatabaseConfig.java
│   │   │   │
│   │   │   ├── auth/                     # Auth module
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── User.java
│   │   │   │   │   │   ├── Role.java
│   │   │   │   │   │   └── Organization.java
│   │   │   │   │   ├── service/
│   │   │   │   │   │   └── JwtService.java
│   │   │   │   │   └── exception/
│   │   │   │   │       ├── InvalidTokenException.java
│   │   │   │   │       └── UserNotFoundException.java
│   │   │   │   ├── application/
│   │   │   │   │   ├── port/
│   │   │   │   │   │   ├── in/
│   │   │   │   │   │   │   ├── AuthUseCase.java
│   │   │   │   │   │   │   └── UserManagementUseCase.java
│   │   │   │   │   │   └── out/
│   │   │   │   │   │       ├── UserRepository.java
│   │   │   │   │   │       └── OrganizationRepository.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── AuthService.java
│   │   │   │   └── adapter/
│   │   │   │       ├── in/
│   │   │   │       │   └── rest/
│   │   │   │       │       ├── AuthController.java
│   │   │   │       │       ├── dto/
│   │   │   │       │       │   ├── LoginRequest.java
│   │   │   │       │       │   ├── RegisterRequest.java
│   │   │   │       │       │   └── AuthResponse.java
│   │   │   │       │       └── mapper/
│   │   │   │       │           └── AuthMapper.java
│   │   │   │       └── out/
│   │   │   │           └── persistence/
│   │   │   │               ├── UserJpaRepository.java
│   │   │   │               ├── UserEntity.java
│   │   │   │               └── UserRepositoryAdapter.java
│   │   │   │
│   │   │   ├── transaction/               # Transaction module
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── Transaction.java
│   │   │   │   │   │   ├── TransactionStatus.java
│   │   │   │   │   │   └── TransactionContext.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── TransactionValidator.java
│   │   │   │   ├── application/
│   │   │   │   │   ├── port/
│   │   │   │   │   │   ├── in/
│   │   │   │   │   │   │   ├── IngestTransactionUseCase.java
│   │   │   │   │   │   │   └── AnalyzeTransactionUseCase.java
│   │   │   │   │   │   └── out/
│   │   │   │   │   │       └── TransactionRepository.java
│   │   │   │   │   └── service/
│   │   │   │   │       ├── TransactionService.java
│   │   │   │   │       └── CsvProcessingService.java
│   │   │   │   └── adapter/
│   │   │   │       ├── in/
│   │   │   │       │   └── rest/
│   │   │   │       │       ├── TransactionController.java
│   │   │   │       │       └── dto/
│   │   │   │       └── out/
│   │   │   │           └── persistence/
│   │   │   │               ├── TransactionJpaRepository.java
│   │   │   │               └── TransactionRepositoryAdapter.java
│   │   │   │
│   │   │   ├── fraud/                     # Fraud detection
│   │   │   │   ├── rules/                 # Rule engine
│   │   │   │   │   ├── domain/
│   │   │   │   │   │   ├── model/
│   │   │   │   │   │   │   ├── FraudRule.java (interface)
│   │   │   │   │   │   │   ├── RuleResult.java
│   │   │   │   │   │   │   └── RuleConfig.java
│   │   │   │   │   │   └── service/
│   │   │   │   │   │       ├── HighAmountRule.java
│   │   │   │   │   │       ├── RapidTransactionRule.java
│   │   │   │   │   │       ├── OffHoursRule.java
│   │   │   │   │   │       ├── GeographicAnomalyRule.java
│   │   │   │   │   │       └── BlacklistedMerchantRule.java
│   │   │   │   │   └── application/
│   │   │   │   │       └── service/
│   │   │   │   │           └── RuleEngine.java
│   │   │   │   └── risk/                  # Risk scoring
│   │   │   │       ├── domain/
│   │   │   │       │   ├── model/
│   │   │   │       │   │   ├── RiskScore.java
│   │   │   │       │   │   ├── RiskLevel.java
│   │   │   │       │   │   └── RiskFactor.java
│   │   │   │       │   └── service/
│   │   │   │       │       ├── AmountRiskCalculator.java
│   │   │   │       │       ├── VelocityRiskCalculator.java
│   │   │   │       │       ├── LocationRiskCalculator.java
│   │   │   │       │       ├── DeviceRiskCalculator.java
│   │   │   │       │       └── HistoryRiskCalculator.java
│   │   │   │       └── application/
│   │   │   │           └── service/
│   │   │   │               └── RiskScoringService.java
│   │   │   │
│   │   │   ├── alert/                     # Alert management
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── FraudAlert.java
│   │   │   │   │   │   ├── AlertSeverity.java
│   │   │   │   │   │   └── AlertStatus.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── AlertThresholdService.java
│   │   │   │   ├── application/
│   │   │   │   │   ├── port/
│   │   │   │   │   │   ├── in/
│   │   │   │   │   │   │   └── ManageAlertUseCase.java
│   │   │   │   │   │   └── out/
│   │   │   │   │   │       └── AlertRepository.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── AlertService.java
│   │   │   │   └── adapter/
│   │   │   │       ├── in/
│   │   │   │       │   └── rest/
│   │   │   │       │       ├── AlertController.java
│   │   │   │       │       └── dto/
│   │   │   │       └── out/
│   │   │   │           └── persistence/
│   │   │   │               └── AlertJpaRepository.java
│   │   │   │
│   │   │   ├── ai/                        # AI explanation
│   │   │   │   ├── domain/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── AIExplanation.java
│   │   │   │   │   │   └── Confidence.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── PromptTemplateService.java
│   │   │   │   ├── application/
│   │   │   │   │   ├── prompt/
│   │   │   │   │   │   └── PromptBuilder.java
│   │   │   │   │   ├── context/
│   │   │   │   │   │   └── ContextBuilder.java
│   │   │   │   │   ├── parser/
│   │   │   │   │   │   └── ResponseParser.java
│   │   │   │   │   └── service/
│   │   │   │   │       ├── ExplanationService.java
│   │   │   │   │       └── ConfidenceScorer.java
│   │   │   │   └── adapter/
│   │   │   │       ├── in/
│   │   │   │       │   └── rest/
│   │   │   │       │       └── AIController.java
│   │   │   │       └── out/
│   │   │   │           ├── llm/
│   │   │   │           │   ├── LLMClient.java (interface)
│   │   │   │           │   ├── RuleBasedLLM.java (Phase 1)
│   │   │   │           │   └── OpenAIClient.java (Phase 5)
│   │   │   │           └── persistence/
│   │   │   │               └── AIExplanationRepository.java
│   │   │   │
│   │   │   ├── analytics/                 # Dashboard & analytics
│   │   │   │   ├── domain/
│   │   │   │   │   └── model/
│   │   │   │   │       ├── DashboardSummary.java
│   │   │   │   │       ├── FraudTrend.java
│   │   │   │   │       └── RiskDistribution.java
│   │   │   │   ├── application/
│   │   │   │   │   └── service/
│   │   │   │   │       ├── DashboardService.java
│   │   │   │   │       └── ReportingService.java
│   │   │   │   └── adapter/
│   │   │   │       └── in/
│   │   │   │           └── rest/
│   │   │   │               └── DashboardController.java
│   │   │   │
│   │   │   └── audit/                     # Audit trail
│   │   │       ├── domain/
│   │   │       │   └── model/
│   │   │       │       ├── AuditTrail.java
│   │   │       │       ├── AuditAction.java
│   │   │       │       └── AuditResult.java
│   │   │       ├── application/
│   │   │       │   └── service/
│   │   │       │       └── AuditService.java
│   │   │       └── adapter/
│   │   │           └── out/
│   │   │               └── persistence/
│   │   │                   └── AuditRepository.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── db/
│   │       │   └── migration/
│   │       │       ├── V1__initial_schema.sql
│   │       │       ├── V2__seed_data.sql
│   │       │       └── V3__indexes.sql
│   │       └── templates/
│   │           └── ai/
│   │               └── fraud_explanation_prompt.txt
│   │
│   └── test/
│       └── java/com/sentineliq/
│           ├── auth/
│           ├── transaction/
│           ├── fraud/
│           └── integration/
│
├── docker-compose.yml
├── init-db.sql
├── prometheus.yml
├── .gitignore
└── README.md
```

---

## 📦 Step 3: POM Configuration (Simplified)

### Root `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.6</version>
        <relativePath/>
    </parent>

    <groupId>com.sentineliq</groupId>
    <artifactId>sentineliq-backend</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <name>SentinelIQ Backend</name>
    <description>AI-Powered Fraud Intelligence Platform</description>

    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        
        <!-- Dependency Versions -->
        <lombok.version>1.18.32</lombok.version>
        <mapstruct.version>1.5.5.Final</mapstruct.version>
        <jjwt.version>0.12.5</jjwt.version>
        <opencsv.version>5.9</opencsv.version>
        <commons-lang3.version>3.14.0</commons-lang3.version>
        <guava.version>33.2.0-jre</guava.version>
    </properties>

    <dependencies>
        <!-- ✅ Spring MVC (NOT WebFlux) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        
        <!-- Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        
        <!-- ❌ NO Caching in Phase 1 (add in Phase 4) -->
        
        <!-- CSV Processing -->
        <dependency>
            <groupId>com.opencsv</groupId>
            <artifactId>opencsv</artifactId>
            <version>${opencsv.version}</version>
        </dependency>
        
        <!-- Monitoring -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-registry-prometheus</artifactId>
        </dependency>
        
        <!-- Utilities -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
            <version>${mapstruct.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
            <version>${commons-lang3.version}</version>
        </dependency>
        <dependency>
            <groupId>com.google.guava</groupId>
            <artifactId>guava</artifactId>
            <version>${guava.version}</version>
        </dependency>
        
        <!-- DevTools -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
            
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
                <configuration>
                    <source>21</source>
                    <target>21</target>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${lombok.version}</version>
                        </path>
                        <path>
                            <groupId>org.mapstruct</groupId>
                            <artifactId>mapstruct-processor</artifactId>
                            <version>${mapstruct.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## ⚙️ Step 4: Configuration Files

### `application.yml` (Optimized for Performance)

```yaml
spring:
  application:
    name: sentineliq-api

  datasource:
    url: jdbc:postgresql://localhost:5432/sentineliq
    username: sentineliq_user
    password: sentineliq_pass
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
      connection-timeout: 10000
      idle-timeout: 300000
      max-lifetime: 600000
      leak-detection-threshold: 60000
      pool-name: SentinelIQ-HikariCP
      # Performance optimizations
      auto-commit: false
      connection-test-query: SELECT 1

  jpa:
    hibernate:
      ddl-auto: validate  # Flyway handles schema
    show-sql: false
    open-in-view: false  # Performance best practice
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: false
        # Batch optimizations
        jdbc:
          batch_size: 50
          fetch_size: 50
          batch_versioned_data: true
        order_inserts: true
        order_updates: true
        # Query optimizations
        query:
          in_clause_parameter_padding: true
          plan_cache_max_size: 2048
        # Connection management
        connection:
          provider_disables_autocommit: true

  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
    validate-on-migrate: true

  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB
      enabled: true

  # ❌ NO cache configuration in Phase 1

  # Threading (optimized for throughput)
  task:
    execution:
      pool:
        core-size: 20
        max-size: 50
        queue-capacity: 100

server:
  port: 8080
  compression:
    enabled: true
    mime-types: application/json,application/xml,text/html,text/xml,text/plain
  http2:
    enabled: true
  tomcat:
    threads:
      max: 200
      min-spare: 10
    max-connections: 10000
    accept-count: 100

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}

logging:
  level:
    root: INFO
    com.sentineliq: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} [%X{requestId}] - %msg%n"
  file:
    name: logs/sentineliq.log

sentineliq:
  security:
    jwt:
      secret: ${JWT_SECRET:your-secret-key-change-in-production-must-be-at-least-512-bits-long}
      expiration: 900000  # 15 minutes
      refresh-expiration: 2592000000  # 30 days
  fraud:
    rules:
      high-amount-threshold: 10000
      rapid-transaction-window-seconds: 600
      rapid-transaction-count: 5
      off-hours-start: 2
      off-hours-end: 5
  ai:
    provider: rule-based  # Phase 1: rule-based, Phase 5: openai
    timeout-seconds: 5
    max-retries: 3
```

---

## 🐳 Step 5: Docker Setup (Same as before)

### `docker-compose.yml`

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    container_name: sentineliq-postgres
    environment:
      POSTGRES_DB: sentineliq
      POSTGRES_USER: sentineliq_user
      POSTGRES_PASSWORD: sentineliq_pass
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-db.sql:/docker-entrypoint-initdb.d/init-db.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U sentineliq_user -d sentineliq"]
      interval: 10s
      timeout: 5s
      retries: 5

  prometheus:
    image: prom/prometheus:latest
    container_name: sentineliq-prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus_data:/prometheus

  grafana:
    image: grafana/grafana:latest
    container_name: sentineliq-grafana
    ports:
      - "3001:3000"
    volumes:
      - grafana_data:/var/lib/grafana
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
    depends_on:
      - prometheus

volumes:
  postgres_data:
  prometheus_data:
  grafana_data:
```

---

## 🔧 Step 6: Create Directory Structure Script

### PowerShell Script

Save as `create-structure.ps1`:

```powershell
$baseJavaPath = "src\main\java\com\sentineliq"

$packages = @(
    "common\dto",
    "common\exception",
    "common\util",
    "common\config",
    
    "auth\domain\model",
    "auth\domain\service",
    "auth\domain\exception",
    "auth\application\port\in",
    "auth\application\port\out",
    "auth\application\service",
    "auth\adapter\in\rest",
    "auth\adapter\in\rest\dto",
    "auth\adapter\in\rest\mapper",
    "auth\adapter\out\persistence",
    
    "transaction\domain\model",
    "transaction\domain\service",
    "transaction\application\port\in",
    "transaction\application\port\out",
    "transaction\application\service",
    "transaction\adapter\in\rest",
    "transaction\adapter\in\rest\dto",
    "transaction\adapter\out\persistence",
    
    "fraud\rules\domain\model",
    "fraud\rules\domain\service",
    "fraud\rules\application\service",
    "fraud\risk\domain\model",
    "fraud\risk\domain\service",
    "fraud\risk\application\service",
    
    "alert\domain\model",
    "alert\domain\service",
    "alert\application\port\in",
    "alert\application\port\out",
    "alert\application\service",
    "alert\adapter\in\rest",
    "alert\adapter\in\rest\dto",
    "alert\adapter\out\persistence",
    
    "ai\domain\model",
    "ai\domain\service",
    "ai\application\prompt",
    "ai\application\context",
    "ai\application\parser",
    "ai\application\service",
    "ai\adapter\in\rest",
    "ai\adapter\out\llm",
    "ai\adapter\out\persistence",
    
    "analytics\domain\model",
    "analytics\application\service",
    "analytics\adapter\in\rest",
    
    "audit\domain\model",
    "audit\application\service",
    "audit\adapter\out\persistence"
)

Write-Host "Creating directory structure..." -ForegroundColor Green

foreach ($package in $packages) {
    $path = "$baseJavaPath\$package"
    New-Item -ItemType Directory -Path $path -Force | Out-Null
    Write-Host "✅ Created: $path" -ForegroundColor Cyan
}

# Create resources directories
$resourceDirs = @(
    "src\main\resources\db\migration",
    "src\main\resources\templates\ai",
    "src\test\java\com\sentineliq\auth",
    "src\test\java\com\sentineliq\transaction",
    "src\test\java\com\sentineliq\fraud",
    "src\test\java\com\sentineliq\integration"
)

foreach ($dir in $resourceDirs) {
    New-Item -ItemType Directory -Path $dir -Force | Out-Null
    Write-Host "✅ Created: $dir" -ForegroundColor Cyan
}

Write-Host "`n✅ Directory structure created successfully!" -ForegroundColor Green
```

Run it:
```powershell
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq\sentineliq-backend
.\create-structure.ps1
```

---

## 🚀 Step 7: Build & Run

### Build
```powershell
mvn clean install -DskipTests
```

### Start Infrastructure
```powershell
docker-compose up -d
```

### Run Application
```powershell
mvn spring-boot:run
```

### Verify
```powershell
curl http://localhost:8080/actuator/health
```

---

## ✅ What You Have Now

✅ **Single-module project** (simple, fast)  
✅ **Package-based modular structure** (can split later)  
✅ **Spring MVC** (correct for JPA)  
✅ **No premature optimization** (no cache yet)  
✅ **Production-ready config** (HikariCP optimized)  
✅ **Monitoring ready** (Prometheus + Grafana)  

---

## 🎯 Next Steps

1. ✅ **Structure**: Complete
2. 🔄 **Implement**: Shared DTOs & exceptions
3. 🔄 **Build**: Auth module
4. 🔄 **Build**: Transaction module
5. 🔄 **Build**: Fraud detection
6. 🔄 **Test**: Performance

**Next Document**: `PHASE1_IMPLEMENTATION_STAGE1.md`

---

**Now START BUILDING! 🔥**

