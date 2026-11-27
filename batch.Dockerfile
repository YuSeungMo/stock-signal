FROM bellsoft/liberica-openjre-alpine:21

WORKDIR /app

COPY stock-signal-batch-0.0.1-SNAPSHOT.jar stock-signal-batch.jar

ENTRYPOINT ["java","-jar","-Dspring.profiles.active=dev","stock-signal-batch.jar"]