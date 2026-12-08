.PHONY: help bootstrap bootstrap-ai reset-infra up down logs app test token

help:
	@echo "Targets:"
	@echo "  make bootstrap      Start Postgres + Keycloak (realm import) and wait until ready"
	@echo "  make bootstrap-ai   Same + Ollama"
	@echo "  make reset-infra    Destroy volumes and re-bootstrap (fresh DBs + realm)"
	@echo "  make up / down      docker compose up -d / down"
	@echo "  make app            mvn spring-boot:run (Flyway migrates schema)"
	@echo "  make test           mvn test"
	@echo "  make token LAB_USER=tourist LAB_PASS=Tourist123!   Obtain a lab access token"

bootstrap:
	./scripts/bootstrap.sh

bootstrap-ai:
	./scripts/bootstrap.sh --with-ai

reset-infra:
	./scripts/bootstrap.sh --reset

up:
	docker compose up -d postgres keycloak

down:
	docker compose --profile ai down

logs:
	docker compose logs -f postgres keycloak

app:
	./mvnw spring-boot:run

test:
	./mvnw test

token:
	@curl -s -X POST "$${KEYCLOAK_ISSUER_URI:-http://localhost:8180/realms/smart-tourism}/protocol/openid-connect/token" \
	  -d "client_id=smart-tourism-spa" \
	  -d "username=$(or $(LAB_USER),tourist)" \
	  -d "password=$(or $(LAB_PASS),Tourist123!)" \
	  -d "grant_type=password" | /usr/bin/python3 -c 'import sys,json; print(json.load(sys.stdin).get("access_token",""))'
