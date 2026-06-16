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
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 统计数据Servlet - 提供图表数据
 */
@WebServlet("/statistics/*")
public class StatisticsServlet extends HttpServlet {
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
            case "/overview":
                getOverview(request, response);
                break;
            case "/priority":
                getPriorityDistribution(request, response);
                break;
            case "/trend":
                getCompletionTrend(request, response);
                break;
            case "/members":
                getMemberWorkload(request, response);
                break;
            case "/gantt":
                getGanttData(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取总览数据
     */
    private void getOverview(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        Map<String, Object> overview = new HashMap<>();

        // 获取当前用户的基础统计
        Map<String, Integer> basicStats = taskDAO.getStatisticsByUserId(currentUser.getUserId());
        overview.put("total", basicStats.getOrDefault("total", 0));
        overview.put("pending", basicStats.getOrDefault("todo", 0) + basicStats.getOrDefault("pending", 0));
        overview.put("in_progress", basicStats.getOrDefault("in_progress", 0));
        overview.put("completed", basicStats.getOrDefault("done", 0) + basicStats.getOrDefault("completed", 0));

        // 计算完成率
        int total = basicStats.getOrDefault("todo", 0) + basicStats.getOrDefault("pending", 0) +
                    basicStats.getOrDefault("in_progress", 0) +
                    basicStats.getOrDefault("done", 0) + basicStats.getOrDefault("completed", 0);
        int completed = basicStats.getOrDefault("done", 0) + basicStats.getOrDefault("completed", 0);
        double completionRate = total > 0 ? (completed * 100.0 / total) : 0;
        overview.put("completionRate", String.format("%.1f", completionRate) + "%");

        // 状态分布数据(用于饼图)
        List<Map<String, Object>> statusData = new ArrayList<>();
        statusData.add(createChartData("待处理", basicStats.getOrDefault("todo", 0) + basicStats.getOrDefault("pending", 0)));
        statusData.add(createChartData("进行中", basicStats.getOrDefault("in_progress", 0)));
        statusData.add(createChartData("已完成", basicStats.getOrDefault("done", 0) + basicStats.getOrDefault("completed", 0)));
        overview.put("statusData", statusData);

        JsonUtil.sendSuccess(response, "获取成功", overview);
    }

    /**
     * 获取优先级分布数据
     */
    private void getPriorityDistribution(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        List<Task> userTasks = taskDAO.findByUserId(currentUser.getUserId());

        // 统计各优先级数量
        int highCount = 0, mediumCount = 0, lowCount = 0;
        for (Task task : userTasks) {
            String priority = task.getPriority();
            if ("high".equals(priority)) {
                highCount++;
            } else if ("medium".equals(priority)) {
                mediumCount++;
            } else if ("low".equals(priority)) {
                lowCount++;
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("categories", Arrays.asList("高优先级", "中优先级", "低优先级"));
        data.put("values", Arrays.asList(highCount, mediumCount, lowCount));

        JsonUtil.sendSuccess(response, "获取成功", data);
    }

    /**
     * 获取任务完成趋势(最近7天)
     */
    private void getCompletionTrend(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        List<Task> userTasks = taskDAO.findByUserId(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // 获取最近7天的日期
        List<String> dates = new ArrayList<>();
        List<Integer> createdCounts = new ArrayList<>();
        List<Integer> completedCounts = new ArrayList<>();

        Calendar cal = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -i);
            String dateStr = sdf.format(cal.getTime());
            dates.add(dateStr);

            // 统计该日期创建和完成的任务数
            int created = 0, completed = 0;
            for (Task task : userTasks) {
                if (task.getCreatedAt() != null && sdf.format(task.getCreatedAt()).equals(dateStr)) {
                    created++;
                }
                if (task.getUpdatedAt() != null && ("completed".equals(task.getStatus()) || "done".equals(task.getStatus()))
                    && sdf.format(task.getUpdatedAt()).equals(dateStr)) {
                    completed++;
                }
            }
            createdCounts.add(created);
            completedCounts.add(completed);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("dates", dates);
        data.put("created", createdCounts);
        data.put("completed", completedCounts);

        JsonUtil.sendSuccess(response, "获取成功", data);
    }

    /**
     * 获取成员工作量统计
     */
    private void getMemberWorkload(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        List<User> allUsers = userDAO.findAll();
        List<Task> allTasks = taskDAO.findAll();

        List<String> userNames = new ArrayList<>();
        List<Integer> taskCounts = new ArrayList<>();
        List<Integer> completedCounts = new ArrayList<>();

        for (User user : allUsers) {
            if (user.getRole() != null && !"admin".equals(user.getRole())) {
                // 统计该用户的任务数
                int totalCount = 0;
                int completedCount = 0;

                for (Task task : allTasks) {
                    boolean isUserTask = user.getUserId().equals(task.getCreatorId());

                    // 检查是否在负责人列表中
                    if (!isUserTask && task.getAssignees() != null) {
                        for (User assignee : task.getAssignees()) {
                            if (user.getUserId().equals(assignee.getUserId())) {
                                isUserTask = true;
                                break;
                            }
                        }
                    }

                    if (isUserTask) {
                        totalCount++;
                        if ("completed".equals(task.getStatus())) {
                            completedCount++;
                        }
                    }
                }

                if (totalCount > 0) {
                    userNames.add(user.getNickname());
                    taskCounts.add(totalCount);
                    completedCounts.add(completedCount);
                }
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("users", userNames);
        data.put("total", taskCounts);
        data.put("completed", completedCounts);

        JsonUtil.sendSuccess(response, "获取成功", data);
    }

    /**
     * 创建图表数据项
     */
    private Map<String, Object> createChartData(String name, Object value) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    /**
     * 获取甘特图数据
     */
    private void getGanttData(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        List<Task> userTasks = taskDAO.findByUserId(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        List<Map<String, Object>> ganttData = new ArrayList<>();

        for (Task task : userTasks) {
            Map<String, Object> ganttItem = new HashMap<>();
            ganttItem.put("id", task.getTaskId());
            ganttItem.put("name", task.getTitle());
            ganttItem.put("status", task.getStatus());
            ganttItem.put("priority", task.getPriority());

            // 设置开始日期（优先使用 startDate，如果没有则使用创建日期）
            if (task.getStartDate() != null) {
                ganttItem.put("start", sdf.format(task.getStartDate()));
            } else if (task.getCreatedAt() != null) {
                ganttItem.put("start", sdf.format(task.getCreatedAt()));
            }

            // 设置结束日期（优先使用完成日期，如果没有则使用截止日期）
            if (task.getCompletedAt() != null) {
                ganttItem.put("end", sdf.format(task.getCompletedAt()));
            } else if (task.getDeadline() != null) {
                ganttItem.put("end", sdf.format(task.getDeadline()));
            }

            // 设置依赖关系
            if (task.getParentTaskId() != null) {
                ganttItem.put("dependencies", task.getParentTaskId());
            }

            // 设置负责人
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                StringBuilder assigneeNames = new StringBuilder();
                for (int i = 0; i < task.getAssignees().size(); i++) {
                    assigneeNames.append(task.getAssignees().get(i).getNickname());
                    if (i < task.getAssignees().size() - 1) {
                        assigneeNames.append(", ");
                    }
                }
                ganttItem.put("assignees", assigneeNames.toString());
            } else {
                ganttItem.put("assignees", task.getCreatorName());
            }

            ganttData.add(ganttItem);
        }

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("tasks", ganttData);
        JsonUtil.sendSuccess(response, "获取成功", responseData);
    }
}
