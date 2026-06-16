package com.taskmanager.model;

import java.util.Date;

/**
 * 任务模板实体类
 */
public class TaskTemplate {
    private Integer templateId;
    private String templateName;
    private String title;
    private String description;
    private String priority;
    private Integer estimatedDays; // 预计完成天数
    private Integer creatorId;
    private Date createdAt;

    // 创建人信息
    private String creatorName;

    public TaskTemplate() {
    }

    public TaskTemplate(String templateName, String title, String description, String priority, Integer estimatedDays, Integer creatorId) {
        this.templateName = templateName;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.estimatedDays = estimatedDays;
        this.creatorId = creatorId;
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Integer getEstimatedDays() {
        return estimatedDays;
    }

    public void setEstimatedDays(Integer estimatedDays) {
        this.estimatedDays = estimatedDays;
    }

    public Integer getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Integer creatorId) {
        this.creatorId = creatorId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    @Override
    public String toString() {
        return "TaskTemplate{" +
                "templateId=" + templateId +
                ", templateName='" + templateName + '\'' +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", estimatedDays=" + estimatedDays +
                ", creatorId=" + creatorId +
                ", createdAt=" + createdAt +
                '}';
    }
}
