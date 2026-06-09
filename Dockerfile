FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY yugo-commons yugo-commons
RUN mvn -q -f yugo-commons/pom.xml -DskipTests install
COPY yugo-route yugo-route
RUN mvn -q -f yugo-route/pom.xml -DskipTests package

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /workspace/yugo-route/target/*.jar /app/app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
