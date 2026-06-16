package com.taskmanager.servlet;

import com.taskmanager.dao.NotificationDAO;
import com.taskmanager.model.Notification;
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

/**
 * 通知管理Servlet
 */
@WebServlet("/notification/*")
public class NotificationServlet extends HttpServlet {
    private NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/list":
                getNotifications(request, response);
                break;
            case "/unread":
                getUnreadNotifications(request, response);
                break;
            case "/count":
                getUnreadCount(request, response);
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
            case "/create":
                createNotification(request, response);
                break;
            case "/markRead":
                markAsRead(request, response);
                break;
            case "/markAllRead":
                markAllAsRead(request, response);
                break;
            case "/delete":
                deleteNotification(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取当前用户的通知列表
     */
    private void getNotifications(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String limitStr = request.getParameter("limit");
        String offsetStr = request.getParameter("offset");

        Integer limit = limitStr != null ? Integer.parseInt(limitStr) : 50;
        Integer offset = offsetStr != null ? Integer.parseInt(offsetStr) : 0;

        List<Notification> notifications = notificationDAO.findByUserId(currentUser.getUserId(), limit, offset);
        JsonUtil.sendSuccess(response, "获取成功", notifications);
    }

    /**
     * 获取未读通知列表
     */
    private void getUnreadNotifications(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        List<Notification> notifications = notificationDAO.findUnreadByUserId(currentUser.getUserId());
        JsonUtil.sendSuccess(response, "获取成功", notifications);
    }

    /**
     * 获取未读通知数量
     */
    private void getUnreadCount(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        int count = notificationDAO.countUnread(currentUser.getUserId());
        JsonUtil.sendSuccess(response, "获取成功", count);
    }

    /**
     * 创建通知(系统内部使用)
     */
    private void createNotification(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String userIdStr = request.getParameter("userId");
        String type = request.getParameter("type");
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String relatedTaskIdStr = request.getParameter("relatedTaskId");

        if (userIdStr == null || type == null || title == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            Integer userId = Integer.parseInt(userIdStr);
            Integer relatedTaskId = relatedTaskIdStr != null ? Integer.parseInt(relatedTaskIdStr) : null;

            Notification notification = new Notification(userId, type, title, content, relatedTaskId);

            if (notificationDAO.insert(notification)) {
                JsonUtil.sendSuccess(response, "通知创建成功");
            } else {
                JsonUtil.sendError(response, "通知创建失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        }
    }

    /**
     * 标记通知为已读
     */
    private void markAsRead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String notificationIdStr = request.getParameter("notificationId");

        if (notificationIdStr == null) {
            JsonUtil.sendError(response, "通知ID不能为空");
            return;
        }

        try {
            int notificationId = Integer.parseInt(notificationIdStr);
            Notification notification = notificationDAO.findById(notificationId);

            if (notification == null) {
                JsonUtil.sendError(response, "通知不存在");
                return;
            }

            // 验证权限
            if (!notification.getUserId().equals(currentUser.getUserId())) {
                JsonUtil.sendError(response, "无权操作此通知");
                return;
            }

            if (notificationDAO.markAsRead(notificationId)) {
                JsonUtil.sendSuccess(response, "标记成功");
            } else {
                JsonUtil.sendError(response, "标记失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "通知ID格式错误");
        }
    }

    /**
     * 标记所有通知为已读
     */
    private void markAllAsRead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");

        if (notificationDAO.markAllAsRead(currentUser.getUserId())) {
            JsonUtil.sendSuccess(response, "全部标记成功");
        } else {
            JsonUtil.sendError(response, "标记失败");
        }
    }

    /**
     * 删除通知
     */
    private void deleteNotification(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String notificationIdStr = request.getParameter("notificationId");

        if (notificationIdStr == null) {
            JsonUtil.sendError(response, "通知ID不能为空");
            return;
        }

        try {
            int notificationId = Integer.parseInt(notificationIdStr);
            Notification notification = notificationDAO.findById(notificationId);

            if (notification == null) {
                JsonUtil.sendError(response, "通知不存在");
                return;
            }

            // 验证权限
            if (!notification.getUserId().equals(currentUser.getUserId())) {
                JsonUtil.sendError(response, "无权删除此通知");
                return;
            }

            if (notificationDAO.delete(notificationId)) {
                JsonUtil.sendSuccess(response, "删除成功");
            } else {
                JsonUtil.sendError(response, "删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "通知ID格式错误");
        }
    }
}
