<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>看板视图 - 任务管理系统</title>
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
                <a href="kanban.jsp" class="navbar-item active">看板视图</a>
                <a href="statistics.jsp" class="navbar-item">统计分析</a>
                <a href="notifications.jsp" class="navbar-item">
                    通知中心 <span id="notificationBadge" class="unread-badge" style="display:none;">0</span>
                </a>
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
        <div class="kanban-container">
            <div class="kanban-header">
                <h2>任务看板</h2>
                <div class="kanban-filters">
                    <select id="priorityFilter" class="filter-select">
                        <option value="">所有优先级</option>
                        <option value="high">高优先级</option>
                        <option value="medium">中优先级</option>
                        <option value="low">低优先级</option>
                    </select>
                    <input type="text" id="searchInput" class="search-input" placeholder="搜索任务...">
                    <button class="btn btn-primary" onclick="showCreateTaskModal()">+ 新建任务</button>
                </div>
            </div>

            <!-- 看板列 -->
            <div class="kanban-board">
                <!-- 待处理列 -->
                <div class="kanban-column" data-status="pending">
                    <div class="column-header">
                        <h3>待处理</h3>
                        <span class="task-count" id="pendingCount">0</span>
                    </div>
                    <div class="column-content" id="pendingColumn" ondrop="drop(event)" ondragover="allowDrop(event)">
                        <!-- 任务卡片将在这里动态生成 -->
                    </div>
                </div>

                <!-- 进行中列 -->
                <div class="kanban-column" data-status="in_progress">
                    <div class="column-header">
                        <h3>进行中</h3>
                        <span class="task-count" id="inProgressCount">0</span>
                    </div>
                    <div class="column-content" id="inProgressColumn" ondrop="drop(event)" ondragover="allowDrop(event)">
                        <!-- 任务卡片将在这里动态生成 -->
                    </div>
                </div>

                <!-- 已完成列 -->
                <div class="kanban-column" data-status="completed">
                    <div class="column-header">
                        <h3>已完成</h3>
                        <span class="task-count" id="completedCount">0</span>
                    </div>
                    <div class="column-content" id="completedColumn" ondrop="drop(event)" ondragover="allowDrop(event)">
                        <!-- 任务卡片将在这里动态生成 -->
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- 创建任务模态框 -->
    <div id="createTaskModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>创建新任务</h2>
                <span class="close" onclick="closeCreateTaskModal()">&times;</span>
            </div>
            <form id="createTaskForm">
                <div class="form-group">
                    <label for="title">任务标题 *</label>
                    <input type="text" id="title" name="title" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="description">任务描述</label>
                    <textarea id="description" name="description" class="form-control" rows="4"></textarea>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="priority">优先级</label>
                        <select id="priority" name="priority" class="form-control">
                            <option value="low">低</option>
                            <option value="medium" selected>中</option>
                            <option value="high">高</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="deadline">截止日期</label>
                        <input type="datetime-local" id="deadline" name="deadline" class="form-control">
                    </div>
                </div>
                <div class="form-group">
                    <label for="assignees">负责人</label>
                    <select id="assignees" name="assignees" class="form-control" multiple>
                        <!-- 动态加载用户列表 -->
                    </select>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeCreateTaskModal()">取消</button>
                    <button type="submit" class="btn btn-primary">创建</button>
                </div>
            </form>
        </div>
    </div>

    <!-- 任务详情模态框 -->
    <div id="taskDetailModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2 id="detailTitle">任务详情</h2>
                <span class="close" onclick="closeTaskDetailModal()">&times;</span>
            </div>
            <div class="modal-body" id="taskDetailContent">
                <!-- 任务详情将在这里动态加载 -->
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" onclick="closeTaskDetailModal()">关闭</button>
                <button type="button" class="btn btn-primary" onclick="editTask()">编辑</button>
            </div>
        </div>
    </div>

    <script src="../js/main.js" charset="UTF-8"></script>
    <script src="../js/kanban.js" charset="UTF-8"></script>
</body>
</html>
