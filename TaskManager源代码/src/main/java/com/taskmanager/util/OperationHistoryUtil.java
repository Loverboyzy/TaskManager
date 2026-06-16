package com.taskmanager.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.taskmanager.dao.OperationHistoryDAO;
import com.taskmanager.model.OperationHistory;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 操作历史记录工具类
 * 方便在各个Servlet中记录操作历史
 */
public class OperationHistoryUtil {

    private static OperationHistoryDAO operationHistoryDAO = new OperationHistoryDAO();
    private static Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();

    /**
     * 记录创建操作
     */
    public static void recordCreateOperation(HttpServletRequest request, String resourceType,
                                            Integer resourceId, Object newValue) {
        UserSessionInfo user = getUserFromSession(request);
        if (user == null) return;

        OperationHistory history = new OperationHistory(
            user.getUserId(),
            "CREATE",
            resourceType,
            resourceId,
            null,
            gson.toJson(newValue)
        );

        operationHistoryDAO.createOperationHistory(history);
    }

    /**
     * 记录更新操作
     */
    public static void recordUpdateOperation(HttpServletRequest request, String resourceType,
                                            Integer resourceId, Object oldValue, Object newValue) {
        UserSessionInfo user = getUserFromSession(request);
        if (user == null) return;

        OperationHistory history = new OperationHistory(
            user.getUserId(),
            "UPDATE",
            resourceType,
            resourceId,
            gson.toJson(oldValue),
            gson.toJson(newValue)
        );

        operationHistoryDAO.createOperationHistory(history);
    }

    /**
     * 记录删除操作
     */
    public static void recordDeleteOperation(HttpServletRequest request, String resourceType,
                                            Integer resourceId, Object oldValue) {
        UserSessionInfo user = getUserFromSession(request);
        if (user == null) return;

        OperationHistory history = new OperationHistory(
            user.getUserId(),
            "DELETE",
            resourceType,
            resourceId,
            gson.toJson(oldValue),
            null
        );

        operationHistoryDAO.createOperationHistory(history);
    }

    /**
     * 异步记录操作（避免影响主业务流程）
     */
    public static void recordOperationAsync(OperationHistory history) {
        new Thread(() -> {
            try {
                operationHistoryDAO.createOperationHistory(history);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * 从Session中获取用户信息
     */
    private static UserSessionInfo getUserFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;

        Object userObj = session.getAttribute("user");
        if (userObj == null) return null;

        // 根据实际的User类型进行处理
        if (userObj instanceof com.taskmanager.model.User) {
            com.taskmanager.model.User user = (com.taskmanager.model.User) userObj;
            return new UserSessionInfo(user.getUserId(), user.getNickname());
        }

        return null;
    }

    /**
     * 会话中的用户信息
     */
    private static class UserSessionInfo {
        private Integer userId;
        private String nickname;

        public UserSessionInfo(Integer userId, String nickname) {
            this.userId = userId;
            this.nickname = nickname;
        }

        public Integer getUserId() {
            return userId;
        }

        public String getNickname() {
            return nickname;
        }
    }
}