package com.example.app1;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class CommonUtils {

    public static final String COLLECTOR_ENDPOINT_FOR_LOGS = "http://localhost:4318/v1/logs";
    public static final String COLLECTOR_ENDPOINT_FOR_METRICS = "http://localhost:4318/v1/metrics";
    public static final String COLLECTOR_ENDPOINT_FOR_TRACES = "http://localhost:4318/v1/traces";

    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSS'Z'");

    public static String customCurrentTime() {

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return now.format(timeFormatter);
    }
}