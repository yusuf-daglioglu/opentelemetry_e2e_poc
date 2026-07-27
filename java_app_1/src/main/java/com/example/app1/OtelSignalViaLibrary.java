package com.example.app1;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.logs.Logger;
import io.opentelemetry.api.logs.Severity;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.logs.OtlpHttpLogRecordExporter;
import io.opentelemetry.exporter.otlp.http.metrics.OtlpHttpMetricExporter;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.logs.SdkLoggerProvider;
import io.opentelemetry.sdk.logs.export.SimpleLogRecordProcessor;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
public class OtelSignalViaLibrary {

    private OpenTelemetry openTelemetry;
    private SdkLoggerProvider loggerProvider;
    private SdkMeterProvider meterProvider;
    private SdkTracerProvider tracerProvider;
    private Meter meter;

    @PostConstruct
    public void init() {

        Resource resource = Resource.getDefault()
                .toBuilder()
                .put(AttributeKey.stringKey("service.name"), "java_app_1")
                .build();

        loggerProvider = SdkLoggerProvider.builder()
                .setResource(resource)
                .addLogRecordProcessor(
                        SimpleLogRecordProcessor.create(
                                OtlpHttpLogRecordExporter.builder()
                                        .setEndpoint(CommonUtils.COLLECTOR_ENDPOINT_FOR_LOGS)
                                        .build()))
                .build();

        meterProvider = SdkMeterProvider.builder()
                .setResource(resource)
                .registerMetricReader(
                        PeriodicMetricReader.builder(
                                OtlpHttpMetricExporter.builder()
                                        .setEndpoint(CommonUtils.COLLECTOR_ENDPOINT_FOR_METRICS)
                                        .build())
                                .setInterval(Duration.ofSeconds(1))
                                .build())
                .build();

        tracerProvider = SdkTracerProvider.builder()
                .setResource(resource)
                .addSpanProcessor(
                        SimpleSpanProcessor.create(
                                OtlpHttpSpanExporter.builder()
                                        .setEndpoint(CommonUtils.COLLECTOR_ENDPOINT_FOR_TRACES)
                                        .build()))
                .build();

        openTelemetry = OpenTelemetrySdk.builder()
                .setLoggerProvider(loggerProvider)
                .setMeterProvider(meterProvider)
                .setTracerProvider(tracerProvider)
                .buildAndRegisterGlobal();

        meter = openTelemetry
                .getMeterProvider()
                .get("app_1_library_metric_scope");
    }

    public void sendLog(String message) {

        Logger logger = openTelemetry
                .getLogsBridge()
                .get("app_1_library_log_scope");

        logger.logRecordBuilder()
                .setBody(message)
                .setSeverity(Severity.INFO)
                .emit();
    }

    public void sendLogWithException(String message, Throwable throwable) {

        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();

        Logger logger = openTelemetry
                .getLogsBridge()
                .get("app_1_library_log_exception_scope");

        logger.logRecordBuilder()

                // OTEL standart attributes for exceptions:
                // https://opentelemetry.io/docs/specs/semconv/registry/attributes/exception/
                .setBody(message)
                .setSeverity(Severity.ERROR)
                .setAttribute(
                        AttributeKey.stringKey("exception.type"),
                        throwable.getClass().getName())
                .setAttribute(
                        AttributeKey.stringKey("exception.message"),
                        throwable.getMessage() != null ? throwable.getMessage() : "")
                .setAttribute(
                        AttributeKey.stringKey("exception.stacktrace"),
                        stackTrace)
                .emit();
    }

    public void sendMetric(String name, long value) {

        meter.counterBuilder(name)
                .setDescription("app_1_library_metric_description")
                .build()
                .add(value);

        meterProvider.forceFlush().join(1, TimeUnit.SECONDS);
    }

    public void sendSpan(String name) {

        Tracer tracer = openTelemetry.getTracer("app_1_library_trace_scope");

        Span span = tracer.spanBuilder(name).startSpan();

        span.setAttribute(
                "app_1_library_trace_attribute_key",
                "app_1_library_trace_attribute_value"
                        + CommonUtils.customCurrentTime());

        span.end();
    }

    @PreDestroy
    public void shutdown() {

        loggerProvider.shutdown();
        meterProvider.shutdown();
        tracerProvider.shutdown();
    }
}