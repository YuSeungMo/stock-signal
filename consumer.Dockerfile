FROM bellsoft/liberica-openjre-alpine:21

WORKDIR /app

COPY stock-signal-consumer-0.0.1-SNAPSHOT.jar stock-signal-consumer.jar

ENTRYPOINT ["java","-jar","-Dspring.profiles.active=dev","stock-signal-consumer.jar"]