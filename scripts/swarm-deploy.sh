#!/usr/bin/env bash
# Despliega y valida el stack EventPass en un nodo Swarm Manager.
set -euo pipefail

COMPOSE_FILE="${1:-docker-compose.yml}"
STACK="${STACK:-eventpass}"
SERVICIOS_ESPERADOS=5
INTENTOS_MAXIMOS=30
ESPERA_SEGUNDOS=10

if [ -f .env ]; then
  set -a
  . ./.env
  set +a
fi

if [ ! -f "$COMPOSE_FILE" ]; then
  echo "ERROR: No existe el archivo $COMPOSE_FILE"
  exit 1
fi

docker stack deploy --compose-file "$COMPOSE_FILE" --with-registry-auth "$STACK"

echo
echo "Esperando que los $SERVICIOS_ESPERADOS servicios alcancen sus replicas deseadas..."

for intento in $(seq 1 "$INTENTOS_MAXIMOS"); do
  SERVICIOS="$(docker stack services --format '{{.Name}} {{.Replicas}}' "$STACK")"

  CANTIDAD="$(printf '%s\n' "$SERVICIOS" | sed '/^$/d' | wc -l | tr -d ' ')"

  if [ "$CANTIDAD" -eq "$SERVICIOS_ESPERADOS" ] && \
    printf '%s\n' "$SERVICIOS" | awk '
      {
        split($2, replicas, "/")
        if (replicas[1] != replicas[2]) fallidos++
      }
      END { exit (fallidos > 0) }
    '; then
    echo "Correcto: los $SERVICIOS_ESPERADOS servicios alcanzaron sus replicas deseadas."
    docker stack services "$STACK"
    exit 0
  fi

  echo "Intento $intento/$INTENTOS_MAXIMOS: servicios pendientes."
  printf '%s\n' "$SERVICIOS"
  sleep "$ESPERA_SEGUNDOS"
done

echo "ERROR: El despliegue no alcanzo el estado esperado."
docker stack services "$STACK"
docker stack ps "$STACK" --no-trunc
exit 1
