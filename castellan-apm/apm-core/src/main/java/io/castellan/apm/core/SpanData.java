package io.castellan.apm.core;

import java.util.Map;

/**
 * The immutable, exported shape of a finished {@link Span} — what {@link Span#snapshot()} produces,
 * what a {@link io.castellan.apm.core.export.SpanExporter} batches and ships, and the wire format
 * {@code apm-collector} deserializes ({@code apm-collector} depends on {@code apm-core}, so it uses
 * this record directly rather than duplicating an equivalent DTO). Kept separate from {@link Span}
 * deliberately: {@code Span} is a mutable, thread-affine, in-flight object mutated by injected
 * bytecode over the lifetime of one instrumented method call; nothing about that belongs in what
 * gets serialized to JSON and handed to a different process.
 *
 * <p>{@code durationNanos} is computed from {@link System#nanoTime()} deltas (monotonic, immune to
 * wall-clock adjustments) — never from {@code endEpochMillis - startEpochMillis}, which is
 * millisecond-resolution and, on a machine whose clock is corrected mid-span (NTP slew, VM
 * migration), can even go negative. {@code startEpochMillis}/{@code endEpochMillis} exist purely
 * for human-readable absolute timestamps in the collector UI/API, not for measuring elapsed time.
 */
public record SpanData(
        String traceId,
        String spanId,
        String parentSpanId,
        String name,
        SpanKind kind,
        SpanStatus status,
        String errorMessage,
        String errorStackTrace,
        long startEpochMillis,
        long endEpochMillis,
        long durationNanos,
        Map<String, String> attributes) {

    public SpanData {
        requireText(traceId, "traceId", 128);
        requireText(spanId, "spanId", 128);
        if (parentSpanId != null) {
            requireText(parentSpanId, "parentSpanId", 128);
        }
        requireText(name, "name", 256);
        if (kind == null || status == null) {
            throw new IllegalArgumentException("span kind and status are required");
        }
        if (durationNanos < 0 || endEpochMillis < startEpochMillis) {
            throw new IllegalArgumentException("span duration and timestamps are invalid");
        }
        // Accept only a qualified exception class name from remote ingestion, never an arbitrary
        // message. Stack traces are omitted because they can contain personal or secret data.
        if (errorMessage != null && !errorMessage.matches("[A-Za-z_$][A-Za-z0-9_.$]{0,254}")) {
            errorMessage = null;
        }
        errorStackTrace = null;
        if (attributes == null || attributes.size() > 100) {
            throw new IllegalArgumentException("a span may contain at most 100 attributes");
        }
        attributes.forEach((key, value) -> {
            requireText(key, "attribute key", 128);
            requireText(value, "attribute value", 2_048);
        });
        attributes = Map.copyOf(attributes);
    }

    private static void requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(field + " must contain 1-" + maxLength + " characters");
        }
    }
}
