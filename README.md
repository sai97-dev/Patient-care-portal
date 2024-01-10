# 🏥 Patient Care Portal

A HIPAA-compliant healthcare subscription and patient management platform supporting appointment scheduling, treatment plans, and medical record management. Built with Java Spring Boot backend and React frontend, integrated with hospital information systems (HIS).

## 🚀 Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React.js, React Hooks, HTML5, CSS3 |
| Backend | Java, Spring Boot, Spring MVC, Spring Security |
| ORM | Hibernate, JPA |
| Auth | OAuth 2.0, JWT, Spring Security |
| Database | PostgreSQL, Oracle, Redis |
| Messaging | Apache Kafka |
| Cloud | AWS (EC2, S3, RDS, CloudWatch, IAM) |
| DevOps | Docker, Kubernetes, Jenkins, GitHub Actions |
| Testing | JUnit, Mockito, Postman |
| Standards | HL7/FHIR, HIPAA |

## 📁 Project Structure

```
patient-care-portal/
├── frontend/                        # React.js application
│   └── src/
│       ├── components/
│       │   ├── PatientDashboard.jsx
│       │   ├── AppointmentScheduler.jsx
│       │   ├── MedicalRecords.jsx
│       │   └── PrescriptionTracker.jsx
│       ├── hooks/
│       │   └── usePatientData.js
│       └── utils/
│           └── hipaaValidation.js
├── backend/                         # Spring Boot application
│   └── src/main/java/
│       ├── controllers/             # REST controllers
│       ├── services/                # Business logic
│       ├── models/                  # JPA entities
│       ├── config/                  # Security, AWS, Kafka config
│       ├── middleware/              # Filters & interceptors
│       └── db/                      # Flyway migrations
├── infrastructure/
│   ├── terraform/                   # AWS provisioning
│   └── cloudwatch/
│       └── alarms.json
├── docker-compose.yml
└── .github/workflows/
    └── ci-cd.yml
```

## ⚙️ Getting Started

### Prerequisites
- Java 17+
- Node.js >= 18.x
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7+

### Installation

```bash
# Clone the repository
git clone https://github.com/yourusername/patient-care-portal.git
cd patient-care-portal

# Backend setup
cd backend
./mvnw clean install

# Frontend setup
cd ../frontend
npm install

# Copy environment variables
cp .env.example .env

# Start all services with Docker
docker-compose up --build
```

### Environment Variables

```env
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/patient_care_db
SPRING_DATASOURCE_USERNAME=patient_user
SPRING_DATASOURCE_PASSWORD=patient_pass

# Redis
SPRING_REDIS_URL=redis://localhost:6379

# AWS
AWS_REGION=us-east-1
AWS_S3_BUCKET=patient-documents
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key
AWS_RDS_ENDPOINT=your-rds-endpoint.us-east-1.rds.amazonaws.com

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# OAuth
OAUTH_CLIENT_ID=your_oauth_client_id
OAUTH_CLIENT_SECRET=your_oauth_client_secret
JWT_SECRET=your_jwt_secret

# External APIs
INSURANCE_API_URL=https://api.insurance-provider.com
LAB_API_URL=https://api.lab-systems.com
```

## 🔐 Security & HIPAA Compliance

- OAuth 2.0 + JWT for all API access
- Field-level encryption for sensitive PHI (Protected Health Information)
- Role-based access control (Patient, Provider, Admin, Support)
- Audit logging for all PHI access and modifications
- AWS IAM roles for service-to-service authorization
- Data at rest encrypted via AWS RDS + S3 server-side encryption
- TLS 1.3 enforced for all data in transit

## 🏗️ Key Features

### Patient Management
- Secure patient registration and profile management
- Insurance verification and eligibility checks
- Patient history, lab reports, and medication tracking

### Appointment Scheduling
- Real-time appointment booking with provider availability
- Automated reminders via Kafka-driven notification service
- Appointment confirmation and cancellation workflows

### Medical Records
- HL7/FHIR-compliant medical record storage and retrieval
- Secure document upload to AWS S3 (lab reports, diagnostic files)
- Structured access with role-based field visibility

### Prescription Management
- Prescription creation and renewal workflows
- Drug interaction validation
- Pharmacy integration for prescription fulfillment

## 📊 API Endpoints

### Patient Controller
```
GET    /api/patients/:id                    - Get patient profile
PUT    /api/patients/:id                    - Update patient profile
GET    /api/patients/:id/history            - Get medical history
GET    /api/patients/:id/lab-results        - Get lab results
```

### Appointment Controller
```
GET    /api/appointments                    - List appointments (paginated)
POST   /api/appointments                    - Book appointment
PUT    /api/appointments/:id                - Update appointment
DELETE /api/appointments/:id               - Cancel appointment
GET    /api/appointments/availability       - Check provider availability
```

### Prescription Controller
```
GET    /api/prescriptions/:patientId        - Get prescriptions
POST   /api/prescriptions                   - Create prescription
PUT    /api/prescriptions/:id/renew         - Renew prescription
GET    /api/prescriptions/:id/status        - Get fulfillment status
```

## 🧪 Testing

```bash
# Backend tests
cd backend
./mvnw test

# Frontend tests
cd frontend
npm test -- --coverage

# Integration tests
./mvnw verify -P integration-tests
```

- JUnit 5 + Mockito for all service layers
- MockMvc for controller integration tests
- Jest for React component testing
- Postman collections for API validation

## 🐳 Docker

```bash
docker-compose up --build     # Start all services
docker-compose up -d          # Detached mode
docker-compose down           # Stop all services
```

## 🚢 CI/CD Pipeline

Automated via Jenkins + GitHub Actions:
1. **Build** - Maven build + React build
2. **Test** - Unit, integration, and security tests
3. **HIPAA Scan** - PHI data leak detection
4. **Docker Build** - Build and push to ECR
5. **Deploy** - Rolling deploy to AWS ECS / Kubernetes

## ☁️ AWS Infrastructure

- **EC2** - Application servers with auto-scaling
- **RDS PostgreSQL** - Primary database with Multi-AZ failover
- **S3** - Encrypted medical document storage
- **CloudWatch** - Application monitoring and alerting
- **IAM** - Fine-grained service access control

## 📝 License

MIT
