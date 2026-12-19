#!/usr/bin/env bash

set -euo pipefail

PID_FILE="${1:?Missing application PID file path}"

if [[ ! -f "$PID_FILE" ]]; then
    echo "No application PID file found"
    exit 0
fi

APP_PID=$(cat "$PID_FILE")

if [[ ! "$APP_PID" =~ ^[1-9][0-9]*$ ]] || [[ "$APP_PID" -le 1 ]]; then
    echo "Invalid application PID: $APP_PID"
    exit 1
fi

if kill -0 "$APP_PID" 2>/dev/null; then
    echo "Sending termination signal to application PID: $APP_PID"
    kill "$APP_PID"
else
    echo "Application is no longer running"
fi

rm -f "$PID_FILE"
