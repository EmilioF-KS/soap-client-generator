# Build stage
FROM maven:3.8-openjdk-11 as builder

WORKDIR /app
COPY pom.xml .
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Runtime stage
FROM openjdk:11-jre-slim

WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/config.json /app/config.json

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
