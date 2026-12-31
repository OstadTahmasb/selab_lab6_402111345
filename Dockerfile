FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /build/backend
COPY backend/pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY backend/src/main src/main
COPY frontend /build/frontend
RUN mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S -G app -u 10001 app
WORKDIR /app
COPY --from=build /build/backend/target/selab-*.jar app.jar
USER 10001:app
ARG VERSION=local
ENV APP_VERSION=$VERSION
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=4s --start-period=45s --retries=3 \
    CMD wget -qO- -T 3 http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=55.0", "-jar", "app.jar"]
