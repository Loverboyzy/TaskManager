package com.taskmanager.model;

import java.util.Date;

/**
 * 通知实体类
 */
public class Notification {
    private Integer notificationId;
    private Integer userId;
    private String type; // deadline, mention, status_change, assignment
    private String title;
    private String content;
    private Integer relatedTaskId;
    private Boolean isRead;
    private Date createdAt;

    // 扩展字段
    private String taskTitle;

    public Notification() {
    }

    public Notification(Integer userId, String type, String title,
                       String content, Integer relatedTaskId) {
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.relatedTaskId = relatedTaskId;
        this.isRead = false;
    }

    public Integer getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Integer notificationId) {
        this.notificationId = notificationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRelatedTaskId() {
        return relatedTaskId;
    }

    public void setRelatedTaskId(Integer relatedTaskId) {
        this.relatedTaskId = relatedTaskId;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }
}
