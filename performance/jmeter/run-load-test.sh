#!/usr/bin/env bash
set -euo pipefail

PROFILE="${1:-smoke}"
TARGET_HOST="${TARGET_HOST:-host.docker.internal}"
TARGET_PORT="${TARGET_PORT:-8090}"
PROTOCOL="${PROTOCOL:-http}"
THINK_TIME_MS="${THINK_TIME_MS:-150}"
JMETER_IMAGE="${JMETER_IMAGE:-alpine/jmeter:5.6.3}"

case "$PROFILE" in
  smoke)
    USERS="${USERS:-5}"
    RAMPUP="${RAMPUP:-5}"
    DURATION="${DURATION:-20}"
    ;;
  load)
    USERS="${USERS:-50}"
    RAMPUP="${RAMPUP:-15}"
    DURATION="${DURATION:-60}"
    ;;
  stress)
    USERS="${USERS:-150}"
    RAMPUP="${RAMPUP:-30}"
    DURATION="${DURATION:-90}"
    ;;
  *)
    echo "Perfil invalido: $PROFILE (use: smoke | load | stress)" >&2
    exit 1
    ;;
esac

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
RUN_NAME="${PROFILE}-${TIMESTAMP}"
RUN_DIR="${SCRIPT_DIR}/results/${RUN_NAME}"
mkdir -p "$RUN_DIR"

echo "=== Apache JMeter Load Test ==="
echo "Perfil:   $PROFILE (users=$USERS, rampup=${RAMPUP}s, duration=${DURATION}s, think=${THINK_TIME_MS}ms)"
echo "Alvo:     ${PROTOCOL}://${TARGET_HOST}:${TARGET_PORT}"
echo "Saida:    $RUN_DIR"

docker run --rm \
  --memory=1g \
  --add-host=host.docker.internal:host-gateway \
  -v "${SCRIPT_DIR}:/tests" \
  "$JMETER_IMAGE" \
  -n \
  -t /tests/plataforma-academica-load.jmx \
  -l "/tests/results/${RUN_NAME}/results.jtl" \
  -j "/tests/results/${RUN_NAME}/jmeter.log" \
  -e -o "/tests/results/${RUN_NAME}/report" \
  -Jprotocol="$PROTOCOL" \
  -Jhost="$TARGET_HOST" \
  -Jport="$TARGET_PORT" \
  -Jusers="$USERS" \
  -Jrampup="$RAMPUP" \
  -Jduration="$DURATION" \
  -Jthink_time_ms="$THINK_TIME_MS"

echo "Dashboard HTML gerado em: ${RUN_DIR}/report/index.html"
