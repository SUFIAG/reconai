# 🚀 ReconIQ - Complete Deployment Guide

**Production Deployment on AWS EC2 with Docker**

---

## 📋 DEPLOYMENT ARCHITECTURE

```
AWS Cloud
│
├── EC2 Instance (t3.medium or larger)
│   ├── Docker Engine
│   ├── Docker Compose
│   │
│   └── Containers:
│       ├── PostgreSQL (Database)
│       ├── Spring Boot Backend (Port 8080)
│       ├── Next.js Frontend (Port 3000)
│       └── Nginx (Reverse Proxy, Port 80/443)
│
├── Security Group (Firewall)
│   ├── Port 80 (HTTP)
│   ├── Port 443 (HTTPS)
│   └── Port 22 (SSH)
│
└── Route 53 / Domain (Optional)
    └── reconiq.example.com → EC2 Public IP
```

---

## 🔧 PHASE 1: AWS EC2 SETUP

### Step 1: Launch EC2 Instance

```
1. Login to AWS Console
2. Navigate to EC2 → Launch Instance
3. Configuration:
   - Name: reconiq-production
   - AMI: Ubuntu Server 22.04 LTS
   - Instance Type: t3.medium (2 vCPU, 4GB RAM)
   - Key Pair: Create new (download .pem file)
   - Storage: 30 GB gp3
   
4. Network Settings:
   - Create security group: reconiq-sg
   - Allow:
     - SSH (22) - Your IP only
     - HTTP (80) - Anywhere
     - HTTPS (443) - Anywhere
     - Custom TCP (8080) - Your IP (for testing)
     
5. Launch Instance
6. Note the Public IP address
```

### Step 2: Connect to EC2

```powershell
# Windows PowerShell
ssh -i "your-key.pem" ubuntu@YOUR_EC2_PUBLIC_IP

# If permission error:
icacls "your-key.pem" /inheritance:r
icacls "your-key.pem" /grant:r "%username%:R"
```

---

## 🐳 PHASE 2: INSTALL DOCKER & DOCKER COMPOSE

### On EC2 Instance:

```bash
# Update system
sudo apt update && sudo apt upgrade -y

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Add user to docker group
sudo usermod -aG docker ubuntu

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# Verify installation
docker --version
docker-compose --version

# Logout and login again for group changes
exit
# Reconnect via SSH
```

---

## 📦 PHASE 3: PREPARE DEPLOYMENT FILES

### Step 1: Create Project Directory Structure

```bash
# On EC2
mkdir -p ~/reconiq-production
cd ~/reconiq-production

# Create directories
mkdir -p backend frontend nginx postgres-data logs
```

### Step 2: Create docker-compose.yml

```bash
nano docker-compose.yml
```

**docker-compose.yml** (Copy this entire content):

```yaml
version: '3.8'

services:
  # PostgreSQL Database
  postgres:
    image: postgres:15-alpine
    container_name: reconiq-postgres
    restart: always
    environment:
      POSTGRES_DB: reconiq
      POSTGRES_USER: reconiq_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - ./postgres-data:/var/lib/postgresql/data
    networks:
      - reconiq-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U reconiq_user"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Spring Boot Backend
  backend:
    image: openjdk:17-jdk-slim
    container_name: reconiq-backend
    restart: always
    working_dir: /app
    volumes:
      - ./backend:/app
      - ./logs:/app/logs
      - ./data/uploads:/app/data/uploads
    environment:
      SPRING_PROFILES_ACTIVE: production
      DB_HOST: postgres
      DB_PORT: 5432
      DB_NAME: reconiq
      DB_USERNAME: reconiq_user
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      AI_API_KEY: ${AI_API_KEY}
      AI_PROVIDER: openai
      AI_MODEL: gpt-4
      SERVER_PORT: 8080
    command: java -jar reconiq-backend.jar
    depends_on:
      postgres:
        condition: service_healthy
    networks:
      - reconiq-network
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  # Next.js Frontend
  frontend:
    image: node:20-alpine
    container_name: reconiq-frontend
    restart: always
    working_dir: /app
    volumes:
      - ./frontend:/app
    environment:
      NODE_ENV: production
      NEXT_PUBLIC_API_URL: http://backend:8080/api
    command: sh -c "npm install && npm run build && npm start"
    depends_on:
      - backend
    networks:
      - reconiq-network

  # Nginx Reverse Proxy
  nginx:
    image: nginx:alpine
    container_name: reconiq-nginx
    restart: always
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./nginx/ssl:/etc/nginx/ssl:ro
    depends_on:
      - frontend
      - backend
    networks:
      - reconiq-network

networks:
  reconiq-network:
    driver: bridge

volumes:
  postgres-data:
```

### Step 3: Create Nginx Configuration

```bash
mkdir -p nginx/ssl
nano nginx/nginx.conf
```

**nginx/nginx.conf**:

```nginx
events {
    worker_connections 1024;
}

http {
    upstream frontend {
        server frontend:3000;
    }

    upstream backend {
        server backend:8080;
    }

    server {
        listen 80;
        server_name _;

        # Frontend
        location / {
            proxy_pass http://frontend;
            proxy_http_version 1.1;
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection 'upgrade';
            proxy_set_header Host $host;
            proxy_cache_bypass $http_upgrade;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
        }

        # Backend API
        location /api {
            proxy_pass http://backend;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            
            # CORS headers
            add_header 'Access-Control-Allow-Origin' '*' always;
            add_header 'Access-Control-Allow-Methods' 'GET, POST, PUT, DELETE, OPTIONS' always;
            add_header 'Access-Control-Allow-Headers' 'Authorization, Content-Type' always;
        }

        # Health check
        location /health {
            access_log off;
            return 200 "healthy\n";
            add_header Content-Type text/plain;
        }
    }
}
```

### Step 4: Create Environment File

```bash
nano .env
```

**.env**:

```env
# Database
DB_PASSWORD=your_secure_password_here_123!

# JWT Secret (generate with: openssl rand -base64 64)
JWT_SECRET=your_jwt_secret_key_here_min_256_bits

# OpenAI API Key
AI_API_KEY=sk-your-openai-api-key-here

# Application
ENVIRONMENT=production
LOG_LEVEL=INFO
```

**⚠️ IMPORTANT**: Replace all placeholder values with real secrets!

---

## 📤 PHASE 4: DEPLOY APPLICATION CODE

### Option A: Upload via SCP (from your local machine)

#### 1. Build Backend JAR

```powershell
# On your local machine
cd C:\Users\sufyan.abdulghani\Downloads\MVP\reconiq-backend
mvn clean package -DskipTests

# JAR will be in: target/reconiq-backend-0.0.1-SNAPSHOT.jar
```

#### 2. Upload Backend

```powershell
# From your local machine
scp -i "your-key.pem" target/reconiq-backend-0.0.1-SNAPSHOT.jar ubuntu@YOUR_EC2_IP:~/reconiq-production/backend/reconiq-backend.jar
```

#### 3. Upload Frontend

```powershell
# Zip frontend first
cd C:\Users\sufyan.abdulghani\Downloads\MVP
Compress-Archive -Path reconiq-frontend\* -DestinationPath reconiq-frontend.zip

# Upload
scp -i "your-key.pem" reconiq-frontend.zip ubuntu@YOUR_EC2_IP:~/reconiq-production/

# On EC2, extract
cd ~/reconiq-production
unzip reconiq-frontend.zip -d frontend/
rm reconiq-frontend.zip
```

### Option B: Clone from Git (recommended for updates)

```bash
# On EC2
cd ~/reconiq-production

# Clone backend
git clone https://github.com/yourusername/reconiq-backend.git backend-temp
cd backend-temp
mvn clean package -DskipTests
cp target/*.jar ../backend/reconiq-backend.jar
cd ..
rm -rf backend-temp

# Clone frontend
git clone https://github.com/yourusername/reconiq-frontend.git frontend/
```

---

## 🚀 PHASE 5: START APPLICATION

### Step 1: Start Services

```bash
cd ~/reconiq-production

# Start all services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f

# Check specific service
docker-compose logs backend
docker-compose logs frontend
```

### Step 2: Initialize Database

```bash
# The backend will auto-run Flyway migrations on startup
# Check logs to confirm:
docker-compose logs backend | grep Flyway
```

### Step 3: Verify Deployment

```bash
# Test backend health
curl http://localhost:8080/actuator/health

# Test frontend
curl http://localhost:3000

# Test via Nginx
curl http://localhost/
```

---

## 🔐 PHASE 6: SSL CERTIFICATE (HTTPS)

### Option A: Let's Encrypt (Free, Recommended)

```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx -y

# Get certificate (replace with your domain)
sudo certbot --nginx -d reconiq.example.com

# Auto-renewal test
sudo certbot renew --dry-run
```

### Option B: Self-Signed (For Testing)

```bash
cd ~/reconiq-production/nginx/ssl

# Generate self-signed certificate
sudo openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout server.key \
  -out server.crt \
  -subj "/C=US/ST=State/L=City/O=Organization/CN=reconiq.local"

# Update nginx.conf to use SSL
```

---

## 🎯 PHASE 7: POST-DEPLOYMENT

### Create First Admin User

```bash
# Option 1: Via API
curl -X POST http://YOUR_EC2_IP/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@reconiq.com",
    "password": "SecurePassword123!",
    "fullName": "Admin User",
    "organizationName": "ReconIQ"
  }'

# Option 2: Direct database insert
docker exec -it reconiq-postgres psql -U reconiq_user -d reconiq

# SQL to create user (password: 'admin123')
INSERT INTO users (id, email, password_hash, full_name, organization_id, created_at, status)
VALUES (
  'user_001',
  'admin@reconiq.com',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5jQZhLTvQPJZu',
  'Admin User',
  'org_001',
  NOW(),
  'ACTIVE'
);
```

---

## 📊 MONITORING & LOGS

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f backend
docker-compose logs -f frontend

# Last 100 lines
docker-compose logs --tail=100 backend
```

### Monitor Resource Usage

```bash
# Container stats
docker stats

# Disk usage
df -h

# Memory usage
free -h
```

### Application Logs

```bash
# Backend logs
tail -f ~/reconiq-production/logs/reconiq-backend.log

# Nginx access logs
docker exec reconiq-nginx tail -f /var/log/nginx/access.log
```

---

## 🔄 MAINTENANCE COMMANDS

### Update Application

```bash
cd ~/reconiq-production

# Pull latest changes
git pull

# Rebuild backend
cd backend
mvn clean package -DskipTests
cd ..

# Restart services
docker-compose restart backend frontend

# Or full restart
docker-compose down && docker-compose up -d
```

### Backup Database

```bash
# Create backup
docker exec reconiq-postgres pg_dump -U reconiq_user reconiq > backup_$(date +%Y%m%d).sql

# Restore backup
docker exec -i reconiq-postgres psql -U reconiq_user reconiq < backup_20260614.sql
```

### Clean Up

```bash
# Remove stopped containers
docker container prune

# Remove unused images
docker image prune -a

# Remove unused volumes
docker volume prune
```

---

## 🔧 TROUBLESHOOTING

### Backend Not Starting

```bash
# Check logs
docker-compose logs backend

# Common issues:
# 1. Database connection - verify .env DB_PASSWORD
# 2. Port already in use - sudo lsof -i :8080
# 3. JAR file missing - ls -la backend/
```

### Frontend Not Starting

```bash
# Check logs
docker-compose logs frontend

# Common issues:
# 1. npm install fails - check disk space
# 2. Build errors - verify Node version
# 3. API connection - check NEXT_PUBLIC_API_URL
```

### Database Issues

```bash
# Connect to database
docker exec -it reconiq-postgres psql -U reconiq_user -d reconiq

# Check tables
\dt

# Check migrations
SELECT * FROM flyway_schema_history;
```

### High Memory Usage

```bash
# Check memory
free -h

# Restart services
docker-compose restart

# Add swap if needed
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
```

---

## 🔒 SECURITY CHECKLIST

- [ ] Change all default passwords
- [ ] Use strong JWT secret (256+ bits)
- [ ] Restrict SSH to your IP only
- [ ] Enable firewall (ufw)
- [ ] Setup SSL/HTTPS
- [ ] Regular security updates
- [ ] Backup database daily
- [ ] Monitor logs for suspicious activity
- [ ] Disable root SSH login
- [ ] Use environment variables for secrets

---

## 📈 SCALING OPTIONS

### Vertical Scaling (Increase Instance Size)

```
t3.medium  → t3.large  → t3.xlarge
2 vCPU, 4GB → 2 vCPU, 8GB → 4 vCPU, 16GB
```

### Horizontal Scaling (Multiple Instances)

```
Add Load Balancer (ALB)
→ Multiple EC2 instances
→ RDS PostgreSQL (managed)
→ S3 for file storage
```

---

## 💰 COST ESTIMATION

### AWS Costs (Per Month)

```
EC2 t3.medium:    $30-40/month
Storage (30GB):   $3/month
Data Transfer:    $5-10/month
Total:            ~$40-50/month
```

### Optimization Tips

- Use Reserved Instances (save 40%)
- Spot Instances for non-critical (save 70%)
- CloudFront CDN for frontend
- S3 for file storage (cheaper than EBS)

---

## ✅ DEPLOYMENT CHECKLIST

### Pre-Deployment
- [ ] Backend tests pass
- [ ] Frontend builds successfully
- [ ] Environment variables configured
- [ ] Database migrations ready

### Deployment
- [ ] EC2 instance launched
- [ ] Security groups configured
- [ ] Docker installed
- [ ] Application deployed
- [ ] Services running

### Post-Deployment
- [ ] Health checks passing
- [ ] Can login to frontend
- [ ] Can upload files
- [ ] Database accessible
- [ ] Logs monitoring setup
- [ ] Backups configured
- [ ] SSL enabled
- [ ] Domain configured (optional)

---

## 🎯 PRODUCTION URLS

```
Frontend:  http://YOUR_EC2_IP/
Backend:   http://YOUR_EC2_IP/api
Swagger:   http://YOUR_EC2_IP/api/swagger-ui/index.html
Health:    http://YOUR_EC2_IP/api/actuator/health
```

---

## 📚 ADDITIONAL RESOURCES

- [AWS EC2 Documentation](https://docs.aws.amazon.com/ec2/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Let's Encrypt Certbot](https://certbot.eff.org/)
- [Nginx Documentation](https://nginx.org/en/docs/)

---

**Deployment Complete!** 🎉

Your ReconIQ application is now running in production!

