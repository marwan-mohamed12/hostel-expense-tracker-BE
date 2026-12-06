# One Railway service: the Angular app and the API in a single process.
# Context is this backend repo. The UI is cloned from the public frontend repo.
# Resource caps and sleep live in railway.toml so the Free plan stays within $5.

FROM node:22-alpine AS web
RUN apk add --no-cache git
ARG FRONTEND_REPO=https://github.com/marwan-mohamed12/hostel-expense-tracker.git
ARG FRONTEND_REF=fix/save-loader-residents-payments
WORKDIR /src
RUN git clone --depth 1 --branch "${FRONTEND_REF}" "${FRONTEND_REPO}" .
RUN npm ci && npm run build

FROM maven:3.9.9-eclipse-temurin-21 AS api
WORKDIR /src
COPY pom.xml .
COPY src ./src
COPY --from=web /src/dist/hostel-expense-tracker/browser/ ./src/main/resources/static/
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 1001 app \
    && useradd --system --uid 1001 --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && mkdir -p /app/data

WORKDIR /app
COPY --from=api /src/target/hostel-expense-tracker-be-*.jar /app/app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN chmod 755 /app/docker-entrypoint.sh

ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_TOOL_OPTIONS="-Xms128m -Xmx256m -XX:+UseSerialGC -XX:MaxMetaspaceSize=96m -XX:ReservedCodeCacheSize=32m -Xss256k -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/urandom"
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=120s --retries=5 \
    CMD curl -fsS "http://127.0.0.1:${PORT:-8080}/api/health" || exit 1

ENTRYPOINT ["/app/docker-entrypoint.sh"]
