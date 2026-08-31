# Stage 1: Build stage
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

# Copy Maven Wrapper and POM files to optimize layer caching
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Pre-fetch dependencies
RUN ./mvnw dependency:go-offline -B || true

# Copy source code and build runnable artifact
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime stage
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Create non-root system user and group for security
RUN groupadd -r spring && useradd -r -g spring spring

# Copy packaged JAR from builder stage
COPY --from=builder /build/target/product-management-api-1.0.0.jar app.jar
RUN chown -R spring:spring /app

USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
