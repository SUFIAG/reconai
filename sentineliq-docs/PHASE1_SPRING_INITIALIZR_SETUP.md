# Phase 1: Spring Initializr Setup Guide
## 🚀 Building SentinelIQ Backend from Scratch

---

## 📋 Overview

This guide will walk you through setting up the SentinelIQ backend using Spring Initializr, creating a multi-module Maven project with hexagonal architecture.

---

## 🎯 Step 1: Spring Initializr Configuration

### Option A: Using Web Interface (start.spring.io)

#### Basic Project Settings
```
Project: Maven
Language: Java
Spring Boot: 3.2.6 (or latest 3.2.x)
Packaging: Jar
Java: 21

Group: com.sentineliq
Artifact: sentineliq-backend
Name: SentinelIQ Backend
Description: AI-Powered Fraud Intelligence Platform
Package: com.sentineliq
```

#### Dependencies to Add
```
Spring Web
Spring Data JPA
PostgreSQL Driver
Spring Security
OAuth2 Resource Server
Validation
Lombok
Spring Boot Actuator
Spring Boot DevTools
Flyway Migration
```

#### Click "Generate" to download the ZIP file.

---

### Option B: Using Maven Command

```powershell
# Navigate to your workspace
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq

# Create directory
New-Item -ItemType Directory -Path sentineliq-backend

# Download from Spring Initializr
curl https://start.spring.io/starter.zip `
  -d type=maven-project `
  -d language=java `
  -d bootVersion=3.2.6 `
  -d groupId=com.sentineliq `
  -d artifactId=sentineliq-backend `
  -d name=sentineliq-backend `
  -d description="AI-Powered Fraud Intelligence Platform" `
  -d packageName=com.sentineliq `
  -d packaging=jar `
  -d javaVersion=21 `
  -d dependencies=web,data-jpa,postgresql,security,oauth2-resource-server,validation,lombok,actuator,devtools,flyway `
  -o sentineliq-backend.zip

# Extract
Expand-Archive -Path sentineliq-backend.zip -DestinationPath sentineliq-backend
```

---

## 🏗️ Step 2: Convert to Multi-Module Maven Project

### Root POM Structure

After downloading from Spring Initializr, restructure the project:

```
sentineliq-backend/
├── pom.xml                  # Parent POM
├── .gitignore
├── README.md
├── docker-compose.yml
├── shared-kernel/           # Module
├── auth-module/             # Module
├── transaction-module/      # Module
├── rules-module/            # Module
├── risk-module/             # Module
├── alert-module/            # Module
├── ai-module/               # Module
├── analytics-module/        # Module
├── api-gateway/             # Module (main app)
└── infrastructure/          # Module (config, utils)
```

---

## 📦 Step 3: Root POM Configuration

### Parent POM (Root `pom.xml`)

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
    <packaging>pom</packaging>

    <name>SentinelIQ Backend</name>
    <description>AI-Powered Fraud Intelligence Platform</description>

    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        
        <!-- Dependency Versions -->
        <spring.boot.version>3.2.6</spring.boot.version>
        <lombok.version>1.18.32</lombok.version>
        <mapstruct.version>1.5.5.Final</mapstruct.version>
        <jjwt.version>0.12.5</jjwt.version>
        <caffeine.version>3.1.8</caffeine.version>
        <opencsv.version>5.9</opencsv.version>
        <commons-lang3.version>3.14.0</commons-lang3.version>
        <guava.version>33.2.0-jre</guava.version>
    </properties>

    <modules>
        <module>shared-kernel</module>
        <module>auth-module</module>
        <module>transaction-module</module>
        <module>rules-module</module>
        <module>risk-module</module>
        <module>alert-module</module>
        <module>ai-module</module>
        <module>analytics-module</module>
        <module>infrastructure</module>
        <module>api-gateway</module>
    </modules>

    <dependencyManagement>
        <dependencies>
            <!-- Internal Modules -->
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>shared-kernel</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>auth-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>transaction-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>rules-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>risk-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>alert-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>ai-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>analytics-module</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.sentineliq</groupId>
                <artifactId>infrastructure</artifactId>
                <version>${project.version}</version>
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

            <!-- Caching -->
            <dependency>
                <groupId>com.github.ben-manes.caffeine</groupId>
                <artifactId>caffeine</artifactId>
                <version>${caffeine.version}</version>
            </dependency>

            <!-- CSV Processing -->
            <dependency>
                <groupId>com.opencsv</groupId>
                <artifactId>opencsv</artifactId>
                <version>${opencsv.version}</version>
            </dependency>

            <!-- Utilities -->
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

            <!-- MapStruct -->
            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct</artifactId>
                <version>${mapstruct.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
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
        </pluginManagement>
    </build>
</project>
```

---

## 📦 Step 4: Module POM Templates

### Template for Domain Modules (e.g., auth-module)

**`auth-module/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.sentineliq</groupId>
        <artifactId>sentineliq-backend</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>auth-module</artifactId>
    <name>Auth Module</name>
    <description>Authentication and authorization module</description>

    <dependencies>
        <!-- Internal Dependencies -->
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>shared-kernel</artifactId>
        </dependency>

        <!-- Spring -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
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
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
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
</project>
```

### Shared Kernel Module

**`shared-kernel/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.sentineliq</groupId>
        <artifactId>sentineliq-backend</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>shared-kernel</artifactId>
    <name>Shared Kernel</name>
    <description>Shared types, DTOs, and utilities</description>

    <dependencies>
        <!-- Minimal dependencies -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
        </dependency>
    </dependencies>
</project>
```

### API Gateway Module (Main Application)

**`api-gateway/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.sentineliq</groupId>
        <artifactId>sentineliq-backend</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>

    <artifactId>api-gateway</artifactId>
    <name>API Gateway</name>
    <description>Main application with REST controllers</description>

    <dependencies>
        <!-- All Module Dependencies -->
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>shared-kernel</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>auth-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>transaction-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>rules-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>risk-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>alert-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>ai-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>analytics-module</artifactId>
        </dependency>
        <dependency>
            <groupId>com.sentineliq</groupId>
            <artifactId>infrastructure</artifactId>
        </dependency>

        <!-- Spring Boot -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Database -->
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

        <!-- Monitoring -->
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-registry-prometheus</artifactId>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 🗂️ Step 5: Create Module Directory Structure

### PowerShell Script to Create Structure

```powershell
# Navigate to backend directory
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq\sentineliq-backend

# Function to create module structure
function New-Module {
    param($moduleName)
    
    $basePath = "$moduleName\src\main\java\com\sentineliq\$moduleName"
    $testPath = "$moduleName\src\test\java\com\sentineliq\$moduleName"
    $resourcePath = "$moduleName\src\main\resources"
    
    # Create directories
    New-Item -ItemType Directory -Path "$basePath\domain\model" -Force
    New-Item -ItemType Directory -Path "$basePath\domain\service" -Force
    New-Item -ItemType Directory -Path "$basePath\domain\event" -Force
    New-Item -ItemType Directory -Path "$basePath\domain\exception" -Force
    New-Item -ItemType Directory -Path "$basePath\application\port\in" -Force
    New-Item -ItemType Directory -Path "$basePath\application\port\out" -Force
    New-Item -ItemType Directory -Path "$basePath\application\service" -Force
    New-Item -ItemType Directory -Path "$basePath\adapter\in\rest" -Force
    New-Item -ItemType Directory -Path "$basePath\adapter\out\persistence" -Force
    New-Item -ItemType Directory -Path "$basePath\adapter\out\cache" -Force
    New-Item -ItemType Directory -Path "$basePath\infrastructure\config" -Force
    New-Item -ItemType Directory -Path "$basePath\infrastructure\mapper" -Force
    New-Item -ItemType Directory -Path "$testPath" -Force
    New-Item -ItemType Directory -Path "$resourcePath" -Force
}

# Create all modules
$modules = @(
    "shared-kernel",
    "auth-module",
    "transaction-module",
    "rules-module",
    "risk-module",
    "alert-module",
    "ai-module",
    "analytics-module",
    "infrastructure",
    "api-gateway"
)

foreach ($module in $modules) {
    Write-Host "Creating module: $module"
    New-Module -moduleName $module
}

Write-Host "✅ All module structures created!"
```

---

## ⚙️ Step 6: Configuration Files

### Application Configuration (api-gateway)

**`api-gateway/src/main/resources/application.yml`**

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

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: false
        jdbc:
          batch_size: 50
          fetch_size: 50
        order_inserts: true
        order_updates: true
        query:
          in_clause_parameter_padding: true

  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
    validate-on-migrate: true

  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB

  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=10000,expireAfterWrite=3600s

server:
  port: 8080
  compression:
    enabled: true
  http2:
    enabled: true

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true

logging:
  level:
    root: INFO
    com.sentineliq: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

sentineliq:
  security:
    jwt:
      secret: ${JWT_SECRET:your-secret-key-change-in-production-must-be-at-least-512-bits}
      expiration: 900000  # 15 minutes
      refresh-expiration: 2592000000  # 30 days
  fraud:
    rules:
      high-amount-threshold: 10000
      rapid-transaction-window-seconds: 600
      rapid-transaction-count: 5
  ai:
    provider: rule-based  # Phase 1: rule-based, Phase 5: openai
```

**`api-gateway/src/main/resources/application-dev.yml`**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/sentineliq_dev
  jpa:
    show-sql: true

logging:
  level:
    com.sentineliq: DEBUG
```

**`api-gateway/src/main/resources/application-prod.yml`**

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    show-sql: false

logging:
  level:
    com.sentineliq: INFO

sentineliq:
  security:
    jwt:
      secret: ${JWT_SECRET}
```

---

## 🐳 Step 7: Docker Compose Setup

**`docker-compose.yml`**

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

  redis:
    image: redis:7-alpine
    container_name: sentineliq-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 3s
      retries: 5

  prometheus:
    image: prom/prometheus:latest
    container_name: sentineliq-prometheus
    ports:
      - "9090:9090"
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus_data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'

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
  redis_data:
  prometheus_data:
  grafana_data:
```

**`init-db.sql`**

```sql
-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- Create schemas
CREATE SCHEMA IF NOT EXISTS audit;
CREATE SCHEMA IF NOT EXISTS analytics;

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE sentineliq TO sentineliq_user;
GRANT ALL PRIVILEGES ON SCHEMA public TO sentineliq_user;
GRANT ALL PRIVILEGES ON SCHEMA audit TO sentineliq_user;
GRANT ALL PRIVILEGES ON SCHEMA analytics TO sentineliq_user;
```

**`prometheus.yml`**

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'sentineliq'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['host.docker.internal:8080']
```

---

## 🔧 Step 8: Build and Run

### Build the Project

```powershell
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq\sentineliq-backend

# Clean and build
mvn clean install -DskipTests

# Build with tests
mvn clean install
```

### Start Infrastructure

```powershell
# Start Docker services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f postgres
```

### Run the Application

```powershell
# Run from api-gateway module
cd api-gateway
mvn spring-boot:run

# Or run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or run the JAR
java -jar target/api-gateway-1.0.0-SNAPSHOT.jar
```

---

## ✅ Step 9: Verify Setup

### Health Check

```powershell
# Check application health
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}
```

### Database Connection

```powershell
# Connect to PostgreSQL
docker exec -it sentineliq-postgres psql -U sentineliq_user -d sentineliq

# List tables (should be empty initially)
\dt
```

### Prometheus Metrics

```powershell
# Access metrics
curl http://localhost:8080/actuator/prometheus

# View in browser
start http://localhost:9090
```

---

## 📁 Final Project Structure

```
sentineliq-backend/
├── pom.xml                          # Parent POM
├── docker-compose.yml
├── init-db.sql
├── prometheus.yml
├── .gitignore
├── README.md
│
├── shared-kernel/
│   ├── pom.xml
│   └── src/
│       └── main/java/com/sentineliq/shared/
│           ├── dto/
│           ├── enums/
│           ├── exception/
│           └── util/
│
├── auth-module/
│   ├── pom.xml
│   └── src/
│       └── main/java/com/sentineliq/auth/
│           ├── domain/
│           │   ├── model/           # User, Role entities
│           │   ├── service/         # Domain services
│           │   └── exception/
│           ├── application/
│           │   ├── port/
│           │   │   ├── in/          # AuthUseCase
│           │   │   └── out/         # UserRepository port
│           │   └── service/         # AuthService
│           ├── adapter/
│           │   ├── in/rest/         # AuthController
│           │   └── out/persistence/ # JPA implementation
│           └── infrastructure/
│               └── config/          # Security config
│
├── transaction-module/
│   ├── pom.xml
│   └── src/main/java/com/sentineliq/transaction/
│       ├── domain/
│       │   └── model/               # Transaction entity
│       ├── application/
│       │   ├── port/in/             # IngestTransactionUseCase
│       │   └── service/             # TransactionService
│       └── adapter/
│           ├── in/rest/             # TransactionController
│           └── out/persistence/     # TransactionRepository
│
├── rules-module/
│   └── src/main/java/com/sentineliq/rules/
│       ├── domain/
│       │   ├── model/               # FraudRule
│       │   └── service/             # RuleEvaluator
│       └── application/
│           └── service/             # RuleEngine
│
├── risk-module/
│   └── src/main/java/com/sentineliq/risk/
│       ├── domain/
│       │   └── model/               # RiskScore
│       └── application/
│           └── service/             # RiskScoringService
│
├── alert-module/
│   └── src/main/java/com/sentineliq/alert/
│       ├── domain/
│       │   └── model/               # FraudAlert
│       └── application/
│           └── service/             # AlertService
│
├── ai-module/
│   └── src/main/java/com/sentineliq/ai/
│       ├── domain/
│       │   └── model/               # AIExplanation
│       └── application/
│           └── service/             # ExplanationService
│
├── analytics-module/
│   └── src/main/java/com/sentineliq/analytics/
│       └── application/
│           └── service/             # DashboardService
│
├── infrastructure/
│   └── src/main/java/com/sentineliq/infrastructure/
│       ├── config/                  # Global configs
│       ├── exception/               # Global exception handler
│       └── util/                    # Common utilities
│
└── api-gateway/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/sentineliq/
        │   │   └── SentinelIqApplication.java
        │   └── resources/
        │       ├── application.yml
        │       ├── application-dev.yml
        │       ├── application-prod.yml
        │       └── db/migration/   # Flyway migrations
        │           └── V1__initial_schema.sql
        └── test/
```

---

## 🎯 Next Steps

1. ✅ **Project Structure**: Done
2. ✅ **Dependencies**: Configured
3. ✅ **Database**: Ready
4. 🔄 **Phase 1 Implementation**: Start coding modules
5. 🔄 **Database Migrations**: Create Flyway scripts
6. 🔄 **Testing**: Write unit and integration tests

---

## 🚀 Ready to Code!

Your project is now set up with:
- ✅ Multi-module Maven structure
- ✅ Hexagonal architecture
- ✅ Docker infrastructure
- ✅ Configuration management
- ✅ Monitoring setup

**Next Document**: `PHASE1_STAGE1_SHARED_KERNEL.md`

This will guide you through implementing the shared kernel and first domain modules.

---

**End of Spring Initializr Setup Guide**

