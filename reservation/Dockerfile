ARG MAVEN_VERSION=3.9.9
ARG JDK_IMAGE=eclipse-temurin:21-jdk
ARG JRE_IMAGE=eclipse-temurin:21-jre

FROM ${JDK_IMAGE} AS build
WORKDIR /app
COPY pom.xml mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY src src
RUN ./mvnw -q -DskipTests package

FROM ${JRE_IMAGE} AS run
WORKDIR /app
COPY --from=build /app/target/reservation-0.0.1-SNAPSHOT.jar app.jar
ENV SERVER_PORT=${SERVER_PORT:-8090}
ENV SPRING_PROFILES_ACTIVE=postgres
EXPOSE 8090
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar --server.port=${SERVER_PORT}"]
