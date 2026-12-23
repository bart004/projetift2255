# ---- Étape 1 : compilation ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY src ./src
RUN mkdir classes \
 && javac --release 17 -encoding UTF-8 -d classes $(find src -name '*.java')

# ---- Étape 2 : image d'exécution ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/classes ./classes
COPY docker/planif /usr/local/bin/planif
COPY docker/entrypoint.sh /usr/local/bin/entrypoint.sh
RUN sed -i 's/\r$//' /usr/local/bin/planif /usr/local/bin/entrypoint.sh \
 && chmod +x /usr/local/bin/planif /usr/local/bin/entrypoint.sh

# Données d'exemple (JSON). Pour utiliser les vôtres : docker run -v "$PWD/mes-donnees:/data" ...
COPY data /data
ENV DATA_DIR=/data \
    JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"
VOLUME /data

# Avec arguments : une commande. Sans argument : menu (si terminal) ou conteneur en attente (Docker Desktop).
ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
