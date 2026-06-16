package com.taskmanager.model;

import java.util.Date;

/**
 * 评论实体类
 */
public class Comment {
    private Integer commentId;
    private Integer taskId;
    private Integer userId;
    private String content;
    private String mentionedUsers; // 被@的用户ID列表(逗号分隔)
    private Date createdAt;

    // 扩展字段
    private String username;
    private String userNickname;
    private String userAvatar;

    public Comment() {
    }

    public Comment(Integer taskId, Integer userId, String content, String mentionedUsers) {
        this.taskId = taskId;
        this.userId = userId;
        this.content = content;
        this.mentionedUsers = mentionedUsers;
    }

    public Integer getCommentId() {
        return commentId;
    }

    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMentionedUsers() {
        return mentionedUsers;
    }

    public void setMentionedUsers(String mentionedUsers) {
        this.mentionedUsers = mentionedUsers;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }
}
