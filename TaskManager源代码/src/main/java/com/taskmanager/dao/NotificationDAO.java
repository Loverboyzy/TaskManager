package com.taskmanager.dao;

import com.taskmanager.model.Notification;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 通知数据访问对象
 */
public class NotificationDAO {

    /**
     * 创建通知
     */
    public boolean insert(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, type, title, content, related_task_id, is_read) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getType());
            pstmt.setString(3, notification.getTitle());
            pstmt.setString(4, notification.getContent());
            if (notification.getRelatedTaskId() != null) {
                pstmt.setInt(5, notification.getRelatedTaskId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            pstmt.setBoolean(6, notification.getIsRead() != null ? notification.getIsRead() : false);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        notification.setNotificationId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据用户ID获取通知列表
     */
    public List<Notification> findByUserId(Integer userId, Integer limit, Integer offset) {
        String sql = "SELECT n.*, t.title as task_title " +
                     "FROM notifications n " +
                     "LEFT JOIN tasks t ON n.related_task_id = t.task_id " +
                     "WHERE n.user_id = ? " +
                     "ORDER BY n.created_at DESC " +
                     "LIMIT ? OFFSET ?";
        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit != null ? limit : 50);
            pstmt.setInt(3, offset != null ? offset : 0);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(extractNotification(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    /**
     * 获取未读通知列表
     */
    public List<Notification> findUnreadByUserId(Integer userId) {
        String sql = "SELECT n.*, t.title as task_title " +
                     "FROM notifications n " +
                     "LEFT JOIN tasks t ON n.related_task_id = t.task_id " +
                     "WHERE n.user_id = ? AND n.is_read = 0 " +
                     "ORDER BY n.created_at DESC";
        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(extractNotification(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    /**
     * 获取未读通知数量
     */
    public int countUnread(Integer userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 标记通知为已读
     */
    public boolean markAsRead(Integer notificationId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE notification_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 标记所有通知为已读
     */
    public boolean markAllAsRead(Integer userId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除通知
     */
    public boolean delete(Integer notificationId) {
        String sql = "DELETE FROM notifications WHERE notification_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据ID查询通知
     */
    public Notification findById(Integer notificationId) {
        String sql = "SELECT n.*, t.title as task_title " +
                     "FROM notifications n " +
                     "LEFT JOIN tasks t ON n.related_task_id = t.task_id " +
                     "WHERE n.notification_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractNotification(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 从ResultSet提取Notification对象
     */
    private Notification extractNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getInt("notification_id"));
        notification.setUserId(rs.getInt("user_id"));
        notification.setType(rs.getString("type"));
        notification.setTitle(rs.getString("title"));
        notification.setContent(rs.getString("content"));

        int relatedTaskId = rs.getInt("related_task_id");
        if (!rs.wasNull()) {
            notification.setRelatedTaskId(relatedTaskId);
        }

        notification.setIsRead(rs.getBoolean("is_read"));
        notification.setCreatedAt(rs.getTimestamp("created_at"));

        // 扩展字段
        notification.setTaskTitle(rs.getString("task_title"));

        return notification;
    }
}
