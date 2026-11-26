School Management System

A full-stack School Management System built using Java, Spring Boot, React, and PostgreSQL. The application provides centralized management of students, teachers, classes, examinations, results, fees, timetables, and announcements.

The application is containerized using Docker and Docker Compose for consistent multi-container deployment.

Tech Stack

Backend

Java 17

Spring Boot

Spring Security and JWT

Spring Data JPA / Hibernate

Maven

Frontend

React

JavaScript

Vite

Nginx

Database

PostgreSQL 17

Deployment

Docker

Docker Compose

Multi-stage Docker builds

Nginx reverse proxy

Architecture

flowchart TD
    A["User / Browser<br/>localhost:8081"]
    B["Frontend Container<br/>React + Nginx"]
    C["Backend Container<br/>Spring Boot :8080"]
    D[("PostgreSQL 17<br/>Database Container")]
    E[("Persistent Docker Volume<br/>postgres_data")]

    A --> B
    B -->|"Static React files"| A
    B -->|"/api/* requests"| C
    C -->|"JDBC"| D
    D --- E

Docker Services

Service

Technology

Purpose

Frontend

React + Nginx

Serves the production frontend and proxies API requests

Backend

Spring Boot + Java 17

Handles REST APIs and business logic

Database

PostgreSQL 17

Stores application data

Key Docker Implementation

Used multi-stage Docker builds to separate application build environments from runtime images.

Built the Spring Boot backend using Maven and Java 17.

Built the React frontend using Node.js 24 Alpine and served it using Nginx Alpine.

Configured Nginx as a reverse proxy to forward /api/ requests to the backend container.

Configured Docker networking for inter-container communication.

Used PostgreSQL health checks and depends_on to manage backend startup dependencies.

Configured persistent PostgreSQL storage using Docker named volumes.

Used environment variables for database credentials and deployment configuration.

Configured a bind mount for uploaded announcement PDF files.

Prerequisites

Docker Desktop

Docker Compose

Git

Run the Application

Clone the repository:

git clone https://github.com/kaif4260/School_Management_System.git
cd School_Management_System

Create a .env file in the project root:

DB_PASSWORD=your_secure_password

Start the application:

docker compose up -d --build

Check running containers:

docker compose ps

View logs:

docker compose logs -f

Stop the application:

docker compose down

Application Access

Frontend: http://localhost:8081

Backend API: Access through the frontend Nginx reverse proxy using /api/.

Persistent Storage

PostgreSQL data is stored in the Docker named volume postgres_data, allowing database data to persist across container recreation.

Uploaded announcement PDFs are stored in the host directory uploads/announcements and mounted into the backend container.

Security

Database credentials are provided through environment variables.

.env files are excluded from Git.

Database backups and uploaded files are excluded from the repository.

Production secrets should never be committed to version control.

Project Structure

School_Management_System/
â”œâ”€â”€ src/                       # Spring Boot backend
â”œâ”€â”€ Dockerfile                 # Backend Dockerfile
â”œâ”€â”€ frontend/
â”‚   â”œâ”€â”€ src/                   # React application
â”‚   â”œâ”€â”€ public/
â”‚   â”œâ”€â”€ nginx/
â”‚   â”‚   â””â”€â”€ default.conf       # Nginx configuration
â”‚   â””â”€â”€ Dockerfile             # Frontend Dockerfile
â”œâ”€â”€ docker-compose.yml
â”œâ”€â”€ .dockerignore
â”œâ”€â”€ .gitignore
â””â”€â”€ README.md

License

This project is developed for educational and portfolio purposes.
