FROM ubuntu:latest
LABEL authors="AmitTripathi"

ENTRYPOINT ["top", "-b"]

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/*.jar app.jar
USER 10001:10001
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]