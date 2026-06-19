# Estágio 1: Build com Gradle
FROM gradle:7.6-jdk17 AS build
WORKDIR /app
COPY --chown=gradle:gradle . .
# Executa a geração do Avro e o build do jar
RUN ./gradlew bootJar -x test

# Estágio 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# No Gradle, o build gera o jar dentro de build/libs/
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]