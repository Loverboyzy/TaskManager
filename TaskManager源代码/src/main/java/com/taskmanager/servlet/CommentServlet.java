package com.taskmanager.servlet;

import com.taskmanager.dao.CommentDAO;
import com.taskmanager.dao.NotificationDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.Comment;
import com.taskmanager.model.Notification;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 评论管理Servlet
 */
@WebServlet("/comment/*")
public class CommentServlet extends HttpServlet {
    private CommentDAO commentDAO = new CommentDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();
    private TaskDAO taskDAO = new TaskDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/list":
                getCommentsByTask(request, response);
                break;
            case "/count":
                getCommentCount(request, response);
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
            case "/add":
                addComment(request, response);
                break;
            case "/delete":
                deleteComment(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 添加评论
     */
    private void addComment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String taskIdStr = request.getParameter("taskId");
        String content = request.getParameter("content");
        String mentionedUsers = request.getParameter("mentionedUsers");

        // 验证参数
        if (taskIdStr == null || content == null || content.trim().isEmpty()) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);

            // 创建评论对象
            Comment comment = new Comment();
            comment.setTaskId(taskId);
            comment.setUserId(currentUser.getUserId());
            comment.setContent(content.trim());
            comment.setMentionedUsers(mentionedUsers);

            // 插入数据库
            if (commentDAO.insert(comment)) {
                // 返回刚创建的评论(包含用户信息)
                Comment createdComment = commentDAO.findById(comment.getCommentId());

                // 处理@提及通知
                createMentionNotifications(content, taskId, currentUser);

                JsonUtil.sendSuccess(response, "评论添加成功", createdComment);
            } else {
                JsonUtil.sendError(response, "评论添加失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 创建@提及通知
     */
    private void createMentionNotifications(String content, int taskId, User currentUser) {
        try {
            // 获取任务信息
            Task task = taskDAO.findById(taskId);
            if (task == null) {
                return;
            }

            // 匹配@username格式
            Pattern pattern = Pattern.compile("@(\\w+)");
            Matcher matcher = pattern.matcher(content);

            while (matcher.find()) {
                String username = matcher.group(1);

                // 查找被@的用户
                User mentionedUser = userDAO.findByUsername(username);
                if (mentionedUser != null && !mentionedUser.getUserId().equals(currentUser.getUserId())) {
                    // 创建通知
                    String title = currentUser.getNickname() + " 在评论中提到了你";
                    String notificationContent = "在任务「" + task.getTitle() + "」中: " +
                                                 (content.length() > 50 ? content.substring(0, 50) + "..." : content);

                    Notification notification = new Notification(
                        mentionedUser.getUserId(),
                        "mention",
                        title,
                        notificationContent,
                        taskId
                    );

                    notificationDAO.insert(notification);
                }
            }
        } catch (Exception e) {
            // 通知创建失败不应影响评论功能
            e.printStackTrace();
        }
    }

    /**
     * 获取任务的评论列表
     */
    private void getCommentsByTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIdStr = request.getParameter("taskId");

        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            List<Comment> comments = commentDAO.findByTaskId(taskId);
            JsonUtil.sendSuccess(response, "获取成功", comments);
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 获取任务的评论数
     */
    private void getCommentCount(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIdStr = request.getParameter("taskId");

        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            int count = commentDAO.countByTaskId(taskId);
            JsonUtil.sendSuccess(response, "获取成功", count);
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 删除评论
     */
    private void deleteComment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String commentIdStr = request.getParameter("commentId");

        if (commentIdStr == null) {
            JsonUtil.sendError(response, "评论ID不能为空");
            return;
        }

        try {
            int commentId = Integer.parseInt(commentIdStr);

            // 验证权限:只能删除自己的评论,或者管理员可以删除任何评论
            Comment comment = commentDAO.findById(commentId);
            if (comment == null) {
                JsonUtil.sendError(response, "评论不存在");
                return;
            }

            boolean canDelete = comment.getUserId().equals(currentUser.getUserId()) ||
                              "admin".equals(currentUser.getRole());

            if (!canDelete) {
                JsonUtil.sendError(response, "无权删除此评论");
                return;
            }

            if (commentDAO.delete(commentId)) {
                JsonUtil.sendSuccess(response, "评论删除成功");
            } else {
                JsonUtil.sendError(response, "评论删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "评论ID格式错误");
        }
    }
}
