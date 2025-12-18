# University Thesis Repository

A Spring Boot 3.3 web application for managing university thesis submissions with a State Design Pattern implementation for workflow management.

## Features

- **Thesis Management**: Create, view, and manage thesis submissions with pagination
- **State Design Pattern**: Implemented workflow states (DRAFT → PENDING → PUBLISHED)
- **Role-Based Access Control (RBAC)**: ADMIN and STUDENT roles with different permissions
- **Two-Factor Authentication (2FA)**: Optional 2FA support for enhanced security
- **Password Reset**: Email-based password reset functionality
- **Web Interface**: Bootstrap 5-based responsive UI
- **H2 Database**: In-memory database with web console for development
- **RESTful API**: Clean controller-service-repository architecture

## Technology Stack

- **Java 17**
- **Spring Boot 3.3.0**
- **Spring Data JPA**
- **H2 Database**
- **Thymeleaf** (Template Engine)
- **Bootstrap 5** (Frontend Framework)
- **Lombok** (Code Generation)
- **Maven** (Build Tool)

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use the included Maven wrapper)

## Running the Application

### Using Maven Spring Boot Plugin

1. **Navigate to the project directory:**
   ```bash
   cd ThesisProject
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   Or if using Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Access the application:**
   - Web Interface: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:thesisdb`
     - Username: `sa`
     - Password: (leave empty)

### Login Credentials

The application comes with pre-configured users created by `DataInitializer`:

**Admin User:**
- **Email**: `admin@university.edu`
- **Password**: `admin123`
- **Role**: ADMIN (can access all features including departments management)

**Student User:**
- **Email**: `student@university.edu`
- **Password**: `student123`
- **Role**: STUDENT (can only access their own theses)

### First Steps After Login

1. Navigate to http://localhost:8080/login
2. Enter admin credentials: `admin@university.edu` / `admin123`
3. You'll be redirected to the dashboard showing:
   - Total Theses (10 pre-loaded)
   - Registered Users (2)
   - Departments (2)
4. Explore the navigation menu:
   - **Dashboard**: Overview statistics
   - **Theses**: Paginated list of all theses (10 items for pagination demo)
   - **Departments**: Admin-only page to view departments
   - **Profile**: Manage your profile and toggle 2FA

### Building the Application

To build the application JAR file:

```bash
mvn clean package
```

The JAR file will be created in `target/thesis-repository-1.0.0.jar`

### Running the JAR

```bash
java -jar target/thesis-repository-1.0.0.jar
```

## Docker Support

### Prerequisites

- Docker installed on your system
- Docker Desktop (for Windows/Mac) or Docker Engine (for Linux)

### Building Docker Image

Build the Docker image using the provided Dockerfile:

```bash
docker build -t thesis-repository:1.0.0 .
```

This will:
1. Use a multi-stage build for optimization
2. Build the application using Maven in the first stage
3. Create a lightweight runtime image with Java 17 JRE in the second stage

### Running Docker Container

Run the container and map port 8080:

```bash
docker run -p 8080:8080 thesis-repository:1.0.0
```

Or run in detached mode (background):

```bash
docker run -d -p 8080:8080 --name thesis-app thesis-repository:1.0.0
```

### Accessing the Application in Docker

Once the container is running:

1. **Access the web interface**: http://localhost:8080
2. **Login with admin credentials**:
   - Email: `admin@university.edu`
   - Password: `admin123`

### Docker Commands Reference

- **View running containers**: `docker ps`
- **View logs**: `docker logs thesis-app` (or container ID)
- **Stop container**: `docker stop thesis-app`
- **Start container**: `docker start thesis-app`
- **Remove container**: `docker rm thesis-app`
- **Remove image**: `docker rmi thesis-repository:1.0.0`

## Application Structure

```
src/main/java/com/university/thesis/
├── controller/     # REST controllers
├── model/          # Entity classes
├── repository/     # Data access layer
├── service/        # Business logic layer
├── config/         # Configuration classes
└── designpattern/  # State Design Pattern implementation
```

## State Workflow

The application implements a State Design Pattern with the following workflow:

1. **DRAFT** - Initial state when a thesis is created
2. **PENDING** - Thesis is under review
3. **PUBLISHED** - Final state, thesis is published

### State Transitions

- DRAFT → PENDING (via "Next Stage" button)
- PENDING → PUBLISHED (via "Next Stage" button)
- PENDING → DRAFT (via "Prev Stage" button)
- PUBLISHED → PENDING (via "Prev Stage" button)

## API Endpoints

### Public Endpoints
- `GET /login` - Login page
- `GET /register` - Registration page
- `POST /register` - Register new user
- `GET /forgot-password` - Password reset request page
- `POST /forgot-password` - Request password reset
- `GET /reset-password` - Reset password page
- `POST /reset-password` - Reset password with token

### Authenticated Endpoints
- `GET /dashboard` - Dashboard with statistics
- `GET /theses` - Paginated list of theses (with search)
- `GET /theses/{id}` - View thesis details
- `GET /upload` - Display upload form
- `POST /upload` - Submit new thesis
- `POST /theses/{id}/promote` - Promote thesis to next state
- `POST /theses/{id}/demote` - Demote thesis to previous state
- `GET /profile` - User profile page
- `POST /profile/toggle-2fa` - Toggle 2FA on/off

### Admin-Only Endpoints
- `GET /admin/departments` - List all departments

## Database

The application uses H2 in-memory database. On startup, the `DataInitializer` automatically creates:

- **2 Roles**: ADMIN, STUDENT
- **2 Users**: Admin user and Student user
- **2 Departments**: Computer Science, Electrical Engineering
- **10 Theses**: Pre-loaded with various statuses for pagination demonstration

### H2 Console Access

1. Navigate to http://localhost:8080/h2-console
2. Use the following connection details:
   - **JDBC URL**: `jdbc:h2:mem:thesisdb`
   - **Username**: `sa`
   - **Password**: (leave empty)

## Development

### Running Tests

```bash
mvn test
```

### Project Configuration

Configuration is managed in `src/main/resources/application.properties`:

- Server port: 8080
- H2 console enabled at `/h2-console`
- Thymeleaf template caching disabled for development

## License

This project is created for educational purposes.

## Author

University Thesis Repository Project

