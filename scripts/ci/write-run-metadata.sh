#!/usr/bin/env bash

set -euo pipefail

METADATA_DIR="target/ci"
ALLURE_DIR="target/allure-results"
METADATA_FILE="$METADATA_DIR/run-metadata.json"
TEST_TYPE="${TEST_TYPE:-API}"

mkdir -p "$METADATA_DIR"

RUN_URL="$GITHUB_SERVER_URL/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"

jq -n \
    --arg repository "$GITHUB_REPOSITORY" \
    --arg runId "$GITHUB_RUN_ID" \
    --argjson runNumber "$GITHUB_RUN_NUMBER" \
    --argjson runAttempt "$GITHUB_RUN_ATTEMPT" \
    --argjson shardIndex "$SHARD_INDEX" \
    --argjson shardCount "$SHARD_COUNT" \
    --argjson retries "$TEST_RETRIES" \
    --arg workflow "$GITHUB_WORKFLOW" \
    --arg event "$GITHUB_EVENT_NAME" \
    --arg branch "${GITHUB_HEAD_REF:-$GITHUB_REF_NAME}" \
    --arg commit "$GITHUB_SHA" \
    --arg suite "$SUITE" \
    --arg testType "$TEST_TYPE" \
    --argjson workers "$WORKERS" \
    --arg environment "$TEST_ENV" \
    --arg outcome "$MAVEN_OUTCOME" \
    --arg runUrl "$RUN_URL" \
    --arg generatedAt "$(date -u +'%Y-%m-%dT%H:%M:%SZ')" \
    '{
        schemaVersion: 1,
        repository: $repository,
        testType: $testType,
        shardIndex: $shardIndex,
        shardCount: $shardCount,
        runId: $runId,
        runNumber: $runNumber,
        runAttempt: $runAttempt,
        workflow: $workflow,
        event: $event,
        branch: $branch,
        commit: $commit,
        suite: $suite,
        workers: $workers,
        environment: $environment,
        retries: $retries,
        mavenOutcome: $outcome,
        runUrl: $runUrl,
        generatedAt: $generatedAt
    }' > "$METADATA_FILE"

if [[ -d "$ALLURE_DIR" ]]; then
    jq '{
        name: "GitHub Actions",
        type: "github",
        buildOrder: .runNumber,
        buildName: "Run #\(.runNumber) - Attempt \(.runAttempt) - Shard \(.shardIndex)/\(.shardCount)",
        buildUrl: .runUrl,
        reportName: "\(.testType) Automation - \(.suite)"
    }' "$METADATA_FILE" > "$ALLURE_DIR/executor.json"
fi

echo "$TEST_TYPE CI run metadata generated successfully."
