# Dockerfile para Produto CRUD App
FROM openjdk:17-jdk-slim

# Informações do maintainer
LABEL maintainer="joao victor <jvancim@gmail.com>"
LABEL description="Sistema CRUD de Produtos - Spring Boot Application"

# Diretório de trabalho
WORKDIR /app

# Copiar o JAR da aplicação
COPY target/produto-crud-*.jar app.jar

# Expor a porta 8080
EXPOSE 8080

# Variáveis de ambiente para otimização JVM
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Comando para executar a aplicação
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1