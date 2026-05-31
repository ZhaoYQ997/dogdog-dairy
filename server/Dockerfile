FROM gradle:8.10.2-jdk21 AS build

WORKDIR /home/gradle/project
COPY settings.gradle.kts build.gradle.kts ./
COPY src ./src
RUN gradle test installDist --no-daemon

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /home/gradle/project/build/install/dogdog-diary-server /app

EXPOSE 8080
CMD ["/app/bin/dogdog-diary-server"]
