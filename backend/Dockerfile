FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn package -DskipTests -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Run as a non-root user (audit L4).
RUN addgroup -S deliverradar && adduser -S deliverradar -G deliverradar && chown -R deliverradar:deliverradar /app
USER deliverradar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
