# Stage 1: Build JAR aplikasi dengan Maven + JDK 27
FROM maven:3.10-eclipse-temurin-27 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime ringan dengan JRE 27 + fontconfig untuk OpenPDF & Apache POI
FROM eclipse-temurin:27-jre
RUN apt-get update && \
    apt-get install -y --no-install-recommends fontconfig fonts-dejavu-core && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app
RUN mkdir -p /app/storage/data /app/storage/uploads

COPY --from=build /workspace/target/*.jar /app/app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-Xms64m", "-Xmx224m", "-XX:+UseSerialGC", "-XX:MaxMetaspaceSize=128m", "-XX:ReservedCodeCacheSize=48m", "-Xss256k", "-jar", "/app/app.jar"]
