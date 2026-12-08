#!/usr/bin/env bash
# Bootstrap lab infra: Postgres (+ init SQL) + Keycloak realm import.
# Usage: ./scripts/bootstrap.sh [--with-ai] [--reset]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

WITH_AI=0
RESET=0
for arg in "$@"; do
  case "$arg" in
    --with-ai) WITH_AI=1 ;;
    --reset) RESET=1 ;;
    -h|--help)
      echo "Usage: $0 [--with-ai] [--reset]"
      echo "  --with-ai  also start Ollama (compose profile ai)"
      echo "  --reset    docker compose down -v before starting (DESTROYS DB volumes)"
      exit 0
      ;;
    *)
      echo "Unknown option: $arg" >&2
      exit 1
      ;;
  esac
done

if [[ ! -f .env ]]; then
  echo "==> Creating .env from .env.example (chmod 600)"
  cp .env.example .env
  chmod 600 .env
fi

# shellcheck disable=SC1091
set -a
source .env
set +a

if [[ "$RESET" -eq 1 ]]; then
  echo "==> Resetting containers and volumes (data will be lost)"
  docker compose --profile ai down -v
fi

COMPOSE_ARGS=(up -d postgres keycloak)
if [[ "$WITH_AI" -eq 1 ]]; then
  COMPOSE_ARGS=(--profile ai up -d)
fi

echo "==> Starting infrastructure: ${COMPOSE_ARGS[*]}"
docker compose "${COMPOSE_ARGS[@]}"

echo "==> Waiting for Postgres..."
for i in $(seq 1 60); do
  if docker compose exec -T postgres pg_isready -U "${DB_USER:-smart_tourism_user}" -d smart_tourism_db >/dev/null 2>&1; then
    echo "    Postgres is ready"
    break
  fi
  if [[ "$i" -eq 60 ]]; then
    echo "Postgres did not become ready in time" >&2
    exit 1
  fi
  sleep 2
done

echo "==> Waiting for Keycloak realm smart-tourism..."
REALM_URL="${KEYCLOAK_ISSUER_URI:-http://localhost:8180/realms/smart-tourism}"
for i in $(seq 1 90); do
  # Require a JSON body with "realm" so a foreign HTTP service on the same port cannot fake readiness.
  if curl -sf "$REALM_URL" 2>/dev/null | grep -q '"realm"[[:space:]]*:[[:space:]]*"smart-tourism"'; then
    echo "    Realm is reachable at $REALM_URL"
    break
  fi
  if [[ "$i" -eq 90 ]]; then
    echo "Keycloak realm did not become ready at $REALM_URL." >&2
    echo "If host port 8180/8080 is busy, set KEYCLOAK_HOST_PORT and KEYCLOAK_* URIs in .env, then re-run with --reset." >&2
    exit 1
  fi
  sleep 2
done

JWKS_URL="${KEYCLOAK_JWK_SET_URI:-http://localhost:8180/realms/smart-tourism/protocol/openid-connect/certs}"
echo "==> Checking JWKS..."
curl -sf "$JWKS_URL" | grep -q keys
echo "    JWKS OK"

cat <<EOF

Infrastructure is up.

Next:
  mvn spring-boot:run     # Flyway applies V1/V2 then starts the API on :8081

Lab users (password grant via client smart-tourism-spa):
  admin / Admin123!                 role ADMIN
  tourist / Tourist123!             role TOURIST
  hotel-manager / Manager123!       role HOTEL_MANAGER
  tourism-operator / Operator123!   role TOURISM_OPERATOR
  tourism-agent / Agent123!         role TOURISM_AGENT

Example token:
  curl -s -X POST "${KEYCLOAK_ISSUER_URI:-http://localhost:8180/realms/smart-tourism}/protocol/openid-connect/token" \\
    -d "client_id=smart-tourism-spa" \\
    -d "username=tourist" \\
    -d "password=Tourist123!" \\
    -d "grant_type=password"

Keycloak admin console: http://localhost:${KEYCLOAK_HOST_PORT:-8180}  (${KEYCLOAK_ADMIN:-admin} / \$KEYCLOAK_ADMIN_PASSWORD)
EOF
