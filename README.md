# 🎓 **School Management System**

<p align="center">
  A Full-Stack School Management System built with Spring Boot, React, and PostgreSQL.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring%20Boot-Backend-6DB33F?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/React-Frontend-61DAFB?style=for-the-badge&logo=react" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql" />
  <img src="https://img.shields.io/badge/Docker-Deployment-2496ED?style=for-the-badge&logo=docker" />
</p>

## 📌 Overview

The School Management System is a full-stack web application designed to simplify and centralize school administration and academic operations.

The application provides a centralized platform for managing students, teachers, classes, subjects, examinations, marks, results, fees, timetables, and announcements.

It follows a role-based architecture with separate access and dashboards for Administrators, Teachers, and Students.

The project uses Spring Boot for backend development, React for the frontend, and PostgreSQL for data management. Docker and Docker Compose are used to containerize and run the application.

## ✨ Key Features

### 👨‍💼 Admin Module

* Admin dashboard with school statistics.
* 
* Student and teacher management.
* 
* Class and section management.
* 
* Subject management.
* 
* Teaching assignment management.
* 
* Student enrollment.
* 
* Examination and examination-subject management.
* 
* Marks monitoring and result publication.
* 
* Fee management and payment tracking.
* 
* Timetable management.
* 
* Announcement management with PDF attachments.

### 👨‍🏫 Teacher Module

* Teacher dashboard.
* 
* View assigned classes and subjects.
* 
* View assigned students.
* 
* Manage student marks for assigned subjects.
* 
* View examination results.
* 
* Access announcements.
* 
* View teaching timetable.

### 🎓 Student Module

* Student dashboard.
* 
* View personal profile.
* 
* View examination results.
* 
* Access announcements.
* 
* View timetable.

### 🔐 Authentication & Authorization

* JWT-based authentication.
* 
* Role-based access control.
* 
* Password encryption using BCrypt.
* 
* Protected frontend routes.
* 
* Stateless authentication using Spring Security.

### 📊 Academic Management

* Examination management.
* 
* Subject assignment to examinations.
* 
* Marks entry and monitoring.
* 
* Result calculation and publication.
* 
* Mid-Term and Annual examination weighting.
* 
* Student enrollment and academic records.

### 💰 Fee Management

* Fee assignment.
* 
* Payment tracking.
* 
* Pending balance calculation.
* 
* Partial and completed payment status.

### 📢 Announcement Management

* Create and manage announcements.
* 
* Audience-based announcements.
* 
* PDF attachment support.
* 
* Separate announcement access for students and teachers.

### 🛠️ Technology Stack

* Category
* 
* Technologies
* 
* Backend
* 
* Java 17, Spring Boot
* 
* Frontend
* 
* React, JavaScript, Vite
* 
* Database
* 
* PostgreSQL 17
* 
* ORM
* 
* Hibernate, Spring Data JPA
* 
* Security
* 
* Spring Security, JWT, BCrypt
* 
* API Communication
* 
* REST APIs, Axios
* 
* Frontend Routing
* 
* React Router
* 
* Containerization
* 
* Docker, Docker Compose
* 
* Web Server
* 
* Nginx
* 
* Version Control
* 
* Git, GitHub
* 
* Development Tools
* 
* IntelliJ IDEA, VS Code

## 🏗️ Project Architecture

The application follows a three-tier architecture.

              CLIENT / BROWSER
                     |
                     v
              REACT FRONTEND
                     |
                     v
                  NGINX
                     |
             REST API PROXY
                     |
                     v
             SPRING BOOT API
                     |
                     v
                POSTGRESQL

Architecture Components

Frontend: React provides the user interface and communicates with backend REST APIs.

Nginx: Serves the production frontend and forwards API requests to the backend.

Backend: Spring Boot handles business logic, authentication, authorization, and database operations.

Database: PostgreSQL stores application and academic data.

Docker: Runs the frontend, backend, and database in separate containers.

## 📁 Project Structure

```text
School_Management_System/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── ...                     # Spring Boot application source
│       └── resources/
│           └── application.properties   # Application configuration
│
├── frontend/                            # React frontend
│   ├── public/
│   ├── src/
│   │   ├── components/                  # Reusable UI components
│   │   ├── pages/                       # Application pages
│   │   └── services/                    # API and service logic
│   ├── nginx/
│   │   └── default.conf                  # Nginx reverse proxy config
│   ├── Dockerfile                       # Frontend Docker image
│   ├── package.json
│   └── vite.config.js
│
├── Dockerfile                           # Backend Docker image
├── docker-compose.yml                   # Multi-container orchestration
├── .dockerignore                        # Docker build exclusions
├── .env.example                         # Environment variable template
├── .gitignore
├── pom.xml                              # Maven dependencies
└── README.md
```

## 🚀 Getting Started

* Prerequisites
* 
* Make sure the following tools are installed:
* 
* Java 17 or later
* 
* Node.js and npm (for frontend development)
* 
* PostgreSQL 17 (for manual local setup)
* 
* Docker Desktop

Git

### 1. Clone the Repository

git clone https://github.com/kaif4260/School_Management_System.git

* Navigate to the project directory:

* cd School_Management_System

### 2. Configure Environment Variables

Create your local environment file from the example:

Windows PowerShell:

Copy-Item .env.example .env

Open .env and configure your database password:

DB_PASSWORD=your_secure_database_password

Use the same password configured for the PostgreSQL database.

Important: Never commit your actual .env file or database credentials to GitHub.

### 3. Prepare the Docker Volume

* The Docker Compose configuration uses an external PostgreSQL volume named:
* 
* school-management-deployment_postgres_data
* 
* For a fresh installation where this volume does not already exist, create it:
* 
* docker volume create school-management-deployment_postgres_data
* 
* If you already have the volume, keep using it to preserve your existing database data.

### 4. Build and Run the Application

* Run the following command from the project root:
* 
* docker compose up -d --build
* 
* Docker Compose will build and start:
* 
* PostgreSQL database container.
* 
* Spring Boot backend container.
* 
* React frontend with Nginx container.

### 5. Access the Application

* Once the containers are running, open:
* 
* Component
* 
* URL
* 
* Frontend Application
* 
* http://localhost:8081
* 
* Backend API
* 
* http://localhost:8080
* 
* PostgreSQL
* 
* localhost:5432
* 
* The backend API is accessed through the frontend's Nginx proxy for browser requests.

### 🐳 Docker Management Commands

* Start containers:
* 
    docker compose up -d
* 
* Rebuild and restart containers:
* 
    docker compose up -d --build
* 
* Check running containers:
* 
    docker compose ps
* 
* View application logs:
* 
    docker compose logs -f
* 
* View backend logs:
* 
    docker compose logs -f backend
* 
* View database logs:
* 
    docker compose logs -f db
* 
* Stop containers:
* 
    docker compose down
* 
* Stopping containers without removing the PostgreSQL volume preserves database data.
* 
### 🔒 Security

* Security is an important part of this application.
* 
* JWT-based authentication.
* 
* Role-based authorization for Admin, Teacher, and Student.
* 
* BCrypt password hashing.
* 
* Protected REST API endpoints.
* 
* Stateless Spring Security configuration.
* 
* Environment-based database credentials.
* 
* Git-ignored environment and uploaded files.
* 
* Note: Before public production deployment, configure production-grade secrets, HTTPS, database access restrictions, and appropriate server security settings.

### 🔄 Development Workflow

* The project is maintained using Git and GitHub.
* 
* To pull the latest changes:
* 
* git pull origin main
* 
* To commit and push updates:
* 
* git add .
* git commit -m "Describe your changes"
* git push origin main

### 📌 Future Enhancements

* Potential improvements for future development include:
* 
* Production deployment with HTTPS.
* 
* Enhanced reporting and analytics.
* 
* Reusable PDF report generation.
* 
* Email notifications.
* 
* Additional dashboard insights.
* 
* Automated testing and CI/CD integration.

## 👨‍💻 Author

Kaif

GitHub: @kaif4260

Project Repository: School Management System

<p align="center">
  <b>Built with ❤️ using Java, Spring Boot, React, and PostgreSQL.</b>
</p>