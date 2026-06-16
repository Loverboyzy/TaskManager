package com.taskmanager.util;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 简单的日志工具类
 * 用于替换e.printStackTrace()，避免在生产环境暴露敏感信息
 */
public class LogUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-DD HH:mm:ss");
    private static final boolean DEBUG_MODE = false; // 生产环境设置为false

    /**
     * 记录错误日志
     */
    public static void error(String message, Throwable e) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.err.println("[ERROR] " + timestamp + " - " + message);

        if (e != null) {
            if (DEBUG_MODE) {
                // 开发环境打印完整堆栈
                e.printStackTrace();
            } else {
                // 生产环境只打印错误类型和消息
                System.err.println("Exception: " + e.getClass().getName() + " - " + e.getMessage());
            }
        }
    }

    /**
     * 记录错误日志（带类名和方法名）
     */
    public static void error(Class<?> clazz, String method, String message, Throwable e) {
        String location = clazz.getSimpleName() + "." + method;
        error("[" + location + "] " + message, e);
    }

    /**
     * 记录警告日志
     */
    public static void warn(String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.println("[WARN] " + timestamp + " - " + message);
    }

    /**
     * 记录信息日志
     */
    public static void info(String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.println("[INFO] " + timestamp + " - " + message);
    }

    /**
     * 记录调试日志
     */
    public static void debug(String message) {
        if (DEBUG_MODE) {
            String timestamp = LocalDateTime.now().format(FORMATTER);
            System.out.println("[DEBUG] " + timestamp + " - " + message);
        }
    }

    /**
     * 获取异常堆栈信息（用于调试）
     */
    public static String getStackTrace(Throwable e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}
