# Dockerfile para aplicação Spring Boot Java
# Usando uma abordagem simplificada com Maven

# Stage 1: Build da aplicação
FROM eclipse-temurin:17-jdk-alpine AS builder

# Instalar Maven
RUN apk add --no-cache maven

# Definir diretório de trabalho
WORKDIR /app

# Copiar pom.xml primeiro para cache de dependências
COPY pom.xml ./

# Baixar dependências (cache layer)
RUN mvn dependency:go-offline -B

# Copiar código fonte
COPY src ./src

# Build da aplicação
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime da aplicação
FROM eclipse-temurin:17-jre-jammy

# Instalar curl para health checks (jammy usa apt)
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Criar usuário não-root para segurança (jammy usa groupadd/useradd)
RUN groupadd -g 1001 spring && \
    useradd -r -u 1001 -g spring spring

# Definir diretório de trabalho
WORKDIR /app

# Copiar JAR da aplicação do stage anterior
COPY --from=builder /app/target/*.jar app.jar

# Dar permissão ao usuário spring
RUN chown spring:spring app.jar

# Mudar para usuário não-root
USER spring

# Expor porta da aplicação
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Comando para executar a aplicação
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# Labels para metadados
LABEL maintainer="portfolio@example.com"
LABEL description="Java Spring Boot CRUD Application"
LABEL version="1.0.0"