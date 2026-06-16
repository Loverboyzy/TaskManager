package com.taskmanager.dao;

import com.taskmanager.model.Attachment;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 附件数据访问对象
 */
public class AttachmentDAO {

    /**
     * 添加附件记录
     */
    public boolean insert(Attachment attachment) {
        String sql = "INSERT INTO attachments (task_id, uploader_id, file_name, file_path, file_size, file_type) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, attachment.getTaskId());
            pstmt.setInt(2, attachment.getUploaderId());
            pstmt.setString(3, attachment.getFileName());
            pstmt.setString(4, attachment.getFilePath());
            pstmt.setLong(5, attachment.getFileSize());
            pstmt.setString(6, attachment.getFileType());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        attachment.setAttachmentId(rs.getInt(1));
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
     * 根据任务ID获取附件列表
     */
    public List<Attachment> findByTaskId(Integer taskId) {
        String sql = "SELECT a.*, u.nickname as uploader_name " +
                     "FROM attachments a " +
                     "LEFT JOIN users u ON a.uploader_id = u.user_id " +
                     "WHERE a.task_id = ? " +
                     "ORDER BY a.created_at DESC";
        List<Attachment> attachments = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attachments.add(extractAttachment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attachments;
    }

    /**
     * 根据ID查询附件
     */
    public Attachment findById(Integer attachmentId) {
        String sql = "SELECT a.*, u.nickname as uploader_name " +
                     "FROM attachments a " +
                     "LEFT JOIN users u ON a.uploader_id = u.user_id " +
                     "WHERE a.attachment_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, attachmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractAttachment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 删除附件记录
     */
    public boolean delete(Integer attachmentId) {
        String sql = "DELETE FROM attachments WHERE attachment_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, attachmentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除任务的所有附件记录
     */
    public boolean deleteByTaskId(Integer taskId) {
        String sql = "DELETE FROM attachments WHERE task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取任务的附件数
     */
    public int countByTaskId(Integer taskId) {
        String sql = "SELECT COUNT(*) FROM attachments WHERE task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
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
     * 从ResultSet提取Attachment对象
     */
    private Attachment extractAttachment(ResultSet rs) throws SQLException {
        Attachment attachment = new Attachment();
        attachment.setAttachmentId(rs.getInt("attachment_id"));
        attachment.setTaskId(rs.getInt("task_id"));
        attachment.setUploaderId(rs.getInt("uploader_id"));
        attachment.setFileName(rs.getString("file_name"));
        attachment.setFilePath(rs.getString("file_path"));
        attachment.setFileSize(rs.getLong("file_size"));
        attachment.setFileType(rs.getString("file_type"));
        attachment.setCreatedAt(rs.getTimestamp("created_at"));

        // 扩展字段
        attachment.setUploaderName(rs.getString("uploader_name"));

        return attachment;
    }
}
