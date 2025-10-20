FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY .. /app
RUN mvn -pl project-service -am clean package -DskipTests

FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /app/project-service/target/project-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]