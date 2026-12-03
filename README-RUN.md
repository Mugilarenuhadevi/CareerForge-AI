
# CareerForge AI – AI-Powered Resume Screening & Career Assistant

CareerForge AI is an intelligent career assistance platform designed to simplify the job application process. It helps candidates analyze their resumes, identify skill gaps, explore job opportunities, and prepare for interviews.

The platform also provides recruiters with tools to review resumes and manage candidates.

## Features

### 👨‍💻 Candidate Module
- User registration and login
- Resume upload and PDF text extraction
- Resume analysis and ATS score
- Identification of missing skills
- Resume improvement suggestions
- Job recommendations
- Job application tracking
- Career roadmap and skill-gap analysis
- AI-powered mock interview
- GitHub and portfolio review
- Candidate dashboard

### 🏢 Recruiter (HR) Module
- HR registration through invitation
- Recruiter dashboard
- Candidate resume review
- Candidate ranking and evaluation
- Candidate application management

### 🛡️ Admin Module
- Admin authentication
- User management
- HR management
- Dashboard statistics
- HR invitation management

### 🤖 AI Integration
- Resume analysis using Ollama
- AI-based career recommendations
- Portfolio analysis
- Interview question generation

## Technology Stack

| Component | Technologies |
|---|---|
| Backend | Java 17, Spring Boot |
| Frontend | HTML, CSS, Bootstrap, JavaScript |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Resume Processing | Apache PDFBox |
| AI Integration | Ollama – Qwen 2.5 (1.5B) |
| Build Tool | Maven |
| IDE | IntelliJ IDEA, VS Code |

## Project Architecture

```text
CareerForge-AI/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── README-RUN.md
│
├── frontend/
│   ├── index.html
│   ├── css/
│   ├── js/
│   └── assets/
│
└── README.md
```

*The folder structure above is illustrative. Adjust it to match the actual project.*

## Prerequisites

Install the following before running the application:

- Java JDK 17
- MySQL Server
- Apache Maven
- Ollama
- IntelliJ IDEA or another Java IDE
- Visual Studio Code (for frontend development)

## Database Configuration

Create or use the existing MySQL database:

```sql
CREATE DATABASE careerforge;
```

Configure the database connection in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/careerforge
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```

Replace `YOUR_MYSQL_PASSWORD` with your MySQL password.

## AI Model Setup

Install Ollama and download the required model:

```bash
ollama pull qwen2.5:1.5b
```

Start Ollama:

```bash
ollama serve
```

Default Ollama API URL:

```text
http://localhost:11434
```

## Running the Application

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/CareerForge-AI.git
```

### 2. Open the Backend

Open the backend project in IntelliJ IDEA.

### 3. Configure the Database

Update your MySQL credentials in the local configuration file.

### 4. Run the Backend

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main Spring Boot application class from IntelliJ IDEA.

### 5. Open the Frontend

Open the frontend `index.html` file using your browser or VS Code Live Server.

## Application URL

Backend:

```text
http://localhost:8080
```

Ollama:

```text
http://localhost:11434
```

## Project Objective

The main objective of CareerForge AI is to create a centralized platform that connects job seekers and recruiters through intelligent resume analysis, career guidance, and recruitment management.

It aims to reduce manual resume screening effort and help candidates understand their career readiness.

## Future Enhancements

- Integration with external job portals
- Advanced resume parsing
- Improved AI-based candidate matching
- Email notifications
- Cloud deployment
- Enhanced recruiter analytics

## Author

**Mugila**

AI-Powered Resume Screening and Career Assistant Platform

---

⭐ If you find this project interesting, feel free to explore the repository!
