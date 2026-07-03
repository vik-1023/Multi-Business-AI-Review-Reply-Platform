FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY common-lib/pom.xml common-lib/
COPY auth-service/pom.xml auth-service/
COPY business-service/pom.xml business-service/
COPY review-service/pom.xml review-service/
COPY ai-reply-service/pom.xml ai-reply-service/
COPY notification-service/pom.xml notification-service/
COPY api-gateway/pom.xml api-gateway/

RUN mvn dependency:go-offline -pl review-service -am -B

COPY common-lib/src common-lib/src
COPY review-service/src review-service/src

RUN mvn package -pl review-service -am -Dmaven.test.skip=true -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/review-service/target/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
