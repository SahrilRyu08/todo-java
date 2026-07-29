FROM maven:3.9-eclipse-temurin-21 as build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

copy src ./src
run mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine as runtime
WORKDIR /app

run addgroup -S spring && adduser -S spring -G spring
user spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]