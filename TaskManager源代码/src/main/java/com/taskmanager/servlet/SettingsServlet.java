package com.taskmanager.servlet;

import com.taskmanager.model.User;
import com.taskmanager.util.JsonUtil;
import com.taskmanager.util.DBUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户设置Servlet
 */
@WebServlet("/settings/*")
public class SettingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/get":
                getSettings(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/save":
                saveSettings(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取用户设置
     */
    private void getSettings(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM user_settings WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, currentUser.getUserId());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Map<String, Object> settings = new HashMap<>();
                        settings.put("emailNotification", rs.getBoolean("email_notification"));
                        settings.put("browserNotification", rs.getBoolean("browser_notification"));
                        settings.put("deadlineReminder", rs.getBoolean("deadline_reminder"));
                        settings.put("compactMode", rs.getBoolean("compact_mode"));
                        settings.put("pageSize", rs.getInt("page_size"));
                        settings.put("showOnlineStatus", rs.getBoolean("show_online_status"));
                        settings.put("publicProfile", rs.getBoolean("public_profile"));

                        JsonUtil.sendSuccess(response, "获取成功", settings);
                    } else {
                        // 返回默认设置
                        Map<String, Object> defaultSettings = getDefaultSettings();
                        JsonUtil.sendSuccess(response, "获取成功", defaultSettings);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "获取设置失败");
        }
    }

    /**
     * 保存用户设置
     */
    private void saveSettings(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");

        try (Connection conn = DBUtil.getConnection()) {
            // 检查设置是否存在
            String checkSql = "SELECT setting_id FROM user_settings WHERE user_id = ?";
            boolean exists = false;
            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, currentUser.getUserId());
                try (ResultSet rs = pstmt.executeQuery()) {
                    exists = rs.next();
                }
            }

            String sql;
            if (exists) {
                // 更新
                sql = "UPDATE user_settings SET " +
                      "email_notification = ?, browser_notification = ?, deadline_reminder = ?, " +
                      "compact_mode = ?, page_size = ?, show_online_status = ?, public_profile = ? " +
                      "WHERE user_id = ?";
            } else {
                // 插入
                sql = "INSERT INTO user_settings " +
                      "(email_notification, browser_notification, deadline_reminder, compact_mode, " +
                      "page_size, show_online_status, public_profile, user_id) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setBoolean(1, Boolean.parseBoolean(request.getParameter("emailNotification")));
                pstmt.setBoolean(2, Boolean.parseBoolean(request.getParameter("browserNotification")));
                pstmt.setBoolean(3, Boolean.parseBoolean(request.getParameter("deadlineReminder")));
                pstmt.setBoolean(4, Boolean.parseBoolean(request.getParameter("compactMode")));
                pstmt.setInt(5, Integer.parseInt(request.getParameter("pageSize")));
                pstmt.setBoolean(6, Boolean.parseBoolean(request.getParameter("showOnlineStatus")));
                pstmt.setBoolean(7, Boolean.parseBoolean(request.getParameter("publicProfile")));
                pstmt.setInt(8, currentUser.getUserId());

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JsonUtil.sendSuccess(response, "保存成功", null);
                } else {
                    JsonUtil.sendError(response, "保存失败");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "保存设置失败");
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        }
    }

    /**
     * 获取默认设置
     */
    private Map<String, Object> getDefaultSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("emailNotification", true);
        settings.put("browserNotification", false);
        settings.put("deadlineReminder", true);
        settings.put("compactMode", false);
        settings.put("pageSize", 20);
        settings.put("showOnlineStatus", true);
        settings.put("publicProfile", true);
        return settings;
    }
}
