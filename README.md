# Katalog – Quarkus

Minimalen večmodulni projekt Maven, ki prikazuje REST API, izdelan z ogrodjem
Quarkus, po načelih čiste arhitekture (`api → services ← persistence`):

- `katalog-api` vsebuje REST vmesnik in DTO-je,
- `katalog-services` vsebuje domenski model, vmesnik `DogodekDao` in CDI storitev
  za upravljanje dogodkov,
- `katalog-persistence` vsebuje entiteto ter JDBC DAO in JPA DAO (s Panache
  repozitorijem) za PostgreSQL.

`katalog-services` ne pozna persistence. `katalog-persistence` je odvisen od
`katalog-services`, `katalog-api` pa persistenco potrebuje le ob izvajanju.
CDI producer izbere DAO glede na nastavitev `katalog.persistenca.nacin`
(`jdbc` ali `jpa`). Brez te nastavitve uporabi JPA. Za preklop ob naslednjem
zagonu istega artefakta nastavi okoljsko spremenljivko `KATALOG_PERSISTENCA_NACIN`.

## Zahteve

- Java 25 ali novejša
- Maven 3.9 ali novejši
- Docker z Docker Compose

## Podatkovna baza

```shell
docker compose -f deployment/docker-compose.yml up -d --wait
```

Shemo ob zagonu aplikacije ustvari in posodablja Liquibase iz
`katalog-persistence/src/main/resources/db/changeLog.xml`. Za spremembo sheme dodaj
nov `changeSet`. Bazo skupaj s podatki izbrišeš z:

```shell
docker compose -f deployment/docker-compose.yml down -v
```

## Gradnja

```shell
mvn clean package
```

## Zagon

```shell
mvn -pl katalog-api -am compile io.quarkus:quarkus-maven-plugin:3.40.1.1:dev
```

Aplikacija posluša na naslovu `http://localhost:8080`. Preglej končne točke na `http://localhost:8080/api/v1/q/swagger-ui/`
