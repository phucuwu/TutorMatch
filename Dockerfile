FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
RUN mvn --batch-mode --no-transfer-progress package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/tutormatch-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=railway
ENTRYPOINT ["java", "-jar", "app.jar"]
