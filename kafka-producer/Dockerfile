FROM maven:3.6.3-jdk-11 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /app/target/kafka-producer-1.0.0.jar app.jar
COPY --from=build /app/target/classes/kafka-producer.properties /app/
CMD ["java", "-jar", "app.jar"]
