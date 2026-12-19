FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/docker/taskflow.jar /app/taskflow.jar

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
