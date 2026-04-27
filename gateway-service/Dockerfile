FROM maven:3.9.5-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY common/common-core/pom.xml ./common/common-core/
COPY common/common-api/pom.xml ./common/common-api/
COPY common/common-starter/pom.xml ./common/common-starter/
COPY gateway-service/pom.xml ./gateway-service/

RUN mvn dependency:go-offline -B

COPY . .

RUN mvn clean package -DskipTests -pl gateway-service -am

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache curl

COPY --from=builder /app/gateway-service/target/*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms512m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
