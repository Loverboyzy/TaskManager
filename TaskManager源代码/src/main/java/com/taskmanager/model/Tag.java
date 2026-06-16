package com.taskmanager.model;

import java.util.Date;

/**
 * 标签实体类
 */
public class Tag {
    private Integer tagId;
    private String tagName;
    private String color;
    private Integer creatorId;
    private Date createdAt;
    private Integer usageCount; // 标签使用次数

    public Tag() {
    }

    public Tag(String tagName, String color, Integer creatorId) {
        this.tagName = tagName;
        this.color = color;
        this.creatorId = creatorId;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    /**
     * 获取标签名称（与tagName相同，为JSP兼容性提供）
     */
    public String getName() {
        return tagName;
    }

    /**
     * 设置标签名称（与tagName相同，为JSP兼容性提供）
     */
    public void setName(String name) {
        this.tagName = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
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

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
}
