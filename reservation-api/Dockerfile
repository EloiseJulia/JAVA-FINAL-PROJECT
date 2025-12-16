# Stage 1: Build stage - compile and package the application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven settings for faster dependency download (using Aliyun mirror if in China)
COPY .mvn/settings.xml /root/.m2/settings.xml

# Copy pom.xml first for better layer caching
COPY pom.xml .

# Copy source code
COPY src ./src

# Build the application (skip tests in Docker build for faster builds)
# Maven will automatically download dependencies during build
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime stage - minimal image with only JRE
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install netcat for health check (before creating user)
RUN apk add --no-cache netcat-openbsd

# Create a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Health check (using simple TCP check - can be enhanced later with actuator)
# HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
#   CMD nc -z localhost 8080 || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]

