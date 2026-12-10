FROM debian:bookworm-slim

RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-17-jdk \
    maven \
    python3 \
    chromium \
    chromium-driver \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY pom.xml checkstyle.xml ./
RUN mvn dependency:go-offline -B

COPY .claude ./.claude
COPY src ./src

CMD ["mvn", "checkstyle:check", "test", "-Dheadless=true"]
