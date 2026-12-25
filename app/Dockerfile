FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:17-jre-alpine
LABEL maintainer="srinutechguru@gmail.com"
LABEL org.opencontainers.image.source="https://github.com/srinutechguru/p06-jenkins-cicd-java-maven-pipeline"

RUN addgroup -S stggroup && adduser -S stguser -G stggroup
WORKDIR /app

COPY --from=builder /build/target/p06-java-cicd.jar ./p06-java-cicd.jar
RUN chown -R stguser:stggroup /app

USER stguser
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s \
  CMD wget -qO- http://localhost:8080/health || exit 1

CMD ["java", "-jar", "/app/p06-java-cicd.jar"]
