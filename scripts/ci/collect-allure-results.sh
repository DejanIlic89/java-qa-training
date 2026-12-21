#!/usr/bin/env bash

set -euo pipefail
shopt -s nullglob

MANIFEST="${1:?Missing manifest path}"
OUTPUT_DIR="${2:?Missing output directory}"

mkdir -p "$OUTPUT_DIR"

if [[ -n "$(find "$OUTPUT_DIR" -mindepth 1 -print -quit)" ]]; then
    echo "Output directory must be empty: $OUTPUT_DIR"
    exit 1
fi

while IFS= read -r shard_dir; do

    allure_dir=$(find "$shard_dir" \
        -type d \
        -name 'allure-results' \
        -print -quit)

    if [[ -z "$allure_dir" ]]; then
        echo "No Allure results in: $shard_dir"
        continue
    fi

    echo "Collecting results from: $allure_dir"

    for source in "$allure_dir"/*; do

        [[ -f "$source" ]] || continue

        filename=$(basename "$source")

        case "$filename" in
            *-result.json|*-container.json|*-attachment*)

                destination="$OUTPUT_DIR/$filename"

                if [[ -e "$destination" ]]; then
                    echo "Duplicate Allure filename: $filename"
                    exit 1
                fi

                cp -- "$source" "$destination"
                ;;
        esac
    done

done < "$MANIFEST"

total=$(find "$OUTPUT_DIR" \
    -type f \
    -name '*-result.json' | wc -l)

if (( total == 0 )); then
    echo "No Allure results collected."
    exit 1
fi

echo "Collected $total Allure test results."

RUN_URL="$GITHUB_SERVER_URL/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"

jq -n \
    --argjson buildOrder "$GITHUB_RUN_NUMBER" \
    --arg buildName "Run #$GITHUB_RUN_NUMBER - Attempt $GITHUB_RUN_ATTEMPT" \
    --arg buildUrl "$RUN_URL" \
    --arg reportName "${TEST_TYPE:-API} Automation - $SUITE" \
    '{
        name: "GitHub Actions",
        type: "github",
        buildOrder: $buildOrder,
        buildName: $buildName,
        buildUrl: $buildUrl,
        reportName: $reportName
    }' > "$OUTPUT_DIR/executor.json"

printf '%s\n' \
    "Test.Environment=$TEST_ENV" \
    "Test.Suite=$SUITE" \
    "Test.Type=${TEST_TYPE:-API}" \
    "Test.Retries=$TEST_RETRIES" \
    "Shard.Count=$SHARD_COUNT" \
    "Workers.Per.Runner=$WORKERS" \
    "Git.Commit=$GITHUB_SHA" \
    "GitHub.Run.Id=$GITHUB_RUN_ID" \
    "GitHub.Run.Attempt=$GITHUB_RUN_ATTEMPT" \
    > "$OUTPUT_DIR/environment.properties"

echo "Allure result collection completed."
