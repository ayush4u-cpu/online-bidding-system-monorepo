# Online Bidding System

A cloud-ready, real-time online auction platform built with **Spring Boot microservices**, **React (Vite)**, **MySQL / AWS RDS**, **Python FastAPI + Gemini AI**, **Docker**, **AWS (EC2, ECR, S3, Parameter Store)**, and **Jenkins CI/CD**.

The system supports secure auctions with live bidding, role-based access, wallet management, delivery assignment, AI-powered product description generation, secure AWS S3 product image storage, and production deployment on AWS.

---

## Features

* JWT authentication and authorization (access + refresh tokens)
* Role-based access: Admin, Seller, Buyer, Delivery Partner
* Real-time live bidding over WebSockets (STOMP via API gateway `/ws`)
* Product and category management
* AI-powered product description generation using Gemini
* Wallet management and trusted internal settlement
* Order management and delivery assignment
* AWS S3 product image storage
* Private S3 bucket with pre-signed URLs for secure browser image access
* MySQL locally / AWS RDS in production
* Dockerized services with per-service Jenkins pipelines
* AWS Parameter Store for production secrets and service URLs
* Local development support with AWS RDS, S3, and Gemini integration
* agile model using jira for project management and bug tracking

---

## Repository structure

```text
online-bidding-system-monorepo/
├── frontend/                 # React + Vite SPA
├── ai-service/               # Python FastAPI + Gemini AI service (:8086)
├── backend/
│   ├── api-gateway/          # Spring Cloud Gateway (:8080)
│   ├── user-service/         # Auth + users (:8081)
│   ├── product-service/      # Products + categories + S3 images (:8082)
│   ├── wallet-service/       # Wallets + transactions (:8083)
│   ├── order-service/        # Orders + delivery (:8084)
│   └── bid-service/          # Bids + WebSocket (:8085)
├── ci/jenkins/               # Optional Jenkins Docker Compose on EC2
├── jenkins/                  # Shared pipeline groovy helpers
├── scripts/                  # deploy.sh / rollback.sh used on EC2
├── start-backend.ps1         # Local: start all backend + AI services
├── Jenkinsfile               # Root pipeline reference (services use their own)
├── .env.example              # Local env template (copy to .env — never commit .env)
├── README.md                 # This file — run guide + structure
├── architecture.md           # Who / what / where / how / why + diagrams
└── IMPLEMENTATION_NOTES.md   # Feature / architecture change notes
```

Browser traffic in production:

* SPA → `http://<edge-eip>/` (port **80`)
* API / WebSocket → `http://<edge-eip>:8080` (API gateway)
* AI requests → routed through the API gateway to the AI service

---

## Technology stack

### Frontend

* React 19 + Vite
* React Router, Bootstrap / React-Bootstrap
* Centralized API client (`frontend/src/api/client.js`) via `VITE_API_BASE_URL`
* STOMP WebSocket (`@stomp/stompjs`, SockJS) through the gateway
* `react-toastify` for success/error feedback

### Backend

* Java / Spring Boot
* Spring Security + JWT
* Spring Data JPA
* Spring Cloud Gateway
* REST APIs
* WebSocket (STOMP) on bid-service, exposed through the gateway

### AI Service

* Python 3.11
* FastAPI
* Uvicorn
* Gemini Generative AI API
* AI-powered product description generation
* AI service runs locally on port `8086`
* Requests are routed through the API gateway

### Data and cloud

* MySQL (local) / AWS RDS (production)
* AWS EC2
* AWS ECR
* AWS S3
* AWS Systems Manager Parameter Store
* AWS IAM
* AWS CLI
* Docker on EC2 hosts

### DevOps

* Jenkins (per-service `Jenkinsfile` under `backend/<service>/` and `frontend/`)
* Optional Jenkins host setup under `ci/jenkins/`
* Docker image build and ECR push
* EC2 deployment and rollback scripts

### ## Jira Project Tracking

The project was managed using Jira for:

- Sprint planning
- User stories
- Task assignment
- Bug tracking
- Sprint progress
- Team collaboration

[Jira Project Board](https://ayush4u.atlassian.net/jira/software/projects/OBS/boards/34/backlog?atlOrigin=eyJpIjoiOWE5MjhkNDBmMWE0NGRlNTljMWRmZWRlZThiYThiYWQiLCJwIjoiaiJ9)
---

# Prerequisites

## Local development

Install:

* JDK 17+
* Maven on `PATH` or `MAVEN_HOME`
* Node.js 20+
* npm
* Python 3.14
* MySQL 8 if using local MySQL
* Git
* AWS CLI


# Database Structure

Each microservice uses its own database/schema.

Current database names:

```text
bidding_user_db
bidding_product_db
bidding_wallet_db
bidding_order_db
bidding_bid_db
```

For example:

```text
AWS RDS
│
├── bidding_user_db
├── bidding_product_db
├── bidding_wallet_db
├── bidding_order_db
└── bidding_bid_db
```

Spring Data JPA/Hibernate creates and updates the required tables using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

# AWS S3 Product Images

Product images are stored in a private AWS S3 bucket.

Objects follow the structure:

```text
products/
└── <product-id>/
    └── <image-file>
```

Example:

```text
products/1/product-image.jpeg
```

## Secure image access

The S3 bucket is intentionally kept private.

The application does **not** disable S3 Block Public Access and does not make product images publicly readable.

Instead:
The Product Service generates a temporary pre-signed URL when returning product information.

The pre-signed URL is **not permanently stored in the database**.

The database stores the image/object reference, while the temporary URL is generated when required.

This prevents AWS credentials from being exposed to the browser while keeping the S3 bucket private.

---

# How to run locally

## 1. Configure `.env`

From the repository root:

```powershell
copy .env.example .env
```

Edit `.env` and configure:

* RDS credentials
* JWT secret
* wallet internal token
* service URLs
* AWS region
* S3 bucket
* Gemini API key
* Gemini provider/model
* gateway CORS origins

Do not commit `.env`.

---

## 2. Verify AWS

Run:

```powershell
aws sts get-caller-identity
```

Then verify the S3 bucket:

```powershell
aws s3 ls
```

You can also verify the product-image path:

```powershell
aws s3 ls s3://YOUR_BUCKET_NAME/products/
```

---

# 3. Start AI Service

The AI service requires Python 3.14.

From the repository root:

```powershell
cd ai-service
```

Create the virtual environment if it does not exist:

```powershell
py -3.14 -m venv venv
```

Activate it:

```powershell
.\venv\Scripts\activate
```

Install dependencies:

```powershell
pip install -r requirements.txt
```

The AI service can then be started with:

```powershell
uvicorn app.main:app --host 0.0.0.0 --port 8086
```

The API should be available at:

```text
http://localhost:8086
```

FastAPI Swagger documentation is available at:

```text
http://localhost:8086/docs
```

---

# 4. Start backend services

From the repository root:

```powershell
.\start-backend.ps1
```

If PowerShell blocks scripts:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-backend.ps1
```

The startup script:

1. Loads variables from `.env`
2. Validates required environment variables
3. Starts the Python AI service on `8086`
4. Starts `user-service`
5. Starts `product-service`
6. Starts `wallet-service`
7. Starts `order-service`
8. Starts `bid-service`
9. Starts the API gateway after the configured startup delay

---

# Default service ports

| Service         | Port |
| --------------- | ---: |
| API Gateway     | 8080 |
| User Service    | 8081 |
| Product Service | 8082 |
| Wallet Service  | 8083 |
| Order Service   | 8084 |
| Bid Service     | 8085 |
| AI Service      | 8086 |
| React/Vite      | 5173 |

All browser/API calls should go through the **API Gateway**.

For example:

```text
Frontend
    ↓
http://localhost:8080
```

rather than directly accessing:

```text
http://localhost:8081
http://localhost:8082
http://localhost:8083
http://localhost:8084
http://localhost:8085
http://localhost:8086
```

---

# 5. Start frontend

Open another PowerShell terminal.

```powershell
cd frontend
```

Install dependencies:

```powershell
npm install
```

Start Vite:

```powershell
npm run dev
```

Open the URL Vite prints, usually:

```text
http://localhost:5173
```

The frontend uses:

```text
VITE_API_BASE_URL
```

to determine the API gateway URL.

For local development, this should point to:

```text
http://localhost:8080
```

Vite is configured to listen on the LAN (`host: true`) so other devices on the same Wi-Fi can open the app.

---
# Stop backend services

Run:

```powershell
8080..8086 | % { Get-NetTCPConnection -LocalPort $_ -EA SilentlyContinue | Select -Expand OwningProcess -Unique | % { Stop-Process -Id $_ -Force } }
```

Then close leftover PowerShell windows if needed.

---

# Recent tech / project changes

* All browser traffic goes through the **API gateway** (REST + WebSocket `/ws`)
* Central frontend API client + JWT refresh (`VITE_API_BASE_URL`)
* Real-time highest bid updates over STOMP
* Admin category/product/user CRUD persisted via backend APIs
* Local backend startup via `start-backend.ps1` + root `.env`
* Python FastAPI AI service added on port `8086`
* Gemini API integration for AI-generated product descriptions
* AWS RDS can be used while running the application locally
* Product databases use separate schemas:

  * `bidding_user_db`
  * `bidding_product_db`
  * `bidding_wallet_db`
  * `bidding_order_db`
  * `bidding_bid_db`
* Product images are stored in AWS S3
* S3 bucket remains private
* Product Service generates temporary pre-signed URLs for browser image access
* AWS CLI/IAM credentials are used for local AWS integration
* AWS deploy: Jenkins → ECR → EC2, prod profile + Parameter Store

---

# Production (AWS) overview

Demo edge host (subject to change): Elastic IP **`3.6.164.251`**

| Surface          | URL                       |
| ---------------- | ------------------------- |
| Frontend (nginx) | `http://3.6.164.251/`     |
| API Gateway      | `http://3.6.164.251:8080` |

| Host role       | Typical containers            | Ports      |
| --------------- | ----------------------------- | ---------- |
| obs-edge        | api-gateway + frontend        | 8080, 80   |
| obs-identity    | user-service + wallet-service | 8081, 8083 |
| obs-catalog     | product-service               | 8082       |
| obs-fulfillment | order-service + bid-service   | 8084, 8085 |

The AI service can be deployed as an additional container/host according to the production deployment configuration.

CI/CD pattern per service:

1. Jenkins builds from the service `Jenkinsfile`
2. Docker image is created
3. Image is pushed to ECR (`obs/<service>`)
4. Jenkins SSH deploys to the target EC2 (`EC2_HOST`)
5. Production container starts with the `prod` Spring profile where applicable
6. Production configuration is loaded from AWS Systems Manager Parameter Store

Production uses:

```text
SPRING_PROFILES_ACTIVE=prod
```

and Parameter Store paths such as:

```text
/obs/prod/
/obs/gateway/
/obs/user/
...
```

AWS S3 is used for product image storage, while product images remain private and are accessed by the frontend through temporary pre-signed URLs.

---
# Team documentation

| Doc                                                                                                                          | What it covers                                                              |
| ---------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- |
| [`README.md`](https://github.com/ayush4u-cpu/online-bidding-system-monorepo/blob/main/README.md)                             | Folder structure, stack, local setup, AWS integration, and project overview |
| [`architecture.md`](https://github.com/ayush4u-cpu/online-bidding-system-monorepo/blob/main/architecture.md)                 | Who / what / where / how / why + Mermaid diagrams                           |
| [`IMPLEMENTATION_NOTES.md`](https://github.com/ayush4u-cpu/online-bidding-system-monorepo/blob/main/IMPLEMENTATION_NOTES.md) | Feature and architecture change notes                                       |
| [`frontend/README.md`](https://github.com/ayush4u-cpu/online-bidding-system-monorepo/blob/main/frontend/README.md)           | Frontend environment, local Vite, production edge, and Jenkins notes        |

---

# Team

* Ayush Sarbariya
* Tejas Bayaskar
* Pavitra Nedungadi

---

# Future enhancements

* AI price recommendation / chatbot
* Fraud detection and smarter search
* Analytics dashboard
* Payment gateway integration

---

Developed as part of **CDAC PG-DAC Major Project**.
