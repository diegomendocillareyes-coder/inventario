# Etapa 1: compila el programa con Maven
FROM maven:3.9-eclipse-temurin-25 AS compilar
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

# Etapa 2: la imagen final solo lleva Java y el programa
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=compilar /app/target/*.jar app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
