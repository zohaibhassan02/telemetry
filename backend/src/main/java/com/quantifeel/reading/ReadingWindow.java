package com.quantifeel.reading;

import java.time.Duration;

/**
 * Selectable look-back windows for time-series queries. The query-string code
 * ("24h", "7d", "30d") the frontend sends maps to a fixed {@link Duration}
 * counted back from "now". Keeping the set closed (rather than free-form
 * from/to params) keeps the dashboard's chart toggles and the backend in lockstep.
 */
public enum ReadingWindow {
    DAY("24h", Duration.ofHours(24)),
    WEEK("7d", Duration.ofDays(7)),
    MONTH("30d", Duration.ofDays(30));

    private final String code;
    private final Duration duration;

    ReadingWindow(String code, Duration duration) {
        this.code = code;
        this.duration = duration;
    }

    public Duration duration() {
        return duration;
    }

    /** Resolves a query-string code to a window, or throws for an unknown value (-> HTTP 400). */
    public static ReadingWindow fromCode(String code) {
        for (ReadingWindow window : values()) {
            if (window.code.equalsIgnoreCase(code)) {
                return window;
            }
        }
        throw new IllegalArgumentException(
                "Unknown window '" + code + "' (expected one of: 24h, 7d, 30d)");
    }
}
