# Build the jar first: ./gradlew :backend:bootJar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/docket-backend.jar app.jar
ENV DOCKET_STORAGE_ROOT=/data
VOLUME /data
EXPOSE 8470
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
