#!/usr/bin/env bash

set -euo pipefail
shopt -s nullglob

RESULTS_DIR="${1:?Missing results directory}"
SHARD_COUNT="${2:?Missing shard count}"
MANIFEST="${3:?Missing manifest path}"

: > "$MANIFEST"

total=0

for ((shard=1; shard<=SHARD_COUNT; shard++)); do

    latest_dir=""
    latest_attempt=0

    for dir in "$RESULTS_DIR/api-test-diagnostics-shard-$shard-attempt-"*; do

        [[ -d "$dir" ]] || continue

        attempt="${dir##*-attempt-}"

        [[ "$attempt" =~ ^[1-9][0-9]*$ ]] || continue

        if (( attempt > latest_attempt )); then
            latest_dir="$dir"
            latest_attempt="$attempt"
        fi
    done

    # A single downloaded artifact may be extracted directly
    # into the destination directory.
    if [[ -z "$latest_dir" && "$SHARD_COUNT" == "1" ]]; then

        metadata=$(find "$RESULTS_DIR" \
            -type f \
            -name 'run-metadata.json' \
            -print -quit)

        if [[ -n "$metadata" ]]; then
            latest_dir="$RESULTS_DIR"
            latest_attempt=$(jq -er '.runAttempt' "$metadata")
        fi
    fi

    if [[ -z "$latest_dir" ]]; then
        echo "Missing results for shard $shard"
        exit 1
    fi

    metadata=$(find "$latest_dir" \
        -name 'run-metadata.json' \
        -type f \
        -print -quit)

    if [[ -z "$metadata" ]]; then
        echo "Missing metadata for shard $shard"
        exit 1
    fi

    jq -e \
        --argjson index "$shard" \
        --argjson count "$SHARD_COUNT" \
        --arg runId "$GITHUB_RUN_ID" \
        '.shardIndex == $index
         and .shardCount == $count
         and .runId == $runId' \
        "$metadata" > /dev/null

    count=$(find "$latest_dir" \
        -type f \
        -name '*-result.json' | wc -l)

    echo "Shard $shard/$SHARD_COUNT: $count results (attempt $latest_attempt)"

    total=$((total + count))

    printf '%s\n' "$latest_dir" >> "$MANIFEST"
done

echo "Total Allure test results: $total"

if (( total == 0 )); then
    echo "ERROR: No test results produced across all shards."
    exit 1
fi

echo "Shard validation successful."
