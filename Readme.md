# Minimal Java app & OpenTelemetry Collector integration DEMO

```mermaid
graph LR

    app1[java_app_1
    
        HTTP: 8080]

    app2[java_app_2
        
        HTTP: 8081]

    otel_collector_1["otel_collector_1

                     HTTP: 4318
                     gRPC: 4317"]

    otel_collector_2["otel_collector_2

                     HTTP: 4318
                     gRPC: 4317"]

    file_log[otel_logs.json]

    file_metric[otel_metrics.json]

    file_trace[otel_traces.json]

    app1 -->|HTTP POST| app2
    app1 -->|OTLP HTTP| otel_collector_1
    app2 -->|OTLP HTTP| otel_collector_1

    otel_collector_1 -->|forwards everything| otel_collector_2

    otel_collector_2 --> file_log

    otel_collector_2 --> file_metric

    otel_collector_2 --> file_trace
```

## Setup

1. Download `otelcol-contrib` binary from:

   https://github.com/open-telemetry/opentelemetry-collector-releases/releases

2. Check variables inside `run-all.sh`.

## Script files

Scripts are `shell`, so it works on:

- `MacOS`
- `Windows` only via `git-bash`

## manually requests

Send `GET` request to `http://localhost:8080/send_Otel_Log_Via_Library`

All other controllers are here:

[\java_app_1\src\main\java\com\example\app1\HttpController.java](.\java_app_1\src\main\java\com\example\app1\HttpController.java)
