FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests


FROM eclipse-temurin:21-jre AS runner
WORKDIR /app
RUN useradd -r -u 1001 spring
COPY --from=builder --chown=1001:1001 /app/target/fitness-service-0.0.1-SNAPSHOT.jar ./app.jar
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]