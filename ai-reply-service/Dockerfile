FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY common-lib/pom.xml common-lib/
COPY ai-reply-service/pom.xml ai-reply-service/

RUN mvn dependency:go-offline -pl ai-reply-service -am -B

COPY common-lib/src common-lib/src
COPY ai-reply-service/src ai-reply-service/src

RUN mvn package -pl ai-reply-service -am -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=build /app/ai-reply-service/target/*.jar app.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "app.jar"]
