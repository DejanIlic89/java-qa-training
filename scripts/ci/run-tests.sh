#!/usr/bin/env bash

set -euo pipefail

WORKERS="${1:?Missing worker count}"
SUITE="${2:?Missing test suite}"
SHARD_INDEX="${3:-1}"
SHARD_COUNT="${4:-1}"
RETRIES="${5:-0}"
TEST_TYPE="${TEST_TYPE:-API}"

case "$SHARD_COUNT" in
    1|2|4|8) ;;
    *)
        echo "Unsupported shard count: $SHARD_COUNT"
        exit 1
        ;;
esac

if [[ ! "$SHARD_INDEX" =~ ^[1-9][0-9]*$ ]] ||
   (( SHARD_INDEX > SHARD_COUNT )); then
    echo "Invalid shard: $SHARD_INDEX/$SHARD_COUNT"
    exit 1
fi

case "$RETRIES" in
    0|1|2) ;;
    *)
        echo "Unsupported retry count: $RETRIES"
        exit 1
        ;;
esac

args=(
    -B
    -ntp
    clean
    verify
    "-Dapi.reporting.full=false"
    "-Dshard.index=$SHARD_INDEX"
    "-Dshard.count=$SHARD_COUNT"
    "-Dsurefire.rerunFailingTestsCount=$RETRIES"
)

if (( RETRIES > 0 )); then
    args+=("-Dsurefire.failOnFlakeCount=1")
fi

if (( SHARD_COUNT > 1 )); then
    args+=("-DfailIfNoTests=false")
fi

case "$WORKERS" in
    1)
        echo "Running sequentially"
        ;;
    2|4|8)
        args+=(-Pparallel "-Dworkers=$WORKERS")
        ;;
    *)
        echo "Unsupported worker count: $WORKERS"
        exit 1
        ;;
esac

case "$TEST_TYPE:$SUITE" in
    API:full)
        groups="(api | framework) & !ui"
        ;;
    API:regression)
        groups="api & !ui"
        ;;
    API:smoke)
        groups="api & smoke & !ui"
        ;;
    API:books)
        groups="api & books & !ui"
        ;;
    API:invoices)
        groups="api & invoices & !ui"
        ;;
    API:framework)
        groups="framework & !ui"
        ;;
    UI:full)
        groups="ui"
        ;;
    UI:books)
        groups="ui & books"
        ;;
    *)
        echo "Unsupported test type/suite: $TEST_TYPE/$SUITE"
        exit 1
        ;;
esac

args+=("-Dgroups=$groups")

echo "Test type: $TEST_TYPE"
echo "Groups: $groups"
echo "Suite: $SUITE"
echo "Workers: $WORKERS"
echo "Shard: $SHARD_INDEX/$SHARD_COUNT"
echo "Retries: $RETRIES"

exec bash ./mvnw "${args[@]}"
