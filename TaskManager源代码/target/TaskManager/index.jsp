<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // 检查用户是否登录
    if (session.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>任务管理系统</title>
    <link rel="stylesheet" href="css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="css/mobile-responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="css/theme.css" charset="UTF-8">
    <script src="https://cdn.jsdelivr.net/npm/echarts@5.4.3/dist/echarts.min.js" charset="UTF-8"></script>
    <script src="js/theme.js" charset="UTF-8"></script>
    <script src="js/draft.js" charset="UTF-8"></script>
</head>
<body>
    <!-- 导航栏 -->
    <nav class="navbar">
        <div class="navbar-container">
            <div class="navbar-brand">
                <h1>任务管理系统</h1>
            </div>
            <button class="mobile-menu-btn mobile-only" onclick="toggleMobileMenu()">
                ☰
            </button>
            <div class="navbar-menu">
                <a href="index.jsp" class="navbar-item active"><i class="fas fa-home"></i> 首页</a>
                <a href="views/task-list.jsp" class="navbar-item"><i class="fas fa-list"></i> 任务列表</a>
                <a href="views/kanban.jsp" class="navbar-item"><i class="fas fa-columns"></i> 看板视图</a>
                <a href="views/statistics.jsp" class="navbar-item"><i class="fas fa-chart-bar"></i> 统计分析</a>
                <a href="views/template-list.jsp" class="navbar-item"><i class="fas fa-file-alt"></i> 任务模板</a>
                <a href="views/tag-list.jsp" class="navbar-item"><i class="fas fa-tags"></i> 标签管理</a>
                <a href="views/notifications.jsp" class="navbar-item">
                    <i class="fas fa-bell"></i> 通知中心 <span id="notificationBadge" class="unread-badge" style="display:none;">0</span>
                </a>
                <button class="theme-toggle" onclick="toggleTheme()" title="切换主题">
                    <span class="theme-icon">🌙</span>
                </button>
                <div class="navbar-item dropdown">
                    <span id="userMenuBtn">
                        <img src="${sessionScope.user.avatar}" alt="avatar" class="user-avatar">
                        ${sessionScope.user.nickname}
                    </span>
                    <div class="dropdown-menu">
                        <a href="views/profile.jsp">个人信息</a>
                        <a href="views/settings.jsp">设置</a>
                        <c:if test="${sessionScope.user.role == 'admin'}">
                            <a href="views/admin.jsp">管理后台</a>
                        </c:if>
                        <a href="user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <!-- 主内容区 -->
    <div class="container">
        <!-- 工作台概览 -->
        <div class="dashboard">
            <h2>我的工作台</h2>

            <!-- 统计卡片 -->
            <div class="stats-cards">
                <div class="stat-card">
                    <div class="stat-icon pending-icon">📋</div>
                    <div class="stat-info">
                        <h3 id="pendingCount">0</h3>
                        <p>待办任务</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon progress-icon">⚡</div>
                    <div class="stat-info">
                        <h3 id="inProgressCount">0</h3>
                        <p>进行中</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon completed-icon">✅</div>
                    <div class="stat-info">
                        <h3 id="completedCount">0</h3>
                        <p>已完成</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon urgent-icon">⏰</div>
                    <div class="stat-info">
                        <h3 id="urgentCount">0</h3>
                        <p>即将逾期</p>
                    </div>
                </div>
            </div>

            <!-- 快速操作 -->
            <div class="quick-actions">
                <button class="btn btn-primary" onclick="showCreateTaskModal()">
                    + 创建新任务
                </button>
                <button class="btn btn-secondary" onclick="location.href='views/template-list.jsp'">
                    📝 使用模板
                </button>
                <button class="btn btn-secondary" onclick="location.href='views/export.jsp'">
                    📤 导出数据
                </button>
            </div>

            <!-- 待办任务列表 -->
            <div class="task-section">
                <h3>我的待办任务</h3>
                <div id="todoList" class="task-list">
                    <!-- 动态加载任务列表 -->
                </div>
            </div>

            <!-- 即将逾期任务 -->
            <div class="task-section">
                <h3>即将逾期</h3>
                <div id="urgentList" class="task-list">
                    <!-- 动态加载任务列表 -->
                </div>
            </div>
        </div>
    </div>

    <!-- 创建任务模态框 -->
    <div id="createTaskModal" class="modal">
        <div class="modal-content">
            <span class="close" onclick="closeCreateTaskModal()">&times;</span>
            <h2>创建新任务</h2>
            <form id="createTaskForm">
                <div class="form-group">
                    <label for="taskTitle">任务标题 *</label>
                    <input type="text" id="taskTitle" name="title" required>
                </div>
                <div class="form-group">
                    <label for="taskDescription">任务描述</label>
                    <textarea id="taskDescription" name="description" rows="4"></textarea>
                </div>
<div class="form-row">                    <div class="form-group">                        <label for="taskPriority">优先级</label>                        <select id="taskPriority" name="priority">                            <option value="low">低</option>                            <option value="medium" selected>中</option>                            <option value="high">高</option>                        </select>                    </div>                    <div class="form-group">                        <label for="taskStartDate">开始日期</label>                        <input type="datetime-local" id="taskStartDate" name="startDate">                    </div>                    <div class="form-group">                        <label for="taskDeadline">截止日期</label>                        <input type="datetime-local" id="taskDeadline" name="deadline">                    </div>                </div>
                <div class="form-group">
                    <label for="taskTags">标签</label>
                    <div style="display: flex; gap: 10px; align-items: center;">
                        <select id="taskTags" name="tags" multiple style="flex: 1;" size="3">
                            <!-- 标签选项将通过JavaScript动态加载 -->
                        </select>
                        <button type="button" class="btn btn-secondary" onclick="tagManager.showCreateTagDialog()" style="white-space: nowrap;">
                            <i class="fas fa-plus"></i> 新建标签
                        </button>
                    </div>
                    <small style="color: var(--text-secondary);">按住Ctrl键可选择多个标签</small>
                </div>
                <div class="form-actions">
                    <button type="button" class="btn btn-secondary" onclick="closeCreateTaskModal()">取消</button>
                    <button type="submit" class="btn btn-primary">创建</button>
                </div>
            </form>
        </div>
    </div>

    <script src="js/main.js" charset="UTF-8"></script>
    <script src="js/tag-manager.js" charset="UTF-8"></script>
    <script src="js/undo-manager.js" charset="UTF-8"></script>
    <script>
        // 为创建任务表单启用草稿功能
        document.addEventListener('DOMContentLoaded', () => {
            enableTaskDraft('createTaskForm', 'create');
        });

        // 任务创建成功后触发事件
        function onTaskCreated(taskId) {
            document.dispatchEvent(new CustomEvent('taskCreated', { detail: { taskId } }));
        }

        // 任务更新成功后触发事件
        function onTaskUpdated(taskId) {
            document.dispatchEvent(new CustomEvent('taskUpdated', { detail: { taskId } }));
        }

        // 任务删除成功后触发事件
        function onTaskDeleted(taskId) {
            document.dispatchEvent(new CustomEvent('taskDeleted', { detail: { taskId } }));
        }

        // 移动端菜单切换
        function toggleMobileMenu() {
            const navbarMenu = document.querySelector('.navbar-menu');
            if (navbarMenu) {
                navbarMenu.classList.toggle('active');
            }
        }

        // 点击菜单外部关闭菜单
        document.addEventListener('click', function(e) {
            const navbarMenu = document.querySelector('.navbar-menu');
            const menuBtn = document.querySelector('.mobile-menu-btn');

            if (navbarMenu && navbarMenu.classList.contains('active') &&
                !navbarMenu.contains(e.target) && !menuBtn.contains(e.target)) {
                navbarMenu.classList.remove('active');
            }
        });

        // ESC键关闭菜单
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                const navbarMenu = document.querySelector('.navbar-menu');
                if (navbarMenu && navbarMenu.classList.contains('active')) {
                    navbarMenu.classList.remove('active');
                }
            }
        });

        // 菜单项点击后关闭菜单
        document.querySelectorAll('.navbar-item').forEach(item => {
            item.addEventListener('click', function() {
                const navbarMenu = document.querySelector('.navbar-menu');
                if (navbarMenu && navbarMenu.classList.contains('active')) {
                    navbarMenu.classList.remove('active');
                }
            });
        });
    </script>
</body>
</html>
