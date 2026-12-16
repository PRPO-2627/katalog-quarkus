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

## Zagon v Dockerju

Aplikacijo lahko namesto z Mavenom zaženeš v vsebniku. Ukaze izvedi v korenski mapi
projekta; Java in Maven za to nista potrebna.

```shell
# 1. zaženi podatkovno bazo
docker compose -f deployment/docker-compose.yml up -d --wait postgres

# 2. zgradi sliko aplikacije
docker build -f deployment/Dockerfile -t katalog .

# 3. zaženi aplikacijo v istem omrežju kot bazo
docker run --rm --name katalog-app -p 8080:8080 --network katalog_default -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://postgres:5432/katalog katalog
```

API je nato na voljo na `http://localhost:8080/api/v1/dogodki`.

Z `--network katalog_default` se aplikacija priključi na omrežje, ki ga ustvari Docker
Compose. V naslovu baze je `postgres` ime storitve iz `deployment/docker-compose.yml`;
`localhost` bi znotraj vsebnika pomenil vsebnik aplikacije.

Za uporabo JPA namesto JDBC pred zadnji `katalog` dodaj `-e KATALOG_PERSISTENCA_NACIN=jpa`.

V bazo lahko pogledaš z:

```shell
docker exec -it katalog-postgres psql -U katalog -d katalog
```

Aplikacijo ustaviš s `Ctrl+C`, bazo pa z `docker compose -f deployment/docker-compose.yml down`
(podatki se ohranijo).
