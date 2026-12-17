# ==============================================================================
# 1. BUILD STAGE: Compilación de la app y creación del JRE a medida
# ==============================================================================
FROM eclipse-temurin:25-jdk-alpine AS build
LABEL version="3.0"
LABEL description="Sistema de Gestion Psicologica"
LABEL maintainer="Ing. Fernando Chimarro"
WORKDIR /app

# Copiar wrapper y dependencias para aprovechar la caché de capas de Docker
COPY mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline

# Copiar código fuente y empaquetar la aplicación
COPY src/ src/
RUN ./mvnw -q -DskipTests clean package && cp target/*.jar /app/app.jar

# Creación de un JRE personalizado, mínimo y ultra liviano usando jlink
# Modifica únicamente la sección de RUN $JAVA_HOME/bin/jlink en tu Dockerfile:
RUN $JAVA_HOME/bin/jlink \
    --add-modules java.base,java.compiler,java.logging,java.naming,java.sql,java.transaction.xa,java.xml,java.desktop,java.management,java.security.jgss,java.instrument,java.net.http,jdk.unsupported \
    --strip-debug \
    --no-man-pages \
    --no-header-files \
    --compress=2 \
    --output /custom-jre


# ==============================================================================
# 2. RUNTIME STAGE: Imagen final ultra ligera
# ==============================================================================
FROM alpine:latest
WORKDIR /app

ENV LANG=C.UTF-8 \
    TZ=America/Guayaquil

# Instalar dependencias del sistema mínimas que Java y Alpine necesitan (como glibc/zlib/tzdata)
RUN apk add --no-cache tzdata libstdc++

# Copiar el JRE personalizado desde la etapa de compilación
COPY --from=build /custom-jre /opt/jre
ENV PATH="/opt/jre/bin:$PATH"

# Copiar el ejecutable de tu aplicación
COPY --from=build /app/app.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
