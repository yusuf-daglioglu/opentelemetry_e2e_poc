package com.example.app1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HttpController {

    private final OtelSignalViaLibrary otelSignalViaLibrary;
    private final OtelSignalManually otelSignalManually;

    public HttpController(OtelSignalViaLibrary otelSignalViaLibrary, OtelSignalManually otelSignalManually) {
        this.otelSignalViaLibrary = otelSignalViaLibrary;
        this.otelSignalManually = otelSignalManually;
    }

    @GetMapping("/send_Otel_Metric_Manually")
    public String sendOtelMetricManually() throws Exception {
        String text = "send_Otel_Metric_Manually_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalManually.sendMetric("send_Otel_Metric_Manually from app 1", 12345);
        return text;
    }

    @GetMapping("/send_Otel_Metric_Via_Library")
    public String sendOtelMetricViaLibrary() {
        String text = "send_Otel_Metric_Via_Library_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalViaLibrary.sendMetric("send_Otel_Metric_Via_Library from app 1", 12345);
        return text;
    }

    @GetMapping("/send_Otel_Log_Manually")
    public String sendOtelLogManually() throws Exception {
        String text = "send_Otel_Log_Manually_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalManually.sendLog(text);
        return text;
    }

    @GetMapping("/send_Otel_Exception_Log_Manually")
    public String sendOtelExceptionLogManually() throws Exception {
        String text = "send_Otel_Exception_Log_Manually_from_app_1" + CommonUtils.customCurrentTime();
        try {
            int result = 1 / 0;
            return String.valueOf(result);
        } catch (Exception e) {
            otelSignalManually.sendLog_with_exception(text, e);
            return text;
        }
    }

    @GetMapping("/send_Otel_Log_Via_Library")
    public String sendOtelLogViaLibrary() {
        String text = "send_Otel_Log_Via_Library_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalViaLibrary.sendLog(text);
        return text;
    }

    @GetMapping("/send_Otel_Exception_Log_Via_Library")
    public String sendOtelExceptionLogViaLibrary() {
        String text = "send_Otel_Exception_Log_Via_Library_from_app_1" + CommonUtils.customCurrentTime();
        try {
            int result = 1 / 0;
            return String.valueOf(result);
        } catch (Exception e) {
            otelSignalViaLibrary.sendLogWithException(text, e);
            return text;
        }
    }

    @GetMapping("/send_Otel_Span_Via_Library")
    public String sendOtelSpanViaLibrary() {
        String text = "send_Otel_Span_Via_Library_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalViaLibrary.sendSpan(text);
        return text;
    }

    @GetMapping("/send_Otel_Span_Manually")
    public String sendOtelSpanManually() throws Exception {
        String text = "send_Otel_Span_Manually_from_app_1" + CommonUtils.customCurrentTime();
        otelSignalManually.sendSpan(text);
        return text;
    }
}