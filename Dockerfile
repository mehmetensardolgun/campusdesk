FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre
RUN useradd -r -u 1001 campus && mkdir /data && chown campus /data
USER campus
WORKDIR /app
COPY --from=build /src/target/campusdesk.jar app.jar
ENV PORT=8080 DATA_FILE=/data/tickets.jsonl
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=5 CMD ["sh","-c","wget -qO- http://localhost:8080/health || exit 1"]
ENTRYPOINT ["java","-jar","app.jar"]
