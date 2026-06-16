package com.taskmanager.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.taskmanager.dao.OperationHistoryDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.OperationHistory;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作历史控制器
 * 处理撤销操作相关的请求
 */
@WebServlet("/api/operation-history/*")
public class OperationHistoryServlet extends HttpServlet {

    private OperationHistoryDAO operationHistoryDAO;
    private TaskDAO taskDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        operationHistoryDAO = new OperationHistoryDAO();
        taskDAO = new TaskDAO();
        gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            sendErrorResponse(response, 401, "请先登录");
            return;
        }

        try {
            if ("/list".equals(pathInfo)) {
                getOperationHistoryList(request, response, user);
            } else if ("/undoable".equals(pathInfo)) {
                getUndoableOperations(request, response, user);
            } else {
                sendErrorResponse(response, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            sendErrorResponse(response, 401, "请先登录");
            return;
        }

        try {
            if ("/undo".equals(pathInfo)) {
                undoOperation(request, response, user);
            } else {
                sendErrorResponse(response, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "服务器内部错误");
        }
    }

    /**
     * 获取操作历史列表
     */
    private void getOperationHistoryList(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        int limit = 20; // 默认获取最近20条记录
        String limitParam = request.getParameter("limit");
        if (limitParam != null) {
            try {
                limit = Integer.parseInt(limitParam);
                limit = Math.min(limit, 100); // 最多100条
            } catch (NumberFormatException e) {
                // 使用默认值
            }
        }

        List<OperationHistory> histories = operationHistoryDAO.getRecentOperationsByUserId(user.getUserId(), limit);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", histories);

        sendJsonResponse(response, result);
    }

    /**
     * 获取可撤销的操作列表
     */
    private void getUndoableOperations(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        List<OperationHistory> histories = operationHistoryDAO.getUndoableOperationsByUserId(user.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", histories);

        sendJsonResponse(response, result);
    }

    /**
     * 执行撤销操作
     */
    private void undoOperation(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        Integer historyId = null;
        try {
            historyId = Integer.parseInt(request.getParameter("historyId"));
        } catch (NumberFormatException e) {
            sendErrorResponse(response, 400, "无效的历史记录ID");
            return;
        }

        // 检查操作是否可以撤销
        if (!operationHistoryDAO.isUndoable(historyId)) {
            sendErrorResponse(response, 400, "该操作无法撤销或已超过撤销时限");
            return;
        }

        // 获取操作历史
        List<OperationHistory> histories = operationHistoryDAO.getHistoryByResource("TASK", null);
        OperationHistory targetHistory = null;
        for (OperationHistory history : histories) {
            if (history.getHistoryId().equals(historyId)) {
                targetHistory = history;
                break;
            }
        }

        if (targetHistory == null) {
            sendErrorResponse(response, 404, "未找到指定的操作记录");
            return;
        }

        // 检查操作是否属于当前用户
        if (!targetHistory.getUserId().equals(user.getUserId())) {
            sendErrorResponse(response, 403, "无权撤销其他用户的操作");
            return;
        }

        boolean success = false;
        String message = "";

        // 根据操作类型执行撤销
        try {
            if ("CREATE".equals(targetHistory.getOperationType())) {
                // 撤销创建：删除创建的资源
                if ("TASK".equals(targetHistory.getResourceType())) {
                    success = taskDAO.delete(targetHistory.getResourceId());
                    message = success ? "已撤销任务创建" : "撤销失败";
                }
            } else if ("UPDATE".equals(targetHistory.getOperationType())) {
                // 撤销更新：恢复旧值
                if ("TASK".equals(targetHistory.getResourceType()) && targetHistory.getOldValue() != null) {
                    Task oldTask = gson.fromJson(targetHistory.getOldValue(), Task.class);
                    success = taskDAO.update(oldTask);
                    message = success ? "已恢复任务信息" : "恢复失败";
                }
            } else if ("DELETE".equals(targetHistory.getOperationType())) {
                // 撤销删除：恢复删除的资源
                if ("TASK".equals(targetHistory.getResourceType())) {
                    success = taskDAO.restore(targetHistory.getResourceId());
                    message = success ? "已恢复已删除的任务" : "恢复失败";
                }
            }

            if (success) {
                // 标记操作为已撤销
                operationHistoryDAO.markAsUndone(historyId);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", message);

                sendJsonResponse(response, result);
            } else {
                sendErrorResponse(response, 500, message);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "撤销操作失败：" + e.getMessage());
        }
    }

    /**
     * 发送JSON响应
     */
    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(data));
        out.flush();
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(errorResponse));
        out.flush();
    }
}