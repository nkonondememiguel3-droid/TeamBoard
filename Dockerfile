# ---- Build stage: compile the WAR and fetch the JDBC driver ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---- Runtime stage: Open Liberty with only the features server.xml asks for ----
FROM icr.io/appcafe/open-liberty:kernel-slim-java21-openj9-ubi-minimal

COPY --chown=1001:0 src/main/liberty/config/ /config/
# Installs the features listed in server.xml (webProfile-11.0).
RUN features.sh

COPY --chown=1001:0 --from=build /app/target/jdbc/ /config/jdbc/
COPY --chown=1001:0 --from=build /app/target/TeamBoard.war /config/apps/

# Pre-warms the server so the container starts faster.
RUN configure.sh

EXPOSE 9080 9443
