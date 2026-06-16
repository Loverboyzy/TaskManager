package com.taskmanager.servlet;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.taskmanager.dao.TagDAO;
import com.taskmanager.model.Tag;
import com.taskmanager.model.User;
import com.taskmanager.util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

/**
 * 标签管理Servlet
 */
@WebServlet("/tag/*")
@MultipartConfig
public class TagServlet extends HttpServlet {
    private TagDAO tagDAO = new TagDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/list":
                listTags(request, response);
                break;
            case "/my":
                getMyTags(request, response);
                break;
            case "/task":
                getTagsByTaskId(request, response);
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
                createTag(request, response);
                break;
            case "/update":
                updateTag(request, response);
                break;
            case "/delete":
                deleteTag(request, response);
                break;
            case "/add-to-task":
                addTagToTask(request, response);
                break;
            case "/remove-from-task":
                removeTagFromTask(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 创建标签
     */
    private void createTag(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");

        // 支持JSON和form两种格式
        String tagName = request.getParameter("tagName");
        String color = request.getParameter("color");

        // 如果参数为空，尝试从JSON读取
        if (tagName == null) {
            try {
                JsonObject json = readJsonBody(request);
                if (json != null) {
                    if (json.has("name")) {
                        tagName = json.get("name").getAsString();
                    } else if (json.has("tagName")) {
                        tagName = json.get("tagName").getAsString();
                    }
                    if (json.has("color")) {
                        color = json.get("color").getAsString();
                    }
                }
            } catch (Exception e) {
                System.err.println("解析JSON失败: " + e.getMessage());
            }
        }

        // 验证必填字段
        if (tagName == null || tagName.trim().isEmpty()) {
            JsonUtil.sendError(response, "标签名称不能为空");
            return;
        }

        // 检查标签名称是否已存在
        Tag existingTag = tagDAO.findByTagName(tagName.trim());
        if (existingTag != null) {
            JsonUtil.sendError(response, "标签名称已存在，请使用其他名称");
            return;
        }

        // 创建标签对象
        Tag tag = new Tag();
        tag.setTagName(tagName.trim());
        tag.setColor(color != null ? color : "#3498db");
        tag.setCreatorId(currentUser.getUserId());

        if (tagDAO.insert(tag)) {
            JsonUtil.sendSuccess(response, "标签创建成功", tag);
        } else {
            JsonUtil.sendError(response, "标签创建失败");
        }
    }

    /**
     * 更新标签
     */
    private void updateTag(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String tagIdStr = request.getParameter("tagId");
        String tagName = request.getParameter("tagName");
        String color = request.getParameter("color");

        // 如果参数为空，尝试从JSON读取
        if (tagIdStr == null) {
            try {
                JsonObject json = readJsonBody(request);
                if (json != null) {
                    if (json.has("tagId")) {
                        tagIdStr = json.get("tagId").getAsString();
                    }
                    if (json.has("name")) {
                        tagName = json.get("name").getAsString();
                    } else if (json.has("tagName")) {
                        tagName = json.get("tagName").getAsString();
                    }
                    if (json.has("color")) {
                        color = json.get("color").getAsString();
                    }
                }
            } catch (Exception e) {
                System.err.println("解析JSON失败: " + e.getMessage());
            }
        }

        // 验证必填字段
        if (tagIdStr == null) {
            JsonUtil.sendError(response, "标签ID不能为空");
            return;
        }

        try {
            int tagId = Integer.parseInt(tagIdStr);
            Tag tag = tagDAO.findById(tagId);
            if (tag == null) {
                JsonUtil.sendError(response, "标签不存在");
                return;
            }

            // 更新字段
            if (tagName != null && !tagName.trim().isEmpty()) {
                tag.setTagName(tagName);
            }

            if (color != null) {
                tag.setColor(color);
            }

            if (tagDAO.update(tag)) {
                JsonUtil.sendSuccess(response, "标签更新成功");
            } else {
                JsonUtil.sendError(response, "标签更新失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "标签ID格式错误");
        }
    }

    /**
     * 删除标签
     */
    private void deleteTag(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        String tagIdStr = request.getParameter("tagId");

        // 如果参数为空，尝试从JSON读取
        if (tagIdStr == null) {
            try {
                JsonObject json = readJsonBody(request);
                if (json != null && json.has("tagId")) {
                    tagIdStr = json.get("tagId").getAsString();
                }
            } catch (Exception e) {
                System.err.println("解析JSON失败: " + e.getMessage());
            }
        }

        if (tagIdStr == null) {
            JsonUtil.sendError(response, "标签ID不能为空");
            return;
        }

        try {
            int tagId = Integer.parseInt(tagIdStr);
            if (tagDAO.delete(tagId)) {
                JsonUtil.sendSuccess(response, "标签删除成功");
            } else {
                JsonUtil.sendError(response, "标签删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "标签ID格式错误");
        }
    }

    /**
     * 获取所有标签
     */
    private void listTags(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<Tag> tags = tagDAO.findAll();
        JsonUtil.sendSuccess(response, "获取成功", tags);
    }

    /**
     * 获取当前用户创建的标签
     */
    private void getMyTags(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        List<Tag> tags = tagDAO.findByCreatorId(currentUser.getUserId());
        JsonUtil.sendSuccess(response, "获取成功", tags);
    }

    /**
     * 获取任务的所有标签
     */
    private void getTagsByTaskId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 支持 taskId 和 id 两种参数名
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
            List<Tag> tags = tagDAO.getTagsByTaskId(taskId);
            JsonUtil.sendSuccess(response, "获取成功", tags);
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 为任务添加标签
     */
    private void addTagToTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 支持JSON和form两种格式
        String taskIdStr = request.getParameter("taskId");
        String tagIdStr = request.getParameter("tagId");

        // 如果参数为空，尝试从JSON读取
        if (taskIdStr == null || tagIdStr == null) {
            try {
                JsonObject json = readJsonBody(request);
                if (json != null) {
                    if (json.has("taskId")) {
                        taskIdStr = json.get("taskId").getAsString();
                    }
                    if (json.has("tagId")) {
                        tagIdStr = json.get("tagId").getAsString();
                    }
                }
            } catch (Exception e) {
                System.err.println("解析JSON失败: " + e.getMessage());
            }
        }

        if (taskIdStr == null || tagIdStr == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            int tagId = Integer.parseInt(tagIdStr);
            if (tagDAO.addTagToTask(taskId, tagId)) {
                JsonUtil.sendSuccess(response, "标签添加成功");
            } else {
                JsonUtil.sendError(response, "标签添加失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        }
    }

    /**
     * 从任务中移除标签
     */
    private void removeTagFromTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 支持JSON和form两种格式
        String taskIdStr = request.getParameter("taskId");
        String tagIdStr = request.getParameter("tagId");

        // 如果参数为空，尝试从JSON读取
        if (taskIdStr == null || tagIdStr == null) {
            try {
                JsonObject json = readJsonBody(request);
                if (json != null) {
                    if (json.has("taskId")) {
                        taskIdStr = json.get("taskId").getAsString();
                    }
                    if (json.has("tagId")) {
                        tagIdStr = json.get("tagId").getAsString();
                    }
                }
            } catch (Exception e) {
                System.err.println("解析JSON失败: " + e.getMessage());
            }
        }

        if (taskIdStr == null || tagIdStr == null) {
            JsonUtil.sendError(response, "参数不完整");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            int tagId = Integer.parseInt(tagIdStr);
            if (tagDAO.removeTagFromTask(taskId, tagId)) {
                JsonUtil.sendSuccess(response, "标签移除成功");
            } else {
                JsonUtil.sendError(response, "标签移除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "参数格式错误");
        }
    }

    /**
     * 读取JSON请求体
     */
    private JsonObject readJsonBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String jsonString = sb.toString();
        if (jsonString != null && !jsonString.isEmpty()) {
            return JsonParser.parseString(jsonString).getAsJsonObject();
        }
        return null;
    }
}