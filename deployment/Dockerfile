FROM eclipse-temurin:21-jdk-alpine
VOLUME /tmp
COPY applications/app-service/build/libs/*.jar solicitudes.jar
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djava.security.egd=file:/dev/./urandom"
RUN adduser -D  appuser
USER appuser
ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS  -jar solicitudes.jar" ]
