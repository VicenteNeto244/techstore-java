# ---------- Etapa 1: compilar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copia só o necessário para baixar as dependências. Esta camada fica em cache
# e só é refeita quando o pom.xml muda, o que acelera os próximos builds.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Corrige o fim de linha (CRLF do Windows quebraria o script no Linux) e dá permissão de execução.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

# ---------- Etapa 2: imagem final, só com o Java necessário para rodar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# A aplicação roda com um usuário comum, sem privilégios de administrador.
RUN useradd --system --create-home appuser
COPY --from=build /app/target/*.jar app.jar
USER appuser

EXPOSE 8080
# MaxRAMPercentage: usa a memória do contêiner de forma segura em hospedagens pequenas.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
