FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/admin-server.jar app.jar
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
