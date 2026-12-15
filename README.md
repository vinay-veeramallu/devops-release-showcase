# Spring Boot DevOps Release Showcase

How do you know the container you built is both healthy and running the exact revision you intended to release? This demo builds a small Java service, then checks both conditions before Jenkins archives the release artifact.

**Jenkins → Maven build and tests → Docker image → HTTP smoke checks → archived JAR**

The service returns its health at `/actuator/health` and the running source revision at `/api/release`. The pipeline builds the JAR once, copies that same JAR into a non-root runtime image, and embeds the Git commit in the image. A test failure, failed startup, or revision mismatch stops the release. The container uses a randomly allocated loopback port so a shared build agent does not need a fixed port.

## Run it locally

Requirements: Java 21, Maven 3.9+, Docker for the container, and Git if you want to embed a real commit.

```sh
mvn -B clean verify
java -jar target/release-api.jar
```

From a separate terminal:

```sh
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:8080/api/release
```

Expected results: health is `UP`; the release endpoint reports `release-api` and revision `local`. Stop the local Java process before using port 8080 for Docker:

```sh
docker build --build-arg REVISION=demo-build -t release-api:demo .
docker run --rm -p 127.0.0.1:8080:8080 release-api:demo
```

The same release endpoint should now report revision `demo-build`.

## Run it in Jenkins

Create a Pipeline from SCM pointing to this repository and use the root `Jenkinsfile`. The Jenkins agent must have the label `linux-docker`, Java 21, Maven, Git, Docker, and curl. Use a dedicated or trusted agent with Docker access. Install the Pipeline, Git, and JUnit plugins. Check the test results, then look for a successful container smoke check and the fingerprinted JAR under build artifacts.

This is an original portfolio demo. It does not use employer code, cloud credentials, or a hosted environment. It stops at verification and does not push an image or perform a production deployment.
