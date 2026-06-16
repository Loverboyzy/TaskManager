package com.taskmanager.servlet;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.UserDAO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人资料扩展Servlet
 * 处理用户统计等功能（注：文件上传功能暂时禁用）
 */
@WebServlet("/profile/*")
public class ProfileServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if ("/stats".equals(pathInfo)) {
            getUserStats(request, response);
        } else {
            JsonUtil.sendError(response, "未找到请求的路径");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if ("/update".equals(pathInfo)) {
            updateProfile(request, response);
        } else {
            JsonUtil.sendError(response, "未找到请求的路径");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 简化版本：仅更新基本信息，文件上传功能暂时禁用
        doPost(request, response);
    }

    /**
     * 获取用户统计信息
     */
    private void getUserStats(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                JsonUtil.sendError(response, "未登录");
                return;
            }

            Integer userId = (Integer) session.getAttribute("userId");

            // 获取用户信息
            User user = userDAO.findById(userId);
            if (user == null) {
                JsonUtil.sendError(response, "用户不存在");
                return;
            }

            // 获取统计信息（使用占位数据）
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTasks", 0);
            stats.put("completedTasks", 0);
            stats.put("pendingTasks", 0);
            stats.put("overdueTasks", 0);

            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.put("stats", stats);
            result.put("recentTasks", new java.util.ArrayList<>());

            JsonUtil.sendSuccess(response, "获取成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户资料
     */
    private void updateProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                JsonUtil.sendError(response, "未登录");
                return;
            }

            Integer userId = (Integer) session.getAttribute("userId");
            String nickname = request.getParameter("nickname");
            String email = request.getParameter("email");

            if (nickname == null || nickname.trim().isEmpty()) {
                JsonUtil.sendError(response, "昵称不能为空");
                return;
            }

            // 获取当前用户信息
            User user = userDAO.findById(userId);
            if (user == null) {
                JsonUtil.sendError(response, "用户不存在");
                return;
            }

            // 更新用户信息
            user.setNickname(nickname);
            if (email != null && !email.trim().isEmpty()) {
                user.setEmail(email);
            }

            boolean success = userDAO.update(user);
            if (success) {
                // 更新会话中的用户信息
                session.setAttribute("username", user.getUsername());
                session.setAttribute("nickname", user.getNickname());

                JsonUtil.sendSuccess(response, "更新成功");
            } else {
                JsonUtil.sendError(response, "更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "更新失败: " + e.getMessage());
        }
    }
}
