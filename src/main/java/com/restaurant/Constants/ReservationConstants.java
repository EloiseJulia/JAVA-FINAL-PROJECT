package com.restaurant.constants;

public class ReservationConstants {

    public static final int RESERVATION_SLOT_DURATION_MINUTES = 120;
    public static final int MAX_ADVANCE_BOOKING_DAYS = 30;
    public static final int MIN_ADVANCE_BOOKING_HOURS = 2;

    public static final int MIN_GUESTS_PER_RESERVATION = 1;
    public static final int MAX_GUESTS_PER_RESERVATION = 20;
    public static final int MAX_GUESTS_PER_TABLE = 10;

    public static final int CANCELLATION_DEADLINE_HOURS = 24;
    public static final int MAX_RESERVATIONS_PER_DAY = 3;

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm";

    public static final String DOUBLE_BOOKING_MSG = "该时间段已被预订";
    public static final String CAPACITY_EXCEEDED_MSG = "用餐人数超过桌子容量";
    public static final String OUTSIDE_HOURS_MSG = "不在营业时间内";
    public static final String PAST_RESERVATION_MSG = "不能预订过去的时间";
    public static final String INVALID_CANCELLATION_MSG = "不能取消已完成或已取消的预订";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public static final int DEFAULT_TABLE_CAPACITY = 4;
    public static final String DEFAULT_RESTAURANT_PHONE = "000-00000000";
    public static final LocalTime DEFAULT_OPENING_TIME = LocalTime.of(11, 0);
    public static final LocalTime DEFAULT_CLOSING_TIME = LocalTime.of(22, 0);

    public static final int PHONE_NUMBER_MIN_LENGTH = 10;
    public static final int PHONE_NUMBER_MAX_LENGTH = 15;
    public static final int CUSTOMER_NAME_MAX_LENGTH = 50;
    public static final int RESTAURANT_NAME_MAX_LENGTH = 100;
    public static final int ADDRESS_MAX_LENGTH = 200;

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "id";

    public static final int MAX_API_CALLS_PER_MINUTE = 60;
    public static final int RESERVATION_TIMEOUT_MINUTES = 15;

    public static final String[] TABLE_PREFIXES = { "A", "B", "C", "D", "V" };
    public static final String VIP_TABLE_PREFIX = "V";

    public static final int TIME_SLOT_INTERVAL_MINUTES = 30;
    public static final int FIRST_TIME_SLOT_HOUR = 11;
    public static final int LAST_TIME_SLOT_HOUR = 21;

    private ReservationConstants() {
    }
}