# Deployment Guide

## For Users Running Your Project

### Prerequisites
1. Install **Java 21** or higher
   - Download from: https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/

2. Verify Java installation:
   ```bash
   java -version
   ```
   Should show version 21 or higher.

### Running the Project

#### Option 1: Using Maven Wrapper (Recommended)
No need to install Maven! The project includes Maven Wrapper.

**macOS/Linux:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```cmd
mvnw.cmd spring-boot:run
```

#### Option 2: Using Installed Maven
If you have Maven installed:
```bash
mvn spring-boot:run
```

### Running Tests

**macOS/Linux:**
```bash
./mvnw test
```

**Windows:**
```cmd
mvnw.cmd test
```

### Building JAR File

**macOS/Linux:**
```bash
./mvnw clean package
```

**Windows:**
```cmd
mvnw.cmd clean package
```

Then run:
```bash
java -jar target/reservation-api-0.0.1-SNAPSHOT.jar
```

## For Developers

### Setting up Development Environment

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd reservation-api
   ```

2. **Import into IDE**
   - **IntelliJ IDEA**: File → Open → Select `pom.xml`
   - **Eclipse**: File → Import → Maven → Existing Maven Projects
   - **VS Code**: Open folder and install Java Extension Pack

3. **Run from IDE**
   - Find `ReservationApiApplication.java`
   - Right-click → Run

### Project Configuration

The project is configured to work on any machine with Java 21+:
- `pom.xml` specifies Java 21
- Maven Wrapper ensures consistent Maven version
- `.mvn/jvm.config` contains JVM arguments for compatibility

### Troubleshooting

**If you get "Java version" errors:**

1. Check your JAVA_HOME:
   ```bash
   echo $JAVA_HOME  # macOS/Linux
   echo %JAVA_HOME%  # Windows
   ```

2. Set JAVA_HOME to Java 21:
   
   **macOS/Linux:**
   ```bash
   export JAVA_HOME=$(/usr/libexec/java_home -v 21)
   ```
   
   **Windows:**
   ```cmd
   set JAVA_HOME=C:\Program Files\Java\jdk-21
   ```

3. Add to your shell profile for persistence:
   - macOS/Linux: Add to `~/.zshrc` or `~/.bashrc`
   - Windows: Set in System Environment Variables

**If Maven Wrapper fails to download:**
- Check internet connection
- Try: `./mvnw wrapper:wrapper` to re-download

## CI/CD Integration

### GitHub Actions Example

```yaml
name: Java CI

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 21
      uses: actions/setup-java@v3
      with:
        java-version: '21'
        distribution: 'temurin'
    - name: Build with Maven
      run: ./mvnw clean package
    - name: Run tests
      run: ./mvnw test
```

### Docker Deployment

```dockerfile
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:
```bash
./mvnw clean package
docker build -t reservation-api .
docker run -p 8080:8080 reservation-api
```

## Production Deployment

### Environment Variables

Set these in production:
```properties
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
DATABASE_URL=<your-database-url>
JWT_SECRET=<your-secret-key>
```

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Support

For issues or questions, please check:
1. README.md for basic setup
2. This deployment guide for advanced topics
3. Open an issue in the repository
