# Imagem única (ADR 0005): o build do Vue vai para dentro do jar e o Spring Boot serve front e API na
# mesma origem. Roda igual em qualquer lugar que aceite Docker: VPS, Railway, Render, Fly.
#   docker build -t devolta .

# 1. Front
FROM node:24-alpine AS front
WORKDIR /front
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build-only

# 2. API, com o front em static/
FROM eclipse-temurin:21-jdk AS api
WORKDIR /app
COPY backend/gradlew backend/settings.gradle.kts backend/build.gradle.kts ./
COPY backend/gradle gradle
RUN ./gradlew dependencies --no-daemon > /dev/null
COPY backend/src src
COPY --from=front /front/dist src/main/resources/static
RUN ./gradlew bootJar --no-daemon

# 3. Execução: só a JRE, heap limitada ao contêiner
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
USER app
COPY --from=api /app/build/libs/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
