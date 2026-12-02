# ---------- Stage 1: build the app ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Download dependencies first (cached between builds = faster deploys)
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Copy source code and build the jar (tests skipped; they'd need a database)
COPY src ./src
RUN mvn -q clean package -DskipTests

# ---------- Stage 2: run the app ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Keep Java within Render's free 512 MB memory limit
ENV JAVA_OPTS="-Xmx350m -XX:+UseSerialGC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]