package com.restaurant.util;

import java.time.LocalTime;

public final class DateTimeConstants {
    public static final int SLOT_DURATION_MINUTES = 120;

    public static final LocalTime DEFAULT_OPENING_TIME = LocalTime.of(11, 30);

    public static final LocalTime DEFAULT_CLOSING_TIME = LocalTime.of(22, 30);

    private DateTimeConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
}