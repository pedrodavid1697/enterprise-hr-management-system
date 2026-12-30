
# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

RUN chmod +x mvnw

COPY src ./src

RUN ./mvnw -B clean package -DskipTests


# Stage 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

# Create a non-root application user
RUN useradd --system --uid 10001 appuser

# Copy executable JAR from build stage
COPY --from=build --chown=appuser:appuser /workspace/target/*.jar app.jar

#Logback Config
RUN mkdir -p /app/logs && chown -R appuser:appuser /app/logs
USER appuser

## Give ownership to application user
##RUN chown appuser:appuser app.jar
#
#USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
