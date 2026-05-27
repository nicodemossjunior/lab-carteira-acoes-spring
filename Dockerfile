FROM eclipse-temurin:11-jre

WORKDIR /app

COPY src/main/resources/brapi.dev.pem /tmp/brapi.dev.pem
RUN if [ -s /tmp/brapi.dev.pem ]; then \
		keytool -importcert \
			-noprompt \
			-trustcacerts \
			-alias brapi-dev \
			-file /tmp/brapi.dev.pem \
			-keystore "$JAVA_HOME/lib/security/cacerts" \
			-storepass changeit; \
	fi

COPY target/lab-carteira-acoes-spring-0.0.1-SNAPSHOT.jar app.jar

ENV SERVER_PORT=8080
ENV BRAPI_URL=https://brapi.dev
ENV BRAPI_TOKEN=
ENV JAVA_OPTS=

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
