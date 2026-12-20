#!/usr/bin/env bash

set -euo pipefail

WORKERS="${1:?Missing worker count}"
SUITE="${2:?Missing test suite}"
SHARD_INDEX="${3:-1}"
SHARD_COUNT="${4:-1}"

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

args=(
    -B
    -ntp
    clean
    verify
    "-Dapi.reporting.full=false"
    "-Dshard.index=$SHARD_INDEX"
    "-Dshard.count=$SHARD_COUNT"
)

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

case "$SUITE" in
    full)
        ;;
    regression)
        args+=("-Dgroups=api")
        ;;
    smoke)
        args+=("-Dgroups=api & smoke")
        ;;
    books)
        args+=("-Dgroups=api & books")
        ;;
    invoices)
        args+=("-Dgroups=api & invoices")
        ;;
    framework)
        args+=("-Dgroups=framework")
        ;;
    *)
        echo "Unsupported suite: $SUITE"
        exit 1
        ;;
esac

echo "Suite: $SUITE"
echo "Workers: $WORKERS"
echo "Shard: $SHARD_INDEX/$SHARD_COUNT"

exec bash ./mvnw "${args[@]}"
