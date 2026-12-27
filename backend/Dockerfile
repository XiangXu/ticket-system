# 构建上下文是仓库根目录，因为需要 db/migration
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY backend/pom.xml .
RUN mvn -q -B dependency:go-offline
COPY backend/src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/app.jar app.jar
COPY db/migration db/migration
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
