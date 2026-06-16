package com.taskmanager.dao;

import com.taskmanager.model.Comment;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论数据访问对象
 */
public class CommentDAO {

    /**
     * 添加评论
     */
    public boolean insert(Comment comment) {
        String sql = "INSERT INTO comments (task_id, user_id, content, mentioned_users) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, comment.getTaskId());
            pstmt.setInt(2, comment.getUserId());
            pstmt.setString(3, comment.getContent());
            pstmt.setString(4, comment.getMentionedUsers());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        comment.setCommentId(rs.getInt(1));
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
     * 根据任务ID获取评论列表
     */
    public List<Comment> findByTaskId(Integer taskId) {
        String sql = "SELECT c.*, u.username, u.nickname as user_nickname, u.avatar as user_avatar " +
                     "FROM comments c " +
                     "LEFT JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.task_id = ? " +
                     "ORDER BY c.created_at ASC";
        List<Comment> comments = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    comments.add(extractComment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comments;
    }

    /**
     * 根据ID查询评论
     */
    public Comment findById(Integer commentId) {
        String sql = "SELECT c.*, u.username, u.nickname as user_nickname, u.avatar as user_avatar " +
                     "FROM comments c " +
                     "LEFT JOIN users u ON c.user_id = u.user_id " +
                     "WHERE c.comment_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, commentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractComment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 删除评论
     */
    public boolean delete(Integer commentId) {
        String sql = "DELETE FROM comments WHERE comment_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, commentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除任务的所有评论
     */
    public boolean deleteByTaskId(Integer taskId) {
        String sql = "DELETE FROM comments WHERE task_id = ?";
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
     * 获取任务的评论数
     */
    public int countByTaskId(Integer taskId) {
        String sql = "SELECT COUNT(*) FROM comments WHERE task_id = ?";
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
     * 从ResultSet提取Comment对象
     */
    private Comment extractComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setCommentId(rs.getInt("comment_id"));
        comment.setTaskId(rs.getInt("task_id"));
        comment.setUserId(rs.getInt("user_id"));
        comment.setContent(rs.getString("content"));
        comment.setMentionedUsers(rs.getString("mentioned_users"));
        comment.setCreatedAt(rs.getTimestamp("created_at"));

        // 扩展字段
        comment.setUsername(rs.getString("username"));
        comment.setUserNickname(rs.getString("user_nickname"));
        comment.setUserAvatar(rs.getString("user_avatar"));

        return comment;
    }
}
