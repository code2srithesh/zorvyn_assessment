# Use an official Maven image with Java 21 to build the app
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app
# Copy the pom.xml and source code
COPY pom.xml .
COPY src ./src

# Package the application (skip tests for faster build in this demo config)
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /app/target/ledger-core-*.jar /app/app.jar

# Optional environment variables
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=zorvyn_ledger
ENV DB_USER=zorvyn_user
ENV DB_PASSWORD=zorvyn_admin_pass
ENV JWT_SECRET=8f2a5b8e9c4c7d0f1a3b5c7e9f1a3b5c7e9f1a3b5c7e9f1a3b5c7e9f1a3b5c7e

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]