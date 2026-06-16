package com.taskmanager.servlet;

import com.taskmanager.dao.AttachmentDAO;
import com.taskmanager.model.Attachment;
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
 * 附件管理Servlet
 * 注：文件上传功能暂时禁用，仅保留接口结构
 */
@WebServlet("/attachment/*")
public class AttachmentServlet extends HttpServlet {
    private AttachmentDAO attachmentDAO = new AttachmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/list":
                getAttachmentsByTask(request, response);
                break;
            case "/download":
                // 文件下载功能暂时禁用
                JsonUtil.sendError(response, "文件下载功能暂时不可用");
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
            case "/upload":
                // 文件上传功能暂时禁用
                JsonUtil.sendError(response, "文件上传功能暂时不可用");
                break;
            case "/delete":
                deleteAttachment(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 获取任务的附件列表
     */
    private void getAttachmentsByTask(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String taskIdStr = request.getParameter("taskId");

        if (taskIdStr == null) {
            JsonUtil.sendError(response, "任务ID不能为空");
            return;
        }

        try {
            int taskId = Integer.parseInt(taskIdStr);
            List<Attachment> attachments = attachmentDAO.findByTaskId(taskId);
            JsonUtil.sendSuccess(response, "获取成功", attachments);
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "任务ID格式错误");
        }
    }

    /**
     * 删除附件
     */
    private void deleteAttachment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            JsonUtil.sendError(response, "未登录");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        String attachmentIdStr = request.getParameter("attachmentId");

        if (attachmentIdStr == null) {
            JsonUtil.sendError(response, "附件ID不能为空");
            return;
        }

        try {
            int attachmentId = Integer.parseInt(attachmentIdStr);
            Attachment attachment = attachmentDAO.findById(attachmentId);

            if (attachment == null) {
                JsonUtil.sendError(response, "附件不存在");
                return;
            }

            // 验证权限:只能删除自己上传的,或者管理员可以删除任何附件
            boolean canDelete = attachment.getUploaderId().equals(currentUser.getUserId()) ||
                              "admin".equals(currentUser.getRole());

            if (!canDelete) {
                JsonUtil.sendError(response, "无权删除此附件");
                return;
            }

            // 删除数据库记录（文件删除功能暂时禁用）
            if (attachmentDAO.delete(attachmentId)) {
                JsonUtil.sendSuccess(response, "附件删除成功");
            } else {
                JsonUtil.sendError(response, "附件删除失败");
            }
        } catch (NumberFormatException e) {
            JsonUtil.sendError(response, "附件ID格式错误");
        }
    }
}
