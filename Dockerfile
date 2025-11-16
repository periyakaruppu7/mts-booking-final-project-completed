# ---------- 1️⃣ Build Stage ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build

# Set working directory
WORKDIR /app

# Copy pom.xml and download dependencies (for better caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the entire project and build the jar
COPY src ./src
RUN mvn clean package -DskipTests

# ---------- 2️⃣ Runtime Stage ----------
FROM eclipse-temurin:17-jdk-jammy

# Set working directory for the runtime container
WORKDIR /app

# Copy only the built JAR file from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port 8080 (Render expects this)
EXPOSE 8080

# Define environment variables (can override in Render Dashboard)
ENV SPRING_PROFILES_ACTIVE=prod
ENV SERVER_PORT=8080

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]