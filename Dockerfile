# ---------- Step 1: build the app ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

# Build the jar (the tests are run locally with .\mvnw test)
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

# ---------- Step 2: run the app (small image, no build tools) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/chatbot-0.0.1-SNAPSHOT.jar app.jar

# Fit into a small (512 MB) free hosting plan
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"

# The hosting site sets PORT; 8080 is used locally
EXPOSE 8080

# Run as a normal user, not root
RUN useradd --system --uid 1001 appuser
USER appuser

# The OpenAI key is NOT in the image: it is given as the OPENAI_API_KEY environment variable
ENTRYPOINT ["java", "-jar", "app.jar"]
