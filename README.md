# Recruitment-management-platform
This project is an enterprise recruitment management platform designed to digitalize and automate the hiring process within an organization.

It includes a public interface for job applicants, a private administrative dashboard, and a fully automated recruitment workflow orchestrated using Camunda BPM.

---

## System Architecture

The system is composed of the following modules:

### 1. Public Interface
A web platform for candidates to:
- View job offers
- Apply for positions
- Access company information

### 2. Private Dashboard
Used by HR, managers, and technical experts to:
- Manage candidates
- Conduct interviews
- Evaluate applications
- Track recruitment progress

### 3. Backend (Spring Boot)
Handles:
- REST APIs
- Business logic
- User management
- Data persistence

### 4. Workflow Engine (Camunda BPM)
The core of the system, responsible for automating the recruitment lifecycle:

#### Recruitment Process:
1. HR pre-selection
2. Technical interview
3. Managerial interview
4. Negotiation phase
5. Contract generation
6. Candidate onboarding or rejection

### 5. CV Matching Service (Python)
A service responsible for:
- Extracting CV content from PDF
- Comparing skills with job requirements
- Calculating matching score
- Sending evaluation results to backend

---

## Technologies Used

### Backend
- Java
- Spring Boot
- Spring Security
- REST APIs

### Frontend
- Angular
- TypeScript

### Workflow Engine
- Camunda BPM

### AI / Matching Service
- Python
- Flask
- PyMuPDF

### DevOps
- Docker
- Docker Compose

---

## Key Features
- End-to-end recruitment workflow automation
- Role-based access control (HR / Manager / Expert)
- Candidate evaluation pipeline
- CV-job matching system
- Public job portal
- Admin recruitment dashboard
- Automated process orchestration with BPMN

---

## Running the Project

### Using Docker
docker-compose up --build -d

### Stop services
docker-compose down -v

---

## Camunda Access
```
http://localhost:8080/camunda
Username: admin
Password: admin
```

## Project Demo
[Watch Full Demo](https://drive.google.com/file/d/121fKdKVdPYH3-1C2MujhPs1Qnj7vZuzn/view?usp=drive_link)
---

