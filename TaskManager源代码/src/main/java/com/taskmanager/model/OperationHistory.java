package com.taskmanager.model;

import java.util.Date;

/**
 * 操作历史记录模型
 * 用于记录用户的操作，支持撤销功能
 */
public class OperationHistory {
    private Integer historyId;
    private Integer userId;
    private String operationType; // CREATE, UPDATE, DELETE
    private String resourceType;  // TASK, TAG, COMMENT, ATTACHMENT
    private Integer resourceId;
    private String oldValue;      // JSON格式的旧值
    private String newValue;      // JSON格式的新值
    private Date createdAt;
    private Boolean isUndone;     // 是否已撤销

    public OperationHistory() {}

    public OperationHistory(Integer userId, String operationType, String resourceType,
                           Integer resourceId, String oldValue, String newValue) {
        this.userId = userId;
        this.operationType = operationType;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.createdAt = new Date();
        this.isUndone = false;
    }

    // Getters and Setters
    public Integer getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Integer historyId) {
        this.historyId = historyId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public Integer getResourceId() {
        return resourceId;
    }

    public void setResourceId(Integer resourceId) {
        this.resourceId = resourceId;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsUndone() {
        return isUndone;
    }

    public void setIsUndone(Boolean isUndone) {
        this.isUndone = isUndone;
    }

    @Override
    public String toString() {
        return "OperationHistory{" +
                "historyId=" + historyId +
                ", userId=" + userId +
                ", operationType='" + operationType + '\'' +
                ", resourceType='" + resourceType + '\'' +
                ", resourceId=" + resourceId +
                ", createdAt=" + createdAt +
                ", isUndone=" + isUndone +
                '}';
    }
}