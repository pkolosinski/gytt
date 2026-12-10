FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY server/app/build/libs/gyst-server-all.jar /app/server.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/server.jar"]
