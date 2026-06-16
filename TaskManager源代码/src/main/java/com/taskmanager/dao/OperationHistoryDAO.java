package com.taskmanager.dao;

import com.taskmanager.model.OperationHistory;
import com.taskmanager.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作历史数据访问对象
 * 负责操作历史的数据库操作
 */
public class OperationHistoryDAO {

    /**
     * 创建操作历史记录
     */
    public boolean createOperationHistory(OperationHistory history) {
        String sql = "INSERT INTO operation_history (user_id, operation_type, resource_type, resource_id, old_value, new_value, created_at, is_undone) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, history.getUserId());
            stmt.setString(2, history.getOperationType());
            stmt.setString(3, history.getResourceType());
            stmt.setInt(4, history.getResourceId());
            stmt.setString(5, history.getOldValue());
            stmt.setString(6, history.getNewValue());
            stmt.setTimestamp(7, new Timestamp(history.getCreatedAt().getTime()));
            stmt.setBoolean(8, history.getIsUndone());

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    history.setHistoryId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取用户最近的操作历史
     */
    public List<OperationHistory> getRecentOperationsByUserId(Integer userId, int limit) {
        List<OperationHistory> histories = new ArrayList<>();
        String sql = "SELECT * FROM operation_history WHERE user_id = ? AND is_undone = false " +
                    "ORDER BY created_at DESC LIMIT ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, limit);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                histories.add(extractOperationHistoryFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return histories;
    }

    /**
     * 获取用户可撤销的操作
     */
    public List<OperationHistory> getUndoableOperationsByUserId(Integer userId) {
        List<OperationHistory> histories = new ArrayList<>();
        String sql = "SELECT * FROM operation_history WHERE user_id = ? AND is_undone = false " +
                    "AND operation_type IN ('CREATE', 'UPDATE', DELETE') " +
                    "AND created_at > DATE_SUB(NOW(), INTERVAL 24 HOUR) " +
                    "ORDER BY created_at DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                histories.add(extractOperationHistoryFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return histories;
    }

    /**
     * 获取指定资源的历史记录
     */
    public List<OperationHistory> getHistoryByResource(String resourceType, Integer resourceId) {
        List<OperationHistory> histories = new ArrayList<>();
        String sql = "SELECT * FROM operation_history WHERE resource_type = ? AND resource_id = ? " +
                    "ORDER BY created_at DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, resourceType);
            stmt.setInt(2, resourceId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                histories.add(extractOperationHistoryFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return histories;
    }

    /**
     * 标记操作为已撤销
     */
    public boolean markAsUndone(Integer historyId) {
        String sql = "UPDATE operation_history SET is_undone = true WHERE history_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, historyId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 检查操作是否可以撤销
     */
    public boolean isUndoable(Integer historyId) {
        String sql = "SELECT COUNT(*) FROM operation_history WHERE history_id = ? AND is_undone = false " +
                    "AND created_at > DATE_SUB(NOW(), INTERVAL 24 HOUR)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, historyId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 清理超过指定天数的历史记录
     */
    public int cleanupOldHistories(int days) {
        String sql = "DELETE FROM operation_history WHERE created_at < DATE_SUB(NOW(), INTERVAL ? DAY)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, days);
            return stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 从ResultSet提取OperationHistory对象
     */
    private OperationHistory extractOperationHistoryFromResultSet(ResultSet rs) throws SQLException {
        OperationHistory history = new OperationHistory();
        history.setHistoryId(rs.getInt("history_id"));
        history.setUserId(rs.getInt("user_id"));
        history.setOperationType(rs.getString("operation_type"));
        history.setResourceType(rs.getString("resource_type"));
        history.setResourceId(rs.getInt("resource_id"));
        history.setOldValue(rs.getString("old_value"));
        history.setNewValue(rs.getString("new_value"));
        history.setCreatedAt(rs.getTimestamp("created_at"));
        history.setIsUndone(rs.getBoolean("is_undone"));
        return history;
    }
}