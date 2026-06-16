package com.taskmanager.util;

/**
 * 密码工具类 - 使用明文密码验证（方便测试）
 */
public class PasswordUtil {

    /**
     * 哈希密码（测试阶段直接返回原密码）
     */
    public static String hashPassword(String password) {
        return password;
    }

    /**
     * 验证密码（测试阶段直接比较明文）
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        // 测试阶段：直接比较明文密码
        return plainPassword != null && plainPassword.equals(hashedPassword);
    }
}
