package com.taskmanager.dao;

import com.taskmanager.model.Tag;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 标签数据访问对象
 */
public class TagDAO {

    /**
     * 创建标签
     */
    public boolean insert(Tag tag) {
        String sql = "INSERT INTO tags (tag_name, color, creator_id) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, tag.getTagName());
            pstmt.setString(2, tag.getColor());
            pstmt.setInt(3, tag.getCreatorId());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        tag.setTagId(rs.getInt(1));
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
     * 根据ID查询标签
     */
    public Tag findById(Integer tagId) {
        String sql = "SELECT * FROM tags WHERE tag_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tagId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractTag(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据标签名称查询标签
     */
    public Tag findByTagName(String tagName) {
        String sql = "SELECT * FROM tags WHERE tag_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tagName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractTag(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 更新标签
     */
    public boolean update(Tag tag) {
        String sql = "UPDATE tags SET tag_name = ?, color = ? WHERE tag_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tag.getTagName());
            pstmt.setString(2, tag.getColor());
            pstmt.setInt(3, tag.getTagId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除标签
     */
    public boolean delete(Integer tagId) {
        String sql = "DELETE FROM tags WHERE tag_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tagId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 查询所有标签
     */
    public List<Tag> findAll() {
        List<Tag> tags = new ArrayList<>();
        // 联表查询，统计每个标签的使用次数
        String sql = "SELECT t.*, COUNT(tt.task_id) as usage_count " +
                     "FROM tags t " +
                     "LEFT JOIN task_tags tt ON t.tag_id = tt.tag_id " +
                     "GROUP BY t.tag_id " +
                     "ORDER BY t.tag_name ASC";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Tag tag = extractTag(rs);
                // 设置使用次数
                tag.setUsageCount(rs.getInt("usage_count"));
                tags.add(tag);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tags;
    }

    /**
     * 根据用户ID查询标签
     */
    public List<Tag> findByCreatorId(Integer creatorId) {
        List<Tag> tags = new ArrayList<>();
        // 联表查询，统计每个标签的使用次数
        String sql = "SELECT t.*, COUNT(tt.task_id) as usage_count " +
                     "FROM tags t " +
                     "LEFT JOIN task_tags tt ON t.tag_id = tt.tag_id " +
                     "WHERE t.creator_id = ? " +
                     "GROUP BY t.tag_id " +
                     "ORDER BY t.tag_name ASC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, creatorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Tag tag = extractTag(rs);
                    // 设置使用次数
                    tag.setUsageCount(rs.getInt("usage_count"));
                    tags.add(tag);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tags;
    }

    /**
     * 为任务添加标签
     */
    public boolean addTagToTask(Integer taskId, Integer tagId) {
        System.out.println("[TagDAO.addTagToTask] 开始执行 - 任务ID: " + taskId + ", 标签ID: " + tagId);
        String sql = "INSERT IGNORE INTO task_tags (task_id, tag_id) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            System.out.println("[TagDAO.addTagToTask] 数据库连接成功");
            pstmt.setInt(1, taskId);
            pstmt.setInt(2, tagId);
            System.out.println("[TagDAO.addTagToTask] 执行SQL: " + sql);
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("[TagDAO.addTagToTask] 影响行数: " + rowsAffected);
            boolean result = rowsAffected > 0;
            System.out.println("[TagDAO.addTagToTask] 返回结果: " + result);
            return result;
        } catch (SQLException e) {
            System.out.println("[TagDAO.addTagToTask] SQL异常: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("[TagDAO.addTagToTask] 返回false（异常或失败）");
        return false;
    }

    /**
     * 从任务中移除标签
     */
    public boolean removeTagFromTask(Integer taskId, Integer tagId) {
        String sql = "DELETE FROM task_tags WHERE task_id = ? AND tag_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setInt(2, tagId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取任务的所有标签
     */
    public List<Tag> getTagsByTaskId(Integer taskId) {
        List<Tag> tags = new ArrayList<>();
        String sql = "SELECT t.* FROM tags t INNER JOIN task_tags tt ON t.tag_id = tt.tag_id WHERE tt.task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(extractTag(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tags;
    }

    /**
     * 从ResultSet提取Tag对象
     */
    private Tag extractTag(ResultSet rs) throws SQLException {
        Tag tag = new Tag();
        tag.setTagId(rs.getInt("tag_id"));
        tag.setTagName(rs.getString("tag_name"));
        tag.setColor(rs.getString("color"));
        tag.setCreatorId(rs.getInt("creator_id"));
        tag.setCreatedAt(rs.getTimestamp("created_at"));
        return tag;
    }
}