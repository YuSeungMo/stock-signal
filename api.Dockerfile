FROM bellsoft/liberica-openjre-alpine:21

WORKDIR /app

COPY stock-signal-api-0.0.1-SNAPSHOT.jar stock-signal-api.jar

ENTRYPOINT ["java","-jar","-Dspring.profiles.active=dev","stock-signal-api.jar"]