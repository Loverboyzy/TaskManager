package com.taskmanager.dao;

import com.taskmanager.model.TaskTemplate;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务模板数据访问对象
 */
public class TaskTemplateDAO {

    /**
     * 创建任务模板
     */
    public boolean create(TaskTemplate template) {
        String sql = "INSERT INTO task_templates (template_name, title, description, priority, estimated_days, creator_id, created_at) VALUES (?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, template.getTemplateName());
            pstmt.setString(2, template.getTitle());
            pstmt.setString(3, template.getDescription());
            pstmt.setString(4, template.getPriority());
            pstmt.setObject(5, template.getEstimatedDays());
            pstmt.setInt(6, template.getCreatorId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        template.setTemplateId(generatedKeys.getInt(1));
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
     * 查询所有模板
     */
    public List<TaskTemplate> findAll() {
        List<TaskTemplate> templates = new ArrayList<>();
        String sql = "SELECT t.*, u.nickname AS creator_name FROM task_templates t " +
                    "LEFT JOIN users u ON t.creator_id = u.user_id " +
                    "ORDER BY t.created_at DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                templates.add(extractTaskTemplate(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return templates;
    }

    /**
     * 根据ID查询模板
     */
    public TaskTemplate findById(int templateId) {
        String sql = "SELECT t.*, u.nickname AS creator_name FROM task_templates t " +
                    "LEFT JOIN users u ON t.creator_id = u.user_id " +
                    "WHERE t.template_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, templateId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractTaskTemplate(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据创建者ID查询模板
     */
    public List<TaskTemplate> findByCreatorId(int creatorId) {
        List<TaskTemplate> templates = new ArrayList<>();
        String sql = "SELECT t.*, u.nickname AS creator_name FROM task_templates t " +
                    "LEFT JOIN users u ON t.creator_id = u.user_id " +
                    "WHERE t.creator_id = ? ORDER BY t.created_at DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, creatorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    templates.add(extractTaskTemplate(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return templates;
    }

    /**
     * 更新模板
     */
    public boolean update(TaskTemplate template) {
        String sql = "UPDATE task_templates SET template_name = ?, title = ?, description = ?, priority = ?, estimated_days = ? WHERE template_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, template.getTemplateName());
            pstmt.setString(2, template.getTitle());
            pstmt.setString(3, template.getDescription());
            pstmt.setString(4, template.getPriority());
            pstmt.setObject(5, template.getEstimatedDays());
            pstmt.setInt(6, template.getTemplateId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除模板
     */
    public boolean delete(int templateId) {
        String sql = "DELETE FROM task_templates WHERE template_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, templateId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 从ResultSet提取TaskTemplate对象
     */
    private TaskTemplate extractTaskTemplate(ResultSet rs) throws SQLException {
        TaskTemplate template = new TaskTemplate();
        template.setTemplateId(rs.getInt("template_id"));
        template.setTemplateName(rs.getString("template_name"));
        template.setTitle(rs.getString("title"));
        template.setDescription(rs.getString("description"));
        template.setPriority(rs.getString("priority"));

        Integer estimatedDays = rs.getObject("estimated_days", Integer.class);
        template.setEstimatedDays(estimatedDays);

        template.setCreatorId(rs.getInt("creator_id"));
        template.setCreatedAt(rs.getTimestamp("created_at"));
        template.setCreatorName(rs.getString("creator_name"));
        return template;
    }
}
