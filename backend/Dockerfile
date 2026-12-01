# ============================================================================
# Stage 1: Build Spring Boot Application (Java 21)
# ============================================================================
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# ============================================================================
# Stage 2: Production Runtime Image
# ============================================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S oraculum && adduser -S oraculum -G oraculum
USER oraculum:oraculum

COPY --from=build /app/target/oraculum-backend-1.0.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
