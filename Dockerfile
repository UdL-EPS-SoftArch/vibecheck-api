# Build stage: Maven and JDK 21 build the jar inside the image.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# Runtime stage: only the JRE and the repackaged jar.
FROM eclipse-temurin:21-jre

WORKDIR /home/app
COPY --from=build /build/target/*.jar ./app.jar

EXPOSE 8080
CMD java $JAVA_OPTS -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE -jar app.jar
