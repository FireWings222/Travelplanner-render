# 1. Java 17 빌드 환경
FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

COPY . .

# Gradle 실행 권한 부여
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# Spring Boot 빌드
RUN ./gradlew bootJar --no-daemon

# 실행할 JAR 파일 준비
RUN find build/libs -name "*.jar" ! -name "*-plain.jar" \
    -exec cp {} /app/app.jar \;

# 2. Java 17 실행 환경
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/app.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-Xmx256m", "-XX:+ExitOnOutOfMemoryError", "-jar", "app.jar"]
