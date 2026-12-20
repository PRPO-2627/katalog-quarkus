# Katalog – Quarkus

Minimalen večmodulni projekt Maven, ki prikazuje REST API, izdelan z ogrodjem
Quarkus. Modul `katalog-api` vsebuje REST vmesnik, modul `katalog-services` pa
CDI storitev za upravljanje dogodkov. Modul `katalog-persistence`
vsebuje model ter JDBC DAO in JPA DAO (s Panache repozitorijem) za PostgreSQL.
CDI producer izbere DAO glede na nastavitev `katalog.persistenca.nacin`
(`jdbc` ali `jpa`). Brez te nastavitve uporabi JPA. Za preklop ob naslednjem
zagonu istega artefakta nastavi okoljsko spremenljivko `KATALOG_PERSISTENCA_NACIN`.
`katalog-api` je odvisen od `katalog-services`, ta pa od `katalog-persistence`.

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

## Zagon v Kubernetesu (kind)

Potrebuješ Docker, [kind](https://kind.sigs.k8s.io/), `kubectl` in `make`. Ukaze
izvedi v korenski mapi projekta.

Pred prvim zagonom ustvari datoteko z gesli tako, da kopiraš
`deployment/kubernetes/secrets.yaml.example` v `deployment/kubernetes/secrets.yaml`
in zamenjaš vrednosti v `<...>`. Datoteke `secrets.yaml` ni v gitu.

```shell
make deploy    # ustvari gručo, zgradi sliko in postavi aplikacijo
make forward   # odpre dostop na http://localhost:8000 (pusti teči)
```

| Ukaz | Opis |
|---|---|
| `make clean` | izbriše aplikacijo **skupaj s podatki v bazi** |
| `make delete-cluster` | izbriše gručo kind |

### Brez make

Datoteko `secrets.yaml` pripravi enako kot zgoraj, nato izvedi:

```shell
# 1. ustvari gručo (samo prvič) in preveri, da je vozlišče Ready
kind create cluster
kubectl config use-context kind-kind
kubectl get nodes

# 2. zgradi sliko in jo naloži v gručo
docker build -f deployment/Dockerfile -t katalog:local .
kind load docker-image katalog:local

# 3. postavi vse vire in počakaj, da so podi pripravljeni
kubectl apply -f deployment/kubernetes/
kubectl -n katalog get pods --watch    # prekini s Ctrl+C

# 4. odpri dostop na http://localhost:8000 (pusti teči)
kubectl -n katalog port-forward service/gateway 8000:8000
```

Po spremembi kode ali nastavitev ponovi 2. in 3. korak ter znova zaženi aplikacijo
in prehod:

```shell
kubectl -n katalog rollout restart deployment/katalog deployment/gateway
```

Aplikacijo skupaj s podatki izbrišeš s `kubectl delete namespace katalog`, gručo pa
s `kind delete cluster`.

### API

Zahtevki gredo prek API prehoda (nginx), ki dovoli 60 zahtevkov na minuto na naslov IP
(s kratkimi sunki do 10 dodatnih). Aplikacija in baza sta dostopni samo znotraj gruče.

| Metoda | Pot | Opis |
|---|---|---|
| `GET` | `/api/v1/dogodki` | vsi dogodki |
| `POST` | `/api/v1/dogodki` | nov dogodek |
| `GET` | `/api/v1/dogodki/{id}` | en dogodek |
| `PUT` | `/api/v1/dogodki/{id}` | posodobi dogodek |
| `DELETE` | `/api/v1/dogodki/{id}` | izbriši dogodek |

Manifesti so v mapi `deployment/kubernetes/`:

| Datoteka | Vsebina |
|---|---|
| `00-namespace.yaml` | namespace `katalog` |
| `configmap.yaml` | nastavitve aplikacije in prehoda |
| `secrets.yaml` | uporabniško ime in geslo baze |
| `db.yaml` | PostgreSQL (StatefulSet) |
| `api.yaml` | aplikacija |
| `gateway.yaml` | API prehod |
