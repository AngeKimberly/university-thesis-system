# Docker Guide for University Thesis Repository

## Quick Start

### Prerequisites
- Docker installed on your system
- Docker Desktop (Windows/Mac) or Docker Engine (Linux)

### Building the Docker Image

```bash
docker build -t thesis-repository:1.0.0 .
```

This command:
- Uses a multi-stage build for optimization
- Builds the application using Maven with Java 17
- Creates a lightweight runtime image (~150MB) with only the JRE

### Running the Docker Container

**Basic run:**
```bash
docker run -p 8080:8080 thesis-repository:1.0.0
```

**Run in detached mode (background):**
```bash
docker run -d -p 8080:8080 --name thesis-app thesis-repository:1.0.0
```

**Run with custom port mapping:**
```bash
docker run -p 9090:8080 thesis-repository:1.0.0
```
(Application will be accessible at http://localhost:9090)

### Accessing the Application

1. **Open your browser** and navigate to: http://localhost:8080
2. **Login with admin credentials:**
   - **Email**: `admin@university.edu`
   - **Password**: `admin123`

### Docker Commands Reference

**View running containers:**
```bash
docker ps
```

**View container logs:**
```bash
docker logs thesis-app
```
Or follow logs in real-time:
```bash
docker logs -f thesis-app
```

**Stop the container:**
```bash
docker stop thesis-app
```

**Start a stopped container:**
```bash
docker start thesis-app
```

**Restart the container:**
```bash
docker restart thesis-app
```

**Remove the container:**
```bash
docker rm thesis-app
```

**Remove the image:**
```bash
docker rmi thesis-repository:1.0.0
```

**View all containers (including stopped):**
```bash
docker ps -a
```

**View all images:**
```bash
docker images
```

## Dockerfile Details

The Dockerfile uses a **multi-stage build** approach:

### Stage 1: Build
- Base image: `maven:3.9-eclipse-temurin-17`
- Downloads dependencies (cached layer)
- Compiles and packages the application
- Creates the JAR file: `thesis-repository-1.0.0.jar`

### Stage 2: Runtime
- Base image: `eclipse-temurin:17-jre-alpine` (lightweight)
- Copies only the JAR file from build stage
- Exposes port 8080
- Runs the application with `java -jar app.jar`

## Troubleshooting

### Container won't start
```bash
# Check logs
docker logs thesis-app

# Check if port 8080 is already in use
netstat -ano | findstr :8080  # Windows
lsof -i :8080                 # Linux/Mac
```

### Application not accessible
- Ensure the container is running: `docker ps`
- Check port mapping: `docker port thesis-app`
- Verify firewall settings

### Database initialization issues
- The H2 database is in-memory and resets on container restart
- All seed data (users, roles, departments, theses) is created automatically on startup
- Check logs for initialization messages

## Login Credentials

**Admin User:**
- Email: `admin@university.edu`
- Password: `admin123`
- Role: ADMIN (full access)

**Student User:**
- Email: `student@university.edu`
- Password: `student123`
- Role: STUDENT (limited access)

## Features Available After Login

1. **Dashboard** - Overview statistics
2. **Theses** - Paginated list (10 pre-loaded theses)
3. **Departments** - Admin-only page
4. **Profile** - Manage 2FA settings
5. **Upload Thesis** - Create new thesis submissions

## Notes

- The H2 database is in-memory and data is lost when the container stops
- For persistent data, consider mounting a volume or using a production database
- The application runs on port 8080 inside the container
- Use `-p HOST_PORT:8080` to map to a different host port

