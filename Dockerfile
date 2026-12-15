FROM eclipse-temurin:21-jre-jammy
ARG REVISION=local
LABEL org.opencontainers.image.revision=$REVISION
ENV RELEASE_REVISION=$REVISION
WORKDIR /app
COPY target/release-api.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
