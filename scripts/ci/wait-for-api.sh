#!/usr/bin/env bash

set -euo pipefail

HEALTH_URL="${1:?Missing readiness URL}"
LOG_FILE="${2:?Missing application log path}"
PID_FILE="${3:?Missing application PID file path}"

MAX_ATTEMPTS=45
RETRY_INTERVAL=2

if [[ ! -f "$PID_FILE" ]]; then
    echo "Application PID file not found: $PID_FILE"
    exit 1
fi

APP_PID=$(cat "$PID_FILE")

for ((attempt = 1; attempt <= MAX_ATTEMPTS; attempt++)); do

    if ! kill -0 "$APP_PID" 2>/dev/null; then
        echo "Application stopped unexpectedly"
        tail -n 100 "$LOG_FILE"
        exit 1
    fi

    if curl --fail --silent --max-time 2 \
        "$HEALTH_URL" > /dev/null; then

        echo "Application is ready: $HEALTH_URL"
        exit 0
    fi

    echo "Waiting for application... attempt $attempt/$MAX_ATTEMPTS"

    sleep "$RETRY_INTERVAL"
done

echo "Application readiness timed out"
tail -n 100 "$LOG_FILE"

exit 1
