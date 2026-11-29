#!/usr/bin/env bash
# Start the infrastructure with Compose, then every service from its jar, and report which
# ones start. Prints the start-up error of each service that doesn't.
#
#   bash .github/scripts/smoke.sh     (from the repository; needs Docker, Java 21, Maven)
set -uo pipefail
cd "$(dirname "$0")/../.." || exit 1

logs=$(mktemp -d)
pids=()
# shellcheck disable=SC2329 # run by the EXIT trap below
finish() {
    for pid in "${pids[@]+"${pids[@]}"}"; do kill "$pid" 2>/dev/null; done
    docker compose down -v >/dev/null 2>&1 || true
}
trap finish EXIT

# Ten JVMs share one machine with the databases: keep each one small.
export JAVA_TOOL_OPTIONS="-Xmx320m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"

mvn -B -ntp -q -DskipTests package || exit 1
if ! docker compose up -d --wait postgres mongodb redis elasticsearch zookeeper kafka; then
    docker compose ps -a
    docker compose logs --tail 40
    exit 1
fi

start() {
    java -jar "$1/target/$1-1.0.0-SNAPSHOT.jar" > "$logs/$1.log" 2>&1 &
    pids+=($!)
}

# await <service>: wait until it has started, failed, or exited.
await() {
    local log="$logs/$1.log"
    for _ in $(seq 1 150); do
        if grep -qE 'Started [A-Za-z]+ in [0-9.]+ seconds' "$log"; then
            echo "ok   $1"
            return 0
        fi
        grep -q 'APPLICATION FAILED TO START' "$log" && break
        sleep 2
    done
    echo "FAIL $1"
    if grep -q 'APPLICATION FAILED TO START' "$log"; then
        grep -A14 'APPLICATION FAILED TO START' "$log" | sed 's/^/     /'
    else
        grep -m6 -E '^Caused by|Exception:' "$log" | cut -c1-300 | sed 's/^/     /'
    fi
    return 1
}

start nexus-registry
start nexus-config
await nexus-registry || exit 1
await nexus-config || exit 1

services="nexus-auth nexus-journal nexus-crm nexus-ai nexus-iot nexus-notify nexus-analytics nexus-gateway"
for s in $services; do start "$s"; done
failed=0
for s in $services; do await "$s" || failed=1; done
[ "$failed" = 0 ] || exit 1

# One write and read through a service, to check its schema and caches work, not just start-up.
reading='{"deviceId":"smoke-1","location":"lab","type":"TEMPERATURE","value":21.5,"unit":"C","recordedAt":"2026-01-01T00:00:00Z"}'
if curl -fsS -H 'Content-Type: application/json' -d "$reading" http://localhost:8085/api/iot/readings >/dev/null &&
    curl -fsS http://localhost:8085/api/iot/readings/smoke-1/latest | grep -q '"deviceId":"smoke-1"'; then
    echo "ok   nexus-iot stored and returned a reading"
else
    echo "FAIL nexus-iot could not store and return a reading"
    grep -m6 -E 'ERROR|Exception' "$logs/nexus-iot.log" | cut -c1-300 | sed 's/^/     /'
    exit 1
fi
