# Lokalna gruča kind. Ukazi:
#   make deploy          gruča, slika, manifesti
#   make forward         dostop na http://localhost:8000
#   make clean           izbriše aplikacijo skupaj s podatki
#   make delete-cluster  izbriše gručo

KUBECTL := kubectl --context kind-kind
SECRETS := deployment/kubernetes/secrets.yaml

.PHONY: deploy cluster image forward clean delete-cluster

deploy: image
	$(KUBECTL) apply -f deployment/kubernetes/
	$(KUBECTL) -n katalog rollout restart deployment/katalog deployment/gateway
	$(KUBECTL) -n katalog rollout status statefulset/postgres --timeout=180s
	$(KUBECTL) -n katalog rollout status deployment/katalog --timeout=180s
	$(KUBECTL) -n katalog rollout status deployment/gateway --timeout=180s

cluster:
	$(if $(wildcard $(SECRETS)),,$(error Manjka $(SECRETS). Kopiraj secrets.yaml.example in ga izpolni))
	$(if $(filter kind,$(shell kind get clusters)),,kind create cluster)
	$(KUBECTL) wait --for=condition=Ready node --all --timeout=120s

image: cluster
	docker build -f deployment/Dockerfile -t katalog:local .
	kind load docker-image katalog:local

forward:
	$(KUBECTL) -n katalog port-forward service/gateway 8000:8000

clean:
	$(KUBECTL) delete namespace katalog --ignore-not-found

delete-cluster:
	kind delete cluster
