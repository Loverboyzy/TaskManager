package com.taskmanager.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 */
public class DateUtil {

    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String TIME_PATTERN = "HH:mm:ss";

    /**
     * 格式化日期时间
     */
    public static String formatDateTime(Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(DATETIME_PATTERN).format(date);
    }

    /**
     * 格式化日期
     */
    public static String formatDate(Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(DATE_PATTERN).format(date);
    }

    /**
     * 解析日期时间字符串
     */
    public static Date parseDateTime(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        return new SimpleDateFormat(DATETIME_PATTERN).parse(dateStr);
    }

    /**
     * 解析日期字符串
     */
    public static Date parseDate(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        return new SimpleDateFormat(DATE_PATTERN).parse(dateStr);
    }

    /**
     * 判断日期是否已过期
     */
    public static boolean isExpired(Date deadline) {
        if (deadline == null) return false;
        return deadline.before(new Date());
    }

    /**
     * 判断日期是否即将到期（3天内）
     */
    public static boolean isApproaching(Date deadline) {
        if (deadline == null) return false;
        long diff = deadline.getTime() - System.currentTimeMillis();
        long threeDays = 3 * 24 * 60 * 60 * 1000L;
        return diff > 0 && diff <= threeDays;
    }
}
