# Gradi se iz korenske mape projekta:
#   docker build -f deployment/Dockerfile -t prpo-katalog .

# gradnja z Mavenom
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build

COPY pom.xml .
COPY katalog-api/pom.xml katalog-api/
COPY katalog-services/pom.xml katalog-services/
COPY katalog-persistence/pom.xml katalog-persistence/

COPY katalog-api/src katalog-api/src
COPY katalog-services/src katalog-services/src
COPY katalog-persistence/src katalog-persistence/src

# testi se izvajajo v CI, tu jih preskočimo
RUN mvn -B package -DskipTests

# samo JRE in zgrajena aplikacija
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/katalog-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/katalog-api/target/quarkus-app/*.jar ./
COPY --from=build /build/katalog-api/target/quarkus-app/app/ app/
COPY --from=build /build/katalog-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
