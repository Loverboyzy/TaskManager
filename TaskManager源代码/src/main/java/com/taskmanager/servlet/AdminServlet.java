package com.taskmanager.servlet;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.UserDAO;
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
 * 管理后台Servlet
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 验证管理员权限
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!"admin".equals(currentUser.getRole())) {
            JsonUtil.sendError(response, "权限不足");
            return;
        }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/stats":
                getAdminStats(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取管理后台统计数据
     */
    private void getAdminStats(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<User> allUsers = userDAO.findAll();
            int totalUsers = allUsers.size();
            int activeUsers = 0;
            for (User user : allUsers) {
                if ("active".equals(user.getStatus())) {
                    activeUsers++;
                }
            }

            // 获取任务统计
            Map<String, Integer> taskStats = taskDAO.getStatistics();
            int totalTasks = 0;
            for (Integer count : taskStats.values()) {
                totalTasks += count;
            }

            // 今日新增任务
            int todayTasks = taskDAO.getTodayTaskCount();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", totalUsers);
            stats.put("activeUsers", activeUsers);
            stats.put("totalTasks", totalTasks);
            stats.put("todayTasks", todayTasks);

            JsonUtil.sendSuccess(response, "获取成功", stats);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "获取统计数据失败");
        }
    }
}
