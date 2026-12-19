#!/usr/bin/env bash

set -euo pipefail

WORKERS="${1:?Missing worker count}"
SUITE="${2:?Missing test suite}"

args=(
    -B
    -ntp
    clean
    verify
    "-Dapi.reporting.full=false"
)

case "$WORKERS" in
    1)
        echo "Running tests sequentially"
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
        echo "Unsupported test suite: $SUITE"
        exit 1
        ;;
esac

echo "Test suite: $SUITE"
echo "Workers: $WORKERS"

exec bash ./mvnw "${args[@]}"
