# ---- Build Stage ----
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /app

# Bağımlılıkları önce çek (layer cache için)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Kaynak kodu kopyala ve derle
COPY src ./src
RUN mvn package -DskipTests -q

# ---- Runtime Stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Build aşamasından sadece jar'ı al
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
