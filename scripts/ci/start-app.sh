#!/usr/bin/env bash

set -euo pipefail

JAR_PATH="${1:?Missing application JAR path}"
LOG_FILE="${2:?Missing application log path}"
PID_FILE="${3:?Missing application PID file path}"

if [[ ! -f "$JAR_PATH" ]]; then
    echo "Application JAR not found: $JAR_PATH"
    exit 1
fi

if [[ -e "$PID_FILE" ]]; then
    echo "PID file already exists: $PID_FILE"
    exit 1
fi

mkdir -p "$(dirname "$LOG_FILE")"
mkdir -p "$(dirname "$PID_FILE")"

nohup java -jar "$JAR_PATH" \
    > "$LOG_FILE" 2>&1 < /dev/null &

APP_PID=$!

echo "$APP_PID" > "$PID_FILE"
echo "Application started with PID: $APP_PID"
