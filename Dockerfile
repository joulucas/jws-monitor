FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
RUN addgroup -S jwsgroup && adduser -S jwsuser -G jwsgroup
COPY --from=builder /app/target/*.jar app.jar
RUN chown jwsuser:jwsgroup app.jar
USER jwsuser
EXPOSE 8080
# HEALTHCHECK --interval=30s --timeout=10s --start-period=120s  --retries=5 \
#   CMD curl -f http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]  