# Etapa 1: compilar com Maven e JDK 21. O resultado e so o jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia primeiro so o que descreve as dependencias, para que o cache do
# Docker seja reaproveitado quando o que muda for apenas codigo-fonte.
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
RUN ./mvnw -B -q -DskipTests dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q -DskipTests package

# Etapa 2: so o JRE. O container final nao leva Maven nem codigo-fonte.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/payrecon-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
