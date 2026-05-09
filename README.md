<<<<<<< HEAD
# AI-Based Resume Screening System

A comprehensive Java-based recruitment management system with AI-powered resume screening capabilities.

## Features

- **User Authentication**: Role-based access control (Admin, HR, Recruiter)
- **Candidate Management**: Complete candidate lifecycle management
- **Job Management**: Job posting and management system
- **Resume Processing**: PDF and DOCX resume parsing and text extraction
- **AI-Powered Ranking**: Multiple ranking strategies for candidate evaluation
- **Interview Scheduling**: Complete interview management system
- **Reporting**: Comprehensive reports and analytics
- **Dashboard**: Real-time analytics and insights

## Technology Stack

- **Backend**: Java 17, Maven
- **Database**: MySQL 8.0
- **Libraries**: 
  - Apache PDFBox (PDF processing)
  - Apache POI (Office document processing)
  - MySQL Connector/J
  - BCrypt (password hashing)
  - SLF4J + Logback (logging)
  - JUnit 5 (testing)

## Prerequisites

1. **Java 17** or higher
2. **Maven 3.6+**
3. **WAMP Server** (or MySQL 8.0+ running on localhost:3306)

## Setup Instructions

### 1. Database Setup

#### Option A: Automatic Setup (Recommended)
1. Start WAMP server
2. Ensure MySQL is running on `localhost:3306`
3. The application will automatically create the database and tables on first run

#### Option B: Manual Setup
1. Open phpMyAdmin or MySQL Workbench
2. Run the SQL script: `database_setup.sql`
3. This will create the `recruitment_db` database with all required tables and sample data

### 2. Application Setup

1. **Clone/Download** the project
2. **Navigate** to the project directory:
   ```bash
   cd my-app
   ```

3. **Compile** the project:
   ```bash
   mvn compile
   ```

4. **Run** the application:
   ```bash
   mvn exec:java
   ```

## Usage

### Login Credentials

The system comes with pre-configured users:

- **Admin User**:
  - Username: `admin`
  - Password: `admin123`
  - Role: ADMIN

- **HR Manager**:
  - Username: `hr_manager`
  - Password: `hr123`
  - Role: HR

### Main Features

1. **Candidate Management**
   - View all candidates
   - Search candidates by name, email, or skills
   - Add new candidates
   - View detailed candidate profiles

2. **Job Management**
   - View all active job postings
   - Create new job postings
   - View job details and requirements

3. **Interview Management**
   - Schedule interviews between candidates and jobs
   - View interviews by candidate or job
   - Track interview status

4. **Ranking & Matching**
   - Rank candidates for specific jobs using AI algorithms
   - Find matching candidates based on minimum score thresholds
   - Two ranking strategies:
     - **Skill-Based**: Focuses on skill matching
     - **Experience-Based**: Emphasizes years of experience

5. **Reports**
   - Generate detailed ranking reports for jobs
   - Generate comprehensive candidate profile reports

6. **Dashboard Analytics**
   - Real-time system overview
   - Key performance indicators
   - Top candidates and jobs
   - Upcoming interviews

## Architecture

The application follows a layered enterprise architecture:

```
┌─────────────────────┐
│   Presentation      │  Console UI
├─────────────────────┤
│   Facade Layer      │  RecruitmentFacade
├─────────────────────┤
│   Business Layer    │  Services & Strategies
├─────────────────────┤
│   Data Access       │  DAOs & Implementations
├─────────────────────┤
│   Database          │  MySQL
└─────────────────────┘
```

### Key Components

- **Entities**: Core business objects (Candidate, JobPost, Interview, etc.)
- **DTOs**: Data Transfer Objects for clean data exchange
- **DAOs**: Data Access Objects for database operations
- **Services**: Business logic implementation
- **Strategies**: Pluggable ranking algorithms
- **Facade**: Unified interface for all operations
- **Factories**: Resume parser creation
- **Utilities**: Common utilities (logging, password hashing)

## Configuration

### Database Configuration
Edit `ApplicationConstants.java` to modify database settings:

```java
public static final String DB_URL = "jdbc:mysql://localhost:3306/recruitment_db";
public static final String DB_USERNAME = "root";
public static final String DB_PASSWORD = ""; // Default WAMP password is empty
```

### File Processing
Supported resume formats: PDF, DOCX, DOC
Maximum file size: 10MB

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn package
```

### Code Structure
- `src/main/java/com/recruitment/`
  - `business/` - Business logic layer
  - `config/` - Configuration classes
  - `constants/` - Application constants
  - `dal/` - Data access layer
  - `dto/` - Data transfer objects
  - `entities/` - Domain entities
  - `facade/` - Facade pattern implementation
  - `factory/` - Factory pattern implementations
  - `ui/` - User interface components
  - `utilities/` - Utility classes

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Ensure WAMP server is running
   - Check MySQL service is started
   - Verify database credentials in `ApplicationConstants.java`

2. **Compilation Errors**
   - Ensure Java 17+ is installed
   - Run `mvn clean compile`

3. **Resume Parsing Issues**
   - Ensure resume files are in supported formats (PDF, DOCX)
   - Check file size limits (max 10MB)

### Logs
Application logs are available in the console output. Log level can be configured in `logback.xml`.

## Future Enhancements

- Web-based GUI using Spring Boot
- Advanced AI/ML algorithms for resume screening
- Integration with external job boards
- Email notifications for interview scheduling
- Advanced reporting with charts and graphs
- REST API for external integrations

## License

This project is developed for educational purposes.

## Support

For issues and questions, please check the troubleshooting section or review the application logs for detailed error information.
=======
# AI-Based-Resume-Screening-System
>>>>>>> a373574b16a40c0781e51d17a0c873a8ee4a4686
