# Bygg
FROM maven:3.9-eclipse-temurin-21 AS bygg
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Testerna körs separat med `mvn test` (integrationstesterna behöver Docker).
RUN mvn -B -q package -DskipTests

# Kör
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=bygg /app/target/uppfoljning-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
