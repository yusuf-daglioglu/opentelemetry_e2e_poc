#!/bin/bash

# script will exit on first error.
set -e

# print all commands before executing them.
# set -x

###########################
###########################
###########################
# THIS BLOCK DEPENDS ON YOUR LOCAL ENVIRONMENT
###########################
###########################
###########################
export JAVA_HOME=""
MAVEN_HOME=""
OTEL="otelcol-contrib.exe"
###########################
###########################
###########################

ROOT="$(cd "$(dirname "$0")" && pwd)"
export PATH="$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH"

"$ROOT/kill-all.sh"

rm -f -r "$ROOT/otel_collector_2_exported_data"
rm -f -r "$ROOT/java_app_1/target"
rm -f -r "$ROOT/java_app_2/target"
rm -f -r "$ROOT/logs"
mkdir -p "$ROOT/logs"
mkdir -p "$ROOT/otel_collector_2_exported_data"
LOG2="$ROOT/logs/app2.log"
LOG1="$ROOT/logs/app1.log"

echo "Starting OpenTelemetry Collector 2..."

nohup "$OTEL" --config "$ROOT/otel_collector_2/config.yaml" > "$ROOT/logs/collector2.log" 2>&1 &

echo "Starting OpenTelemetry Collector 1..."

nohup "$OTEL" --config "$ROOT/otel_collector_1/config.yaml" > "$ROOT/logs/collector1.log" 2>&1 &

echo "Starting Java App 2..."

nohup bash -c "cd \"$ROOT\" && mvn -f \"$ROOT/java_app_2/pom.xml\" spring-boot:run > \"$LOG2\" 2>&1" &

echo "Starting Java App 1..."

nohup bash -c "cd \"$ROOT\" && mvn -f \"$ROOT/java_app_1/pom.xml\" spring-boot:run > \"$LOG1\" 2>&1" &

echo "All services started"
