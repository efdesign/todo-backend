# TODO Backend API

## Overview

Spring Boot 3.2.0 REST API for Todo management application. Provides comprehensive CRUD operations, filtering, and statistics for todo items with SQLite database persistence.

**Key Technologies:**

- Spring Boot 3.2.0 with Spring Data JPA
- SQLite 3.43 with Flyway migrations
- Hibernate community SQLite dialect
- SpringDoc OpenAPI 3.0 for automatic API documentation
- Gradle 8.5 build system

## Quick Start

1. **Prerequisites**: Java 17+, Gradle 8.5+
2. **Database**: SQLite (automatically created at `data/dev.db`)
3. **Run**: Use the non-blocking method below
4. **API**: http://localhost:9090
5. **API Docs**: http://localhost:9090/swagger-ui.html

## 🤖 AI Assistant Instructions

### ⚠️ CRITICAL: Always Use Non-Blocking Server Startup

**MANDATORY**: AI assistants must use this command to start the backend server:

```powershell
cd c:\Users\slaye\IdeaProjects\todo-backend; Start-Process powershell -ArgumentList "-NoExit", "-Command", ".\gradlew.bat bootRun --info" -PassThru
```

**Why This Command:**

- ✅ **Non-blocking**: Runs in separate PowerShell window
- ✅ **Detailed logging**: `--info` flag provides comprehensive startup information
- ✅ **Window persistence**: `-NoExit` keeps window open for monitoring
- ✅ **Process tracking**: `-PassThru` returns process object for management
- ✅ **Continued workflow**: Original terminal remains free for other tasks

**DO NOT USE:**

- ❌ `./gradlew bootRun` (blocks terminal)
- ❌ `run_in_terminal` with `isBackground=true` (limited monitoring)
- ❌ Manual Java commands (missing Spring Boot configuration)

### Database Configuration Notes for AI

- **Profile**: `dev` is default (configured in `application.properties`)
- **Database Path**: Absolute path `C:/Users/slaye/IdeaProjects/todo-backend/data/dev.db`
- **Auto-creation**: Database and tables created automatically via Flyway
- **Migration**: Located in `src/main/resources/db/migration/`
- **Clean Start**: Remove `data/` directory to reset database

### Development Workflow for AI

```powershell
# 1. Stop any existing Java processes
Get-Process -Name "java" -ErrorAction SilentlyContinue | Stop-Process -Force

# 2. Clean data directory (if reset needed)
Remove-Item "data" -Recurse -Force -ErrorAction SilentlyContinue

# 3. Start backend (non-blocking)
cd c:\Users\slaye\IdeaProjects\todo-backend; Start-Process powershell -ArgumentList "-NoExit", "-Command", ".\gradlew.bat bootRun --info" -PassThru

# 4. Verify startup (check logs for "Started TodoApiApplication")
# 5. Test API endpoint
Invoke-WebRequest -Uri http://localhost:9090/api/v1/todos -Method GET
```

## API Endpoints

### Todo Operations

- `GET /api/v1/todos` - Get all todos (supports filtering)
- `POST /api/v1/todos` - Create new todo
- `GET /api/v1/todos/{id}` - Get specific todo
- `PUT /api/v1/todos/{id}` - Update todo completely
- `DELETE /api/v1/todos/{id}` - Delete todo
- `PATCH /api/v1/todos/{id}/status` - Toggle completion status

### Statistics & Utilities

- `GET /api/v1/todos/statistics` - Get count statistics
- `GET /api/v1/todos/search?q={query}` - Search todos
- `GET /api/v1/todos?completed={boolean}` - Filter by completion

### API Documentation

- `GET /v3/api-docs` - OpenAPI JSON specification
- `GET /v3/api-docs.yaml` - OpenAPI YAML specification
- `GET /swagger-ui.html` - Interactive API documentation

## Configuration

### Environment Profiles

- **Development**: `dev` (default) - Uses `data/dev.db`
- **Configuration**: `application.properties` + `application-dev.properties`
- **Port**: 9090 (configurable via `server.port`)
- **CORS**: Enabled for `http://localhost:4200` (Angular frontend)

### Database Settings

```properties
# Main configuration (application.properties)
spring.profiles.active=dev
spring.datasource.url=jdbc:sqlite:C:/Users/slaye/IdeaProjects/todo-backend/data/dev.db
spring.datasource.driver-class-name=org.sqlite.JDBC

# JPA/Hibernate
spring.jpa.properties.hibernate.dialect=org.hibernate.community.dialect.SQLiteDialect
spring.jpa.hibernate.ddl-auto=none

# Flyway migrations
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
```

## Development Commands

### For AI Assistants (Recommended)

```powershell
# Start server (non-blocking, with detailed logs)
cd c:\Users\slaye\IdeaProjects\todo-backend; Start-Process powershell -ArgumentList "-NoExit", "-Command", ".\gradlew.bat bootRun --info" -PassThru

# Stop all Java processes
Get-Process -Name "java" -ErrorAction SilentlyContinue | Stop-Process -Force

# Clean database (reset)
Remove-Item "data" -Recurse -Force -ErrorAction SilentlyContinue
```

### Standard Development

```bash
# Build project
./gradlew build

# Run tests
./gradlew test

# Clean build
./gradlew clean build

# Generate API docs
./gradlew bootRun  # Then visit /swagger-ui.html
```

## Testing

### API Testing Examples

```powershell
# Get all todos
Invoke-WebRequest -Uri "http://localhost:9090/api/v1/todos" -Method GET

# Create todo
Invoke-WebRequest -Uri "http://localhost:9090/api/v1/todos" -Method POST -Body '{"title":"Test Todo","description":"Test Description"}' -ContentType "application/json"

# Update todo
Invoke-WebRequest -Uri "http://localhost:9090/api/v1/todos/1" -Method PUT -Body '{"title":"Updated","description":"Updated Description","completed":false}' -ContentType "application/json"

# Delete todo
Invoke-WebRequest -Uri "http://localhost:9090/api/v1/todos/1" -Method DELETE

# Get statistics
Invoke-WebRequest -Uri "http://localhost:9090/api/v1/todos/statistics" -Method GET
```

## Troubleshooting

### Common Issues for AI Assistants

1. **Database Table Missing**

   - **Symptom**: `SQLITE_ERROR: no such table: todos`
   - **Solution**: Ensure Flyway migrations run (check logs for migration execution)
   - **Fix**: Clean data directory and restart server

2. **Port Already in Use**

   - **Symptom**: `Port 9090 was already in use`
   - **Solution**: Stop existing Java processes
   - **Command**: `Get-Process -Name "java" | Stop-Process -Force`

3. **CORS Issues**

   - **Symptom**: Frontend cannot connect to API
   - **Solution**: Verify CORS configuration in `application.properties`
   - **Check**: `spring.web.cors.allowed-origins=http://localhost:4200`

4. **Configuration Not Loading**
   - **Symptom**: Using wrong database or default settings
   - **Solution**: Verify profile activation and property file syntax
   - **Check**: Logs show "The following 1 profile is active: 'dev'"

### Startup Success Indicators

```
✅ "Started TodoApiApplication in X seconds"
✅ "Database: jdbc:sqlite:C:/Users/slaye/IdeaProjects/todo-backend/data/dev.db"
✅ "Tomcat started on port 9090"
✅ "Flyway: Schema 'main' is up to date"
```

## Project Structure

```
todo-backend/
├── src/main/java/com/todoapi/
│   ├── TodoApiApplication.java      # Main Spring Boot application
│   ├── config/                      # Configuration classes
│   │   └── OpenApiConfig.java       # OpenAPI documentation config
│   ├── domain/                      # Domain entities
│   │   └── Todo.java               # Todo JPA entity
│   ├── dto/                        # Data Transfer Objects
│   │   ├── CreateTodoRequest.java   # Create todo request
│   │   ├── UpdateTodoRequest.java   # Update todo request
│   │   └── TodoStatisticsDto.java   # Statistics response
│   ├── repository/                 # Data access layer
│   │   └── TodoRepository.java     # Spring Data JPA repository
│   ├── service/                    # Business logic layer
│   │   ├── TodoService.java        # Todo business logic
│   │   └── TodoServiceImpl.java    # Todo service implementation
│   └── controller/                 # REST API controllers
│       └── TodoController.java     # Todo REST endpoints
├── src/main/resources/
│   ├── application.properties      # Main configuration
│   ├── application-dev.properties  # Development configuration
│   └── db/migration/              # Flyway migration scripts
│       └── V1__Create_todos_table.sql
├── src/test/java/                 # Test classes
├── data/                          # SQLite database directory
│   └── dev.db                     # Development database file
├── build.gradle                   # Gradle build configuration
└── README.md                      # This file
```

## Integration

This backend is designed to work with the Angular frontend located at:
`d:\ProgettiD\javaFXtoAngular\todo-frontend\todo-angular-app\`

**Frontend Connection:**

- **Backend URL**: `http://localhost:9090`
- **Frontend URL**: `http://localhost:4200`
- **CORS**: Configured to allow frontend requests
- **API Base**: `/api/v1/todos`

---

**For AI Development**: Always use the non-blocking startup command to maintain terminal availability for continued development tasks.
