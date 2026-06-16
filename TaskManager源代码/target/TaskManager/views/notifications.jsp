<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>通知中心 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
</head>
<body>
    <!-- 导航栏 -->
    <nav class="navbar">
        <div class="navbar-container">
            <div class="navbar-brand">
                <h1>任务管理系统</h1>
            </div>
            <div class="navbar-menu">
                <a href="../index.jsp" class="navbar-item">首页</a>
                <a href="task-list.jsp" class="navbar-item">任务列表</a>
                <a href="notifications.jsp" class="navbar-item active">通知中心</a>
                <button class="theme-toggle" onclick="toggleTheme()" title="切换主题">
                    <span class="theme-icon">🌙</span>
                </button>
                <div class="navbar-item dropdown">
                    <span id="userMenuBtn">
                        ${sessionScope.user.nickname}
                    </span>
                    <div class="dropdown-menu">
                        <a href="../user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <!-- 主内容区 -->
    <div class="container">
        <div class="notifications-container">
            <!-- 标题和操作 -->
            <div class="notifications-header">
                <h2>通知中心</h2>
                <div class="notifications-actions">
                    <span id="unreadCount" class="unread-badge">0</span>
                    <button class="btn btn-secondary" onclick="markAllAsRead()">全部标记为已读</button>
                </div>
            </div>

            <!-- 过滤标签 -->
            <div class="notifications-filter">
                <button class="filter-btn active" data-filter="all" onclick="filterNotifications('all')">
                    全部通知
                </button>
                <button class="filter-btn" data-filter="unread" onclick="filterNotifications('unread')">
                    未读通知
                </button>
                <button class="filter-btn" data-filter="mention" onclick="filterNotifications('mention')">
                    @提及我
                </button>
                <button class="filter-btn" data-filter="assignment" onclick="filterNotifications('assignment')">
                    任务分配
                </button>
            </div>

            <!-- 通知列表 -->
            <div id="notificationsList" class="notifications-list">
                <p class="empty-message">暂无通知</p>
            </div>
        </div>
    </div>

    <script src="../js/notifications.js" charset="UTF-8"></script>
</body>
</html>
