# ==================== Build Stage ====================
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml and download dependencies first (speeds up rebuilds)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# ==================== Runtime Stage ====================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for better security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring

# Copy the exact JAR that Maven built (this is the critical line)
COPY --from=build /app/target/zingo-backend-0.0.1-SNAPSHOT.jar app.jar

# Render uses the $PORT environment variable (default 10000)
EXPOSE 10000

# Run with production profile + container-friendly JVM flags
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-jar", \
    "app.jar", \
    "--spring.profiles.active=prod"]