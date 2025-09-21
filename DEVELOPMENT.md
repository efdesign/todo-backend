# Development Guide

## Running the Backend Server

### Recommended Non-Blocking Method

Use this command to start the backend server in a separate PowerShell window without blocking the current terminal:

```powershell
cd c:\Users\slaye\IdeaProjects\todo-backend; Start-Process powershell -ArgumentList "-NoExit", "-Command", ".\gradlew.bat bootRun --info" -PassThru
```

This command:

- Changes to the project directory
- Starts a new PowerShell process
- Runs the Gradle bootRun task with detailed info logging
- Uses `-NoExit` to keep the window open after execution
- Uses `-PassThru` to return the process object
- Does not block the current terminal

### Database Configuration

- **Development Profile**: `dev` (default)
- **Database Location**: `data/dev.db` (absolute path: `C:/Users/slaye/IdeaProjects/todo-backend/data/dev.db`)
- **Auto-Migration**: Enabled via Flyway
- **Port**: 9090

### Development Workflow

1. Ensure no old database files exist in project root
2. Use the recommended command above to start the backend
3. Backend will automatically create the database and run migrations
4. Frontend can connect to `http://localhost:9090`

### Configuration Files

- `src/main/resources/application.properties` - Main configuration (sets dev as default profile)
- `src/main/resources/application-dev.properties` - Development-specific overrides
- Database path is configured with absolute paths to avoid conflicts

### CORS Configuration

The backend is configured to accept requests from:

- `http://localhost:4200` (Angular dev server)
- `http://127.0.0.1:4200` (Alternative localhost)
