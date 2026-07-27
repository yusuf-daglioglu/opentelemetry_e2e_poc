package com.example.app1;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.io.PrintWriter;
import java.io.StringWriter;

@Service
public class OtelSignalManually {

    private final HttpClient client = HttpClient.newHttpClient();
    private final Random random = new Random();
    private final String OTEL_SDK_VERSION = "1.37.0";

    public void sendLog(String message) throws Exception {

        long now = System.currentTimeMillis() * 1_000_000L;

        String body = String.format("""
                {
                  "resourceLogs": [
                    {
                      "resource": {
                        "attributes": [
                          { "key": "service.name", "value": { "stringValue": "java_app_1" } },
                          { "key": "telemetry.sdk.language", "value": { "stringValue": "java" } },
                          { "key": "telemetry.sdk.name", "value": { "stringValue": "opentelemetry" } },
                          { "key": "telemetry.sdk.version", "value": { "stringValue": "%s" } }
                        ]
                      },
                      "scopeLogs": [
                        {
                          "scope": { "name": "app_1_library_log_scope" },
                          "logRecords": [
                            {
                              "timeUnixNano": "%s",
                              "severityNumber": 9,
                              "severityText": "INFO",
                              "body": { "stringValue": "%s" }
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """,
                OTEL_SDK_VERSION,
                now,
                message);

        post(CommonUtils.COLLECTOR_ENDPOINT_FOR_LOGS, body);
    }

    public void sendLog_with_exception(String message, Throwable throwable) throws Exception {

        long now = System.currentTimeMillis() * 1_000_000L;
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String stackTrace = escapeJson(sw.toString());

        String body = String.format("""
                {
                  "resourceLogs": [
                    {
                      "resource": {
                        "attributes": [
                          { "key": "service.name", "value": { "stringValue": "java_app_1" } },
                          { "key": "telemetry.sdk.language", "value": { "stringValue": "java" } },
                          { "key": "telemetry.sdk.name", "value": { "stringValue": "opentelemetry" } },
                          { "key": "telemetry.sdk.version", "value": { "stringValue": "%s" } }
                        ]
                      },
                      "scopeLogs": [
                        {
                          "scope": { "name": "app_1_library_log_exception_scope" },
                          "logRecords": [
                            {
                              "timeUnixNano": "%s",
                              "severityNumber": 17,
                              "severityText": "ERROR",
                              "body": { "stringValue": "%s" },
                              "attributes": [
                                { "key": "exception.type", "value": { "stringValue": "%s" } },
                                { "key": "exception.message", "value": { "stringValue": "%s" } },
                                { "key": "exception.stacktrace", "value": { "stringValue": "%s" } }
                              ]
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """,
                OTEL_SDK_VERSION,
                now,
                message,
                throwable.getClass().getName(),
                throwable.getMessage() != null ? throwable.getMessage() : "",
                stackTrace);

        post(CommonUtils.COLLECTOR_ENDPOINT_FOR_LOGS, body);
    }

    public void sendMetric(String name, long value) throws Exception {

        long now = System.currentTimeMillis() * 1_000_000L;

        String body = String.format("""
                {
                  "resourceMetrics": [
                    {
                      "resource": {
                        "attributes": [
                          { "key": "service.name", "value": { "stringValue": "java_app_1" } },
                          { "key": "telemetry.sdk.language", "value": { "stringValue": "java" } },
                          { "key": "telemetry.sdk.name", "value": { "stringValue": "opentelemetry" } },
                          { "key": "telemetry.sdk.version", "value": { "stringValue": "%s" } }
                        ]
                      },
                      "scopeMetrics": [
                        {
                          "scope": { "name": "app_1_library_metric_scope" },
                          "metrics": [
                            {
                              "name": "%s",
                              "description": "app_1_library_metric_description",
                              "sum": {
                                "dataPoints": [
                                  {
                                    "startTimeUnixNano": "%s",
                                    "timeUnixNano": "%s",
                                    "asInt": "%d"
                                  }
                                ],
                                "aggregationTemporality": 2,
                                "isMonotonic": true
                              }
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """,
                OTEL_SDK_VERSION,
                name,
                now,
                now,
                value);

        post(CommonUtils.COLLECTOR_ENDPOINT_FOR_METRICS, body);
    }

    public void sendSpan(String name) throws Exception {

        long now = System.currentTimeMillis() * 1_000_000L;
        String traceId = randomHex(16);
        String spanId = randomHex(8);

        String body = String.format("""
                {
                  "resourceSpans": [
                    {
                      "resource": {
                        "attributes": [
                          { "key": "service.name", "value": { "stringValue": "java_app_1" } },
                          { "key": "telemetry.sdk.language", "value": { "stringValue": "java" } },
                          { "key": "telemetry.sdk.name", "value": { "stringValue": "opentelemetry" } },
                          { "key": "telemetry.sdk.version", "value": { "stringValue": "%s" } }
                        ]
                      },
                      "scopeSpans": [
                        {
                          "scope": { "name": "app_1_library_trace_scope" },
                          "spans": [
                            {
                              "traceId": "%s",
                              "spanId": "%s",
                              "name": "%s",
                              "kind": 1,
                              "startTimeUnixNano": "%s",
                              "endTimeUnixNano": "%s",
                              "attributes": [
                                {
                                  "key": "attribute_key_for_span_of_app_1",
                                  "value": { "stringValue": "app_1_library_trace_attribute_value%s" }
                                }
                              ]
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
                """,
                OTEL_SDK_VERSION,
                traceId,
                spanId,
                name,
                now,
                now + 1000,
                CommonUtils.customCurrentTime());

        post(CommonUtils.COLLECTOR_ENDPOINT_FOR_TRACES, body);
    }

    private String randomHex(int bytes) {
        byte[] data = new byte[bytes];
        random.nextBytes(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    private void post(String url, String body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("Response status of otel-collector-1: " + resp.statusCode());
        System.out.println("Response headers of otel-collector-1:");
        resp.headers().map().forEach((k, v) -> System.out.println("  " + k + ": " + String.join(", ", v)));
        System.out.println("Response body of otel-collector-1: " + resp.body());
    }
}