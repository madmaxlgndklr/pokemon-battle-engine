FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
RUN ./gradlew :battle-service:installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/battle-service/build/install/battle-service .
EXPOSE 8090
ENTRYPOINT ["bin/battle-service"]
