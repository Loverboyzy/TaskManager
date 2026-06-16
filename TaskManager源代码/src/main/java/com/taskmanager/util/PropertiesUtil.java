package com.taskmanager.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 配置文件读取工具类
 */
public class PropertiesUtil {
    private static Properties properties = new Properties();

    static {
        try (InputStream is = PropertiesUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (is != null) {
                properties.load(is);
            } else {
                throw new RuntimeException("无法找到配置文件 db.properties");
            }
        } catch (IOException e) {
            throw new RuntimeException("加载配置文件失败", e);
        }
    }

    /**
     * 获取配置值
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * 获取配置值，提供默认值
     */
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 获取整型配置值
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * 获取布尔型配置值
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value != null && !value.trim().isEmpty()) {
            return Boolean.parseBoolean(value.trim());
        }
        return defaultValue;
    }
}
