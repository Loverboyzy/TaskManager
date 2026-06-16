package com.taskmanager.dao;

import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务数据访问对象
 */
public class TaskDAO {

    /**
     * 创建任务
     */
    public boolean insert(Task task) {
        String sql = "INSERT INTO tasks (title, description, creator_id, status, priority, start_date, deadline, parent_task_id, is_template, template_name) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setInt(3, task.getCreatorId());
            pstmt.setString(4, task.getStatus());
            pstmt.setString(5, task.getPriority());
            pstmt.setTimestamp(6, task.getStartDate() != null ? new Timestamp(task.getStartDate().getTime()) : null);
            pstmt.setTimestamp(7, task.getDeadline() != null ? new Timestamp(task.getDeadline().getTime()) : null);
            if (task.getParentTaskId() != null) {
                pstmt.setInt(8, task.getParentTaskId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setBoolean(9, task.getIsTemplate() != null ? task.getIsTemplate() : false);
            pstmt.setString(10, task.getTemplateName());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        task.setTaskId(rs.getInt(1));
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
     * 根据ID查询任务
     */
    public Task findById(Integer taskId) {
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE t.task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractTask(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 根据ID查询任务，包括已删除的任务（用于撤销操作）
    
     */
    public Task findByIdIncludingDeleted(Integer taskId) {
        return findById(taskId);
    }

    /**
     * 更新任务
     */
    public boolean update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, status = ?, priority = ?, start_date = ?, deadline = ?, parent_task_id = ? WHERE task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getStatus());
            pstmt.setString(4, task.getPriority());
            pstmt.setTimestamp(5, task.getStartDate() != null ? new Timestamp(task.getStartDate().getTime()) : null);
            pstmt.setTimestamp(6, task.getDeadline() != null ? new Timestamp(task.getDeadline().getTime()) : null);
            if (task.getParentTaskId() != null) {
                pstmt.setInt(7, task.getParentTaskId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }
            pstmt.setInt(8, task.getTaskId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 更新任务状态
     */
    public boolean updateStatus(Integer taskId, String status) {
        String sql = "UPDATE tasks SET status = ?, completed_at = ? WHERE task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setTimestamp(2, "completed".equals(status) ? new Timestamp(System.currentTimeMillis()) : null);
            pstmt.setInt(3, taskId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除任务（物理删除）
     * 注意：会级联删除相关的评论、附件、通知、标签等关联数据
     */
    public boolean delete(Integer taskId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 1. 删除任务分配关系
            String deleteAssignmentsSql = "DELETE FROM task_assignments WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteAssignmentsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 2. 删除评论
            String deleteCommentsSql = "DELETE FROM comments WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteCommentsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 3. 删除附件记录（注意：实际文件需要单独处理）
            String deleteAttachmentsSql = "DELETE FROM attachments WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteAttachmentsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 4. 删除通知（使用正确的字段名 related_task_id）
            String deleteNotificationsSql = "DELETE FROM notifications WHERE related_task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteNotificationsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 5. 删除任务标签关系（从 task_tags 表删除，不是 tags 表）
            String deleteTaskTagsSql = "DELETE FROM task_tags WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteTaskTagsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 6. 删除操作日志
            String deleteLogsSql = "DELETE FROM operation_logs WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteLogsSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 7. 更新子任务的 parent_task_id 为 NULL（处理任务依赖关系）
            String updateChildTasksSql = "UPDATE tasks SET parent_task_id = NULL WHERE parent_task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateChildTasksSql)) {
                pstmt.setInt(1, taskId);
                pstmt.executeUpdate();
            }

            // 8. 最后删除任务本身
            String deleteTaskSql = "DELETE FROM tasks WHERE task_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteTaskSql)) {
                pstmt.setInt(1, taskId);
                int rows = pstmt.executeUpdate();

                if (rows > 0) {
                    conn.commit(); // 提交事务
                    return true;
                } else {
                    conn.rollback(); // 回滚事务
                    return false;
                }
            }

        } catch (SQLException e) {
            // 打印详细的错误信息以便调试
            System.err.println("删除任务失败，任务ID: " + taskId);
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); // 发生异常时回滚
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // 恢复自动提交
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    /**
     * 恢复已删除的任务（撤销删除）
     */
    public boolean restore(Integer taskId) {
        String sql = "UPDATE tasks SET deleted_at = NULL WHERE task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    /**
     * 查询所有任务
     */
    public List<Task> findAll() {
        return findAll(false);
    }
    
    /**
     * 查询所有任务
     */
    public List<Task> findAll(boolean includeDeleted) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE t.is_template = 0 " +
                     (includeDeleted ? "" : "AND t.deleted_at IS NULL ") +
                     "ORDER BY t.created_at DESC";
        

        System.out.println("执行findAll查询，SQL: " + sql);
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Task task = extractTask(rs);
                System.out.println("找到任务: " + task.getTitle() + ", is_template: " + task.getIsTemplate());
                // 获取任务的负责人
                task.setAssignees(getAssignees(task.getTaskId()));
                tasks.add(task);
            }
            System.out.println("findAll查询完成，共找到 " + tasks.size() + " 个任务");
        } catch (SQLException e) {
            System.err.println("findAll查询失败: " + e.getMessage());
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 根据用户ID查询任务
     */
    public List<Task> findByUserId(Integer userId) {
        List<Task> tasks = new ArrayList<>();
        // 添加is_template = 0条件，与getStatistics方法保持一致
        String sql = "SELECT DISTINCT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "LEFT JOIN task_assignments ta ON t.task_id = ta.task_id " +
                     "WHERE (t.creator_id = ? OR ta.user_id = ?) AND t.is_template = 0 " +
                     "ORDER BY t.created_at DESC";
        System.out.println("执行findByUserId查询，userId: " + userId + "，SQL: " + sql);
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Task task = extractTask(rs);
                    System.out.println("找到用户任务: " + task.getTitle() + "，creator_id: " + task.getCreatorId());
                    // 获取任务的负责人
                    task.setAssignees(getAssignees(task.getTaskId()));
                    tasks.add(task);
                }
            }
            System.out.println("findByUserId查询完成，userId: " + userId + "，共找到 " + tasks.size() + " 个任务");
        } catch (SQLException e) {
            System.err.println("findByUserId查询失败: " + e.getMessage());
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 根据创建者ID查询任务
     */
    public List<Task> findByCreatorId(Integer creatorId) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE t.creator_id = ? AND t.is_template = 0 " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, creatorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Task task = extractTask(rs);
                    // 获取任务的负责人
                    task.setAssignees(getAssignees(task.getTaskId()));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 根据状态查询任务
     */
    public List<Task> findByStatus(String status) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE t.status = ? AND t.is_template = 0 " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Task task = extractTask(rs);
                    // 获取任务的负责人
                    task.setAssignees(getAssignees(task.getTaskId()));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 搜索任务（模糊查询）
     */
    public List<Task> search(String keyword) {
        List<Task> tasks = new ArrayList<>();
        
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE (t.title LIKE ? OR t.description LIKE ?) AND t.is_template = 0 " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Task task = extractTask(rs);
                    // 获取任务的负责人
                    task.setAssignees(getAssignees(task.getTaskId()));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 分配任务给用户
     */
    public boolean assignTask(Integer taskId, Integer userId) {
        String sql = "INSERT IGNORE INTO task_assignments (task_id, user_id) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取任务的负责人列表
     */
    public List<User> getAssignees(Integer taskId) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username, u.nickname, u.email, u.avatar " +
                     "FROM users u " +
                     "INNER JOIN task_assignments ta ON u.user_id = ta.user_id " +
                     "WHERE ta.task_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setNickname(rs.getString("nickname"));
                    user.setEmail(rs.getString("email"));
                    user.setAvatar(rs.getString("avatar"));
                    // 确保password字段为空，避免安全问题和JSON序列化问题
                    user.setPassword(null);
                    users.add(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * 获取任务统计信息
     */
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM tasks WHERE is_template = 0 GROUP BY status";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                stats.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * 根据用户ID获取任务统计信息
     */
    public Map<String, Integer> getStatisticsByUserId(Integer userId) {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT DISTINCT t.status, COUNT(*) as count " +
                     "FROM tasks t " +
                     "LEFT JOIN task_assignments ta ON t.task_id = ta.task_id " +
                     "WHERE (t.creator_id = ? OR ta.user_id = ?) AND t.is_template = 0 " +
                     "GROUP BY t.status";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    stats.put(rs.getString("status"), rs.getInt("count"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * 从ResultSet提取Task对象
     */
    private Task extractTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setTaskId(rs.getInt("task_id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setCreatorId(rs.getInt("creator_id"));
        task.setStatus(rs.getString("status"));
        task.setPriority(rs.getString("priority"));
        task.setStartDate(rs.getTimestamp("start_date"));
        task.setDeadline(rs.getTimestamp("deadline"));
        task.setCompletedAt(rs.getTimestamp("completed_at"));

        // 处理parent_task_id字段，可能为null
        int parentId = rs.getInt("parent_task_id");
        task.setParentTaskId(rs.wasNull() ? null : parentId);

        // 处理created_at和updated_at字段
        task.setCreatedAt(rs.getTimestamp("created_at"));
        task.setUpdatedAt(rs.getTimestamp("updated_at"));

        // 读取is_template、template_name、deleted_at字段
        task.setIsTemplate(rs.getBoolean("is_template"));
        task.setTemplateName(rs.getString("template_name"));
        task.setDeletedAt(rs.getTimestamp("deleted_at"));

        // 扩展字段
        task.setCreatorName(rs.getString("creator_name"));

        return task;
    }

    /**
     * 获取今日新增任务数量
     */
    public int getTodayTaskCount() {
        String sql = "SELECT COUNT(*) as count FROM tasks " +
                     "WHERE DATE(created_at) = CURDATE() AND is_template = 0";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 获取指定日期范围内的任务统计
     */
    public Map<String, Integer> getStatisticsByDateRange(String startDate, String endDate) {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM tasks " +
                     "WHERE is_template = 0 AND DATE(created_at) BETWEEN ? AND ? " +
                     "GROUP BY status";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    stats.put(rs.getString("status"), rs.getInt("count"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * 获取所有任务，用于甘特图展示
     */
    public List<Task> getAllTasksWithDependencies() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.*, u.nickname as creator_name FROM tasks t " +
                     "LEFT JOIN users u ON t.creator_id = u.user_id " +
                     "WHERE t.is_template = 0 " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Task task = extractTask(rs);
                // 获取任务的负责人
                task.setAssignees(getAssignees(task.getTaskId()));
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    /**
     * 兼容性方法：包装insert方法
     */
    public boolean createTask(Task task) {
        return insert(task);
    }

    /**
     * 兼容性方法：包装findByStatus方法
     */
    public List<Task> getAllTasks(String status) {
        if (status == null || status.isEmpty()) {
            return findAll();
        }
        return findByStatus(status);
    }

    /**
     * 批量更新任务状态
     */
    public boolean batchUpdateTaskStatus(List<Integer> taskIds, String status) {
        if (taskIds == null || taskIds.isEmpty()) {
            return false;
        }

        StringBuilder sql = new StringBuilder("UPDATE tasks SET status = ? WHERE task_id IN (");
        for (int i = 0; i < taskIds.size(); i++) {
            if (i > 0) sql.append(", ");
            sql.append("?");
        }
        sql.append(")");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            pstmt.setString(1, status);
            for (int i = 0; i < taskIds.size(); i++) {
                pstmt.setInt(i + 2, taskIds.get(i));
            }

            return pstmt.executeUpdate() == taskIds.size();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
