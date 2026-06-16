package com.taskmanager.servlet;

import com.taskmanager.dao.TaskTemplateDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.TaskTemplate;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 任务模板Servlet - 处理模板的增删改查和使用
 */
@WebServlet("/template/*")
public class TemplateServlet extends HttpServlet {
    private TaskTemplateDAO templateDAO = new TaskTemplateDAO();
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
                getTemplateList(request, response);
                break;
            case "/detail":
                getTemplateDetail(request, response);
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
                createTemplate(request, response);
                break;
            case "/update":
                updateTemplate(request, response);
                break;
            case "/delete":
                deleteTemplate(request, response);
                break;
            case "/use":
                useTemplate(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取模板列表
     */
    private void getTemplateList(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        try {
            List<TaskTemplate> templates = templateDAO.findAll();
            JsonUtil.sendSuccess(response, "获取成功", templates);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "获取模板列表失败");
        }
    }

    /**
     * 获取模板详情
     * 支持templateId和id两种参数名(向后兼容)
     */
    private void getTemplateDetail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        // 优先使用templateId参数,如果不存在则使用id参数(向后兼容)
        String idStr = request.getParameter("templateId");
        if (idStr == null) {
            idStr = request.getParameter("id");
        }

        if (idStr == null || idStr.isEmpty()) {
            JsonUtil.sendError(response, "模板ID不能为空");
            return;
        }

        try {
            int templateId = Integer.parseInt(idStr);
            TaskTemplate template = templateDAO.findById(templateId);

            if (template == null) {
                JsonUtil.sendError(response, "模板不存在");
                return;
            }

            JsonUtil.sendSuccess(response, "获取成功", template);
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "模板ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "获取模板详情失败");
        }
    }

    /**
     * 创建模板
     */
    private void createTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User user = (User) session.getAttribute("user");

        String templateName = request.getParameter("templateName");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");
        String estimatedDaysStr = request.getParameter("estimatedDays");

        if (templateName == null || templateName.trim().isEmpty()) {
            JsonUtil.sendError(response, "模板名称不能为空");
            return;
        }
        if (title == null || title.trim().isEmpty()) {
            JsonUtil.sendError(response, "任务标题不能为空");
            return;
        }

        try {
            Integer estimatedDays = null;
            if (estimatedDaysStr != null && !estimatedDaysStr.trim().isEmpty()) {
                estimatedDays = Integer.parseInt(estimatedDaysStr);
            }

            TaskTemplate template = new TaskTemplate();
            template.setTemplateName(templateName);
            template.setTitle(title);
            template.setDescription(description);
            template.setPriority(priority != null ? priority : "medium");
            template.setEstimatedDays(estimatedDays);
            template.setCreatorId(user.getUserId());

            boolean success = templateDAO.create(template);

            if (success) {
                JsonUtil.sendSuccess(response, "创建模板成功");
            } else {
                JsonUtil.sendError(response, "创建模板失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "预计天数格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "创建模板失败");
        }
    }

    /**
     * 更新模板
     */
    private void updateTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String idStr = request.getParameter("templateId");
        String templateName = request.getParameter("templateName");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");
        String estimatedDaysStr = request.getParameter("estimatedDays");

        if (idStr == null || idStr.isEmpty()) {
            JsonUtil.sendError(response, "模板ID不能为空");
            return;
        }
        if (templateName == null || templateName.trim().isEmpty()) {
            JsonUtil.sendError(response, "模板名称不能为空");
            return;
        }
        if (title == null || title.trim().isEmpty()) {
            JsonUtil.sendError(response, "任务标题不能为空");
            return;
        }

        try {
            int templateId = Integer.parseInt(idStr);
            Integer estimatedDays = null;
            if (estimatedDaysStr != null && !estimatedDaysStr.trim().isEmpty()) {
                estimatedDays = Integer.parseInt(estimatedDaysStr);
            }

            TaskTemplate template = new TaskTemplate();
            template.setTemplateId(templateId);
            template.setTemplateName(templateName);
            template.setTitle(title);
            template.setDescription(description);
            template.setPriority(priority != null ? priority : "medium");
            template.setEstimatedDays(estimatedDays);

            boolean success = templateDAO.update(template);

            if (success) {
                JsonUtil.sendSuccess(response, "更新模板成功");
            } else {
                JsonUtil.sendError(response, "更新模板失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "更新模板失败");
        }
    }

    /**
     * 删除模板
     */
    private void deleteTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String idStr = request.getParameter("templateId");
        if (idStr == null || idStr.isEmpty()) {
            JsonUtil.sendError(response, "模板ID不能为空");
            return;
        }

        try {
            int templateId = Integer.parseInt(idStr);
            boolean success = templateDAO.delete(templateId);

            if (success) {
                JsonUtil.sendSuccess(response, "删除模板成功");
            } else {
                JsonUtil.sendError(response, "删除模板失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "模板ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "删除模板失败");
        }
    }

    /**
     * 使用模板创建任务
     */
    private void useTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User user = (User) session.getAttribute("user");

        String idStr = request.getParameter("templateId");
        String assigneesStr = request.getParameter("assignees");

        if (idStr == null || idStr.isEmpty()) {
            JsonUtil.sendError(response, "模板ID不能为空");
            return;
        }

        try {
            int templateId = Integer.parseInt(idStr);
            TaskTemplate template = templateDAO.findById(templateId);

            if (template == null) {
                JsonUtil.sendError(response, "模板不存在");
                return;
            }

            // 根据模板创建任务
            Task task = new Task();
            task.setTitle(template.getTitle());
            task.setDescription(template.getDescription());
            task.setPriority(template.getPriority());
            task.setStatus("pending");
            task.setCreatorId(user.getUserId());

            // 计算截止日期
            if (template.getEstimatedDays() != null) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, template.getEstimatedDays());
                task.setDeadline(cal.getTime());
            }

            // 插入任务
            boolean success = taskDAO.insert(task);

            if (success && task.getTaskId() != null) {
                // 如果有负责人,添加负责人
                if (assigneesStr != null && !assigneesStr.isEmpty()) {
                    String[] assigneeIds = assigneesStr.split(",");
                    for (String assigneeIdStr : assigneeIds) {
                        try {
                            int assigneeId = Integer.parseInt(assigneeIdStr.trim());
                            taskDAO.assignTask(task.getTaskId(), assigneeId);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }

                JsonUtil.sendSuccess(response, "任务创建成功", task.getTaskId());
            } else {
                JsonUtil.sendError(response, "任务创建失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "模板ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(response, "使用模板创建任务失败");
        }
    }
}
