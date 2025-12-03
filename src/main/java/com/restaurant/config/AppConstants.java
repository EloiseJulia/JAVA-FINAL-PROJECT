package com.restaurant.config;

public final class AppConstants {
    
    private AppConstants() {}
    
    // 业务规则
    public static final int MIN_PARTY_SIZE = 1;
    public static final int MAX_PARTY_SIZE = 20;
    public static final int DEFAULT_TIME_SLOT_DURATION = 60;
    public static final int MAX_ADVANCE_BOOKING_DAYS = 90;
    
    // 时间格式
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String TIME_FORMAT = "HH:mm";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
}