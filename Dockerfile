# ---------- Stage 1 : build ----------
FROM maven:3.8.7-eclipse-temurin-17 AS build
WORKDIR /app

# Couche mise en cache : les dépendances ne sont retéléchargées que si le pom change
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Stage 2 : runtime ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Utilisateur non-root + dossier d'uploads
RUN addgroup -S spring && adduser -S spring -G spring \
 && mkdir -p /app/uploads \
 && chown -R spring:spring /app

COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

ENV UPLOAD_DIR=/app/uploads \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

USER spring
EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8081/api/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]