package com.taskmanager.servlet;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.TagDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务管理Servlet
 */
@WebServlet("/task/*")
@MultipartConfig
public class TaskServlet extends HttpServlet {
    private TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/list":
                listTasks(request, response);
                break;
            case "/my":
                getMyTasks(request, response);
                break;
            case "/detail":
                getTaskDetail(request, response);
                break;
            case "/statistics":
                getStatistics(request, response);
                break;
            case "/search":
                searchTasks(request, response);
                break;
            case "/urgent":
                getUrgentTasks(request, response);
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
                createTask(request, response);
                break;
            case "/update":
                updateTask(request, response);
                break;
            case "/delete":
                deleteTask(request, response);
                break;
            case "/updateStatus":
                updateStatus(request, response);
                break;
            case "/assign":
                assignTask(request, response);
                break;
            case "/batchUpdate":
                batchUpdateStatus(request, response);
                break;
            case "/batchDelete":
                batchDeleteTasks(request, response);
                break;
            case "/restore":
                restoreTask(request, response);
                break;
            case "/batchRestore":
                batchRestoreTasks(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 创建任务
     */
    private void createTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        System.out.println("\n========== 创建任务请求开始 ==========");
        System.out.println("Content-Type: " + request.getContentType());

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");
        String startDateStr = request.getParameter("startDate");
        String deadlineStr = request.getParameter("deadline");
        String parentTaskIdStr = request.getParameter("parentTaskId");

        // 验证必填字段
        if (title == null || title.trim().isEmpty()) {
            JsonUtil.sendError(response, "任务标题不能为空");
            return;
        }

        // 创建任务对象
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setCreatorId(currentUser.getUserId());
        task.setPriority(priority != null ? priority : "medium");
        task.setStatus("pending");

        // 解析开始日期
        if (startDateStr != null && !startDateStr.trim().isEmpty()) {
            try {
                // 支持多种日期格式
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm");

                Date startDate = null;

                // 尝试第一种格式
                try {
                    startDate = sdf1.parse(startDateStr);
                } catch (ParseException e1) {
                    // 尝试第二种格式
                    try {
                        startDate = sdf2.parse(startDateStr);
                    } catch (ParseException e2) {
                        // 尝试第三种格式
                        startDate = sdf3.parse(startDateStr);
                    }
                }

                task.setStartDate(startDate);
            } catch (ParseException e) {
                JsonUtil.sendError(response, "开始日期格式错误");
                return;
            }
        }

        // 解析截止日期
        if (deadlineStr != null && !deadlineStr.trim().isEmpty()) {
            try {
                // 支持多种日期格式
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm");

                Date deadline = null;

                // 尝试第一种格式
                try {
                    deadline = sdf1.parse(deadlineStr);
                } catch (ParseException e1) {
                    // 尝试第二种格式
                    try {
                        deadline = sdf2.parse(deadlineStr);
                    } catch (ParseException e2) {
                        // 尝试第三种格式
                        deadline = sdf3.parse(deadlineStr);
                    }
                }

                task.setDeadline(deadline);
            } catch (ParseException e) {
                JsonUtil.sendError(response, "截止日期格式错误");
                return;
            }
        }

        // 设置前置任务
        if (parentTaskIdStr != null && !parentTaskIdStr.trim().isEmpty()) {
            try {
                task.setParentTaskId(Integer.parseInt(parentTaskIdStr));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }

        // 插入数据库
        System.out.println("准备插入任务到数据库...");
        if (taskDAO.insert(task)) {
            System.out.println("任务插入成功！任务ID: " + task.getTaskId());

            // 将任务分配给创建者自己
            taskDAO.assignTask(task.getTaskId(), currentUser.getUserId());

            // 如果有其他负责人参数，也分配任务
            String assigneeIds = request.getParameter("assignees");
            if (assigneeIds != null && !assigneeIds.trim().isEmpty()) {
                String[] ids = assigneeIds.split(",");
                for (String id : ids) {
                    try {
                        taskDAO.assignTask(task.getTaskId(), Integer.parseInt(id.trim()));
                    } catch (NumberFormatException e) {
                        // 忽略无效ID
                    }
                }
            }

            // 处理标签参数
            System.out.println("========== 开始处理标签参数 ==========");
            System.out.println("任务ID: " + task.getTaskId());
            String[] tagIds = request.getParameterValues("tags");
            System.out.println("接收到的标签参数: " + java.util.Arrays.toString(tagIds));

            if (tagIds != null && tagIds.length > 0) {
                System.out.println("标签数组长度: " + tagIds.length);
                TagDAO tagDAO = new TagDAO();
                int successCount = 0;
                for (String tagIdStr : tagIds) {
                    try {
                        int tagId = Integer.parseInt(tagIdStr);
                        System.out.println("尝试添加标签 - 任务ID: " + task.getTaskId() + ", 标签ID: " + tagId);
                        boolean result = tagDAO.addTagToTask(task.getTaskId(), tagId);
                        System.out.println("添加标签结果: " + (result ? "成功" : "失败"));
                        if (result) {
                            successCount++;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("标签ID格式错误: " + tagIdStr);
                    }
                }
                System.out.println("标签添加完成，成功: " + successCount + "/" + tagIds.length);
            } else {
                System.out.println("没有接收到标签参数或标签数组为空");
            }
            System.out.println("========== 标签处理结束 ==========");

            JsonUtil.sendSuccess(response, "任务创建成功", task.getTaskId());
        } else {
            JsonUtil.sendError(response, "任务创建失败");
        }
    }

    /**
     * 更新任务
     */
    private void updateTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String taskIdStr = request.getParameter("taskId");
        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            Task task = taskDAO.findById(taskId);
            if (task == null) {
                JsonUtil.sendError(response, "任务不存在");
                return;
            }

            // 更新字段
        String title = request.getParameter("title");
        if (title != null && !title.trim().isEmpty()) {
            task.setTitle(title);
        }

        String description = request.getParameter("description");
        if (description != null) {
            task.setDescription(description);
        }

        String priority = request.getParameter("priority");
        if (priority != null) {
            task.setPriority(priority);
        }

        String deadlineStr = request.getParameter("deadline");
        if (deadlineStr != null && !deadlineStr.trim().isEmpty()) {
            try {
                // 支持多种日期格式
                SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
                SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                
                Date deadline = null;
                
                // 尝试第一种格式
                try {
                    deadline = sdf1.parse(deadlineStr);
                } catch (ParseException e1) {
                    // 尝试第二种格式
                    try {
                        deadline = sdf2.parse(deadlineStr);
                    } catch (ParseException e2) {
                        // 尝试第三种格式
                        deadline = sdf3.parse(deadlineStr);
                    }
                }
                
                task.setDeadline(deadline);
            } catch (ParseException e) {
                JsonUtil.sendError(response, "日期格式错误");
                return;
            }
        }

            if (taskDAO.update(task)) {
                // 处理标签更新
                String[] tagIds = request.getParameterValues("tags");
                if (tagIds != null) {
                    TagDAO tagDAO = new TagDAO();

                    // 先获取任务现有的标签
                    List<com.taskmanager.model.Tag> currentTags = tagDAO.getTagsByTaskId(taskId);
                    Set<Integer> currentTagIds = currentTags.stream()
                        .map(com.taskmanager.model.Tag::getTagId)
                        .collect(Collectors.toSet());

                    // 新标签ID集合
                    Set<Integer> newTagIds = new HashSet<>();
                    for (String tagIdStr : tagIds) {
                        try {
                            newTagIds.add(Integer.parseInt(tagIdStr));
                        } catch (NumberFormatException e) {
                            // 忽略无效标签ID
                        }
                    }

                    // 删除不再需要的标签
                    for (Integer currentTagId : currentTagIds) {
                        if (!newTagIds.contains(currentTagId)) {
                            tagDAO.removeTagFromTask(taskId, currentTagId);
                        }
                    }

                    // 添加新标签
                    for (Integer newTagId : newTagIds) {
                        if (!currentTagIds.contains(newTagId)) {
                            tagDAO.addTagToTask(taskId, newTagId);
                        }
                    }
                }

                JsonUtil.sendSuccess(response, "任务更新成功");
            } else {
                JsonUtil.sendError(response, "任务更新失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 删除任务
     */
    private void deleteTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String taskIdStr = request.getParameter("taskId");
        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            if (taskDAO.delete(taskId)) {
                JsonUtil.sendSuccess(response, "任务删除成功");
            } else {
                JsonUtil.sendError(response, "任务删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 更新任务状态
     */
    private void updateStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIdStr = request.getParameter("taskId");
        String status = request.getParameter("status");

        if (taskIdStr == null || status == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            if (taskDAO.updateStatus(taskId, status)) {
                JsonUtil.sendSuccess(response, "状态更新成功");
            } else {
                JsonUtil.sendError(response, "状态更新失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 分配任务
     */
    private void assignTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIdStr = request.getParameter("taskId");
        String userIdStr = request.getParameter("userId");

        if (taskIdStr == null || userIdStr == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            int userId = Integer.parseInt(userIdStr);
            if (taskDAO.assignTask(taskId, userId)) {
                JsonUtil.sendSuccess(response, "任务分配成功");
            } else {
                JsonUtil.sendError(response, "任务分配失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        }
    }

    /**
     * 批量更新状态
     */
    private void batchUpdateStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIds = request.getParameter("taskIds");
        String status = request.getParameter("status");

        if (taskIds == null || status == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        String[] ids = taskIds.split(",");
        int successCount = 0;

        for (String id : ids) {
            try {
                if (taskDAO.updateStatus(Integer.parseInt(id.trim()), status)) {
                    successCount++;
                }
            } catch (NumberFormatException e) {
                // 忽略无效ID
            }
        }

        JsonUtil.sendSuccess(response, "批量更新完成，成功" + successCount + "条", successCount);
    }

    /**
     * 获取任务列表
     */
    private void listTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String showDeletedStr = request.getParameter("showDeleted");
        boolean showDeleted = "true".equals(showDeletedStr);
        List<Task> tasks = taskDAO.findAll(showDeleted);
        JsonUtil.sendSuccess(response, "获取成功", tasks);
    }

    /**
     * 获取我的任务
     */
    private void getMyTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String status = request.getParameter("status");

        List<Task> tasks = taskDAO.findByUserId(currentUser.getUserId());
        
        // 如果有状态参数，过滤任务
        if (status != null && !status.trim().isEmpty()) {
            tasks = tasks.stream()
                        .filter(task -> status.equals(task.getStatus()))
                        .collect(Collectors.toList());
        }

        JsonUtil.sendSuccess(response, "获取成功", tasks);
    }

    /**
     * 获取任务详情
     * 支持taskId和id两种参数名(向后兼容)
     */
    private void getTaskDetail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 优先使用taskId参数,如果不存在则使用id参数(向后兼容)
        String taskIdStr = request.getParameter("taskId");
        if (taskIdStr == null) {
            taskIdStr = request.getParameter("id");
        }

        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            Task task = taskDAO.findById(taskId);
            if (task != null) {
                // 获取负责人列表
                task.setAssignees(taskDAO.getAssignees(taskId));
                JsonUtil.sendSuccess(response, "获取成功", task);
            } else {
                JsonUtil.sendError(response, "任务不存在");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 获取统计信息
     */
    private void getStatistics(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, Integer> stats = taskDAO.getStatistics();
        JsonUtil.sendSuccess(response, "获取成功", stats);
    }

    /**
     * 搜索任务
     */
    private void searchTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            JsonUtil.sendError(response, "搜索关键词不能为空");
            return;
        }

        List<Task> tasks = taskDAO.search(keyword);
        JsonUtil.sendSuccess(response, "搜索完成", tasks);
    }

    /**
     * 获取即将逾期的任务
     */
    private void getUrgentTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 这里简化处理，实际应该在DAO中实现复杂查询
        List<Task> allTasks = taskDAO.findAll();
        List<Task> urgentTasks = new java.util.ArrayList<>();

        Date now = new Date();
        long threeDays = 3 * 24 * 60 * 60 * 1000L;

        for (Task task : allTasks) {
            if (task.getDeadline() != null &&
                !"completed".equals(task.getStatus()) &&
                task.getDeadline().getTime() - now.getTime() <= threeDays &&
                task.getDeadline().getTime() > now.getTime()) {
                urgentTasks.add(task);
            }
        }

        JsonUtil.sendSuccess(response, "获取成功", urgentTasks);
    }
    
    /**
     * 批量删除任务
     */
    private void batchDeleteTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIds = request.getParameter("taskIds");
        
        if (taskIds == null || taskIds.trim().isEmpty()) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }
        
        String[] ids = taskIds.split(",");
        int successCount = 0;
        
        for (String id : ids) {
            try {
                if (taskDAO.delete(Integer.parseInt(id.trim()))) {
                    successCount++;
                }
            } catch (NumberFormatException e) {
                // 忽略无效ID
            }
        }
        
        JsonUtil.sendSuccess(response, "批量删除完成，成功" + successCount + "条", successCount);
    }
    
    /**
     * 恢复任务（撤销删除）
     */
    private void restoreTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String taskIdStr = request.getParameter("taskId");
        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            if (taskDAO.restore(taskId)) {
                JsonUtil.sendSuccess(response, "任务恢复成功");
            } else {
                JsonUtil.sendError(response, "任务恢复失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }
    
    /**
     * 批量恢复任务
     */
    private void batchRestoreTasks(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String taskIds = request.getParameter("taskIds");
        if (taskIds == null || taskIds.trim().isEmpty()) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }
        
        String[] ids = taskIds.split(",");
        int successCount = 0;
        
        for (String id : ids) {
            try {
                if (taskDAO.restore(Integer.parseInt(id.trim()))) {
                    successCount++;
                }
            } catch (NumberFormatException e) {
                // 忽略无效ID
            }
        }
        
        JsonUtil.sendSuccess(response, "批量恢复完成，成功" + successCount + "条", successCount);
    }
}
