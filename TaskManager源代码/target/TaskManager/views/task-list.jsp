<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>任务列表 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/mobile-responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <style>
        .page-content {
            max-width: 1400px;
            margin: 0 auto;
            padding: 30px 20px;
        }

        .page-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 2px solid var(--border-color);
        }

        .page-title {
            font-size: 28px;
            font-weight: 600;
            color: var(--dark-color);
        }

        /* 筛选和搜索区域 */
        .filter-bar {
            background: var(--card-bg);
            padding: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            margin-bottom: 20px;
            display: flex;
            gap: 15px;
            flex-wrap: wrap;
            align-items: center;
        }

        .filter-group {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .filter-label {
            font-weight: 500;
            color: var(--dark-color);
        }

        .search-box {
            flex: 1;
            min-width: 250px;
            position: relative;
        }

        .search-input {
            width: 100%;
            padding: 10px 15px;
            border: 1px solid var(--border-color);
            border-radius: 5px;
            font-size: 14px;
        }

        .search-input:focus {
            outline: none;
            border-color: var(--primary-color);
        }

        .filter-select {
            padding: 10px 15px;
            border: 1px solid var(--border-color);
            border-radius: 5px;
            font-size: 14px;
            cursor: pointer;
        }

        /* 任务列表 */
        .tasks-container {
            background: var(--card-bg);
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            overflow: hidden;
        }

        .tasks-table {
            width: 100%;
            border-collapse: collapse;
        }

        .tasks-table thead {
            background-color: var(--light-color);
        }

        .tasks-table th {
            padding: 15px;
            text-align: left;
            font-weight: 600;
            color: var(--dark-color);
            border-bottom: 2px solid var(--border-color);
        }

        .tasks-table td {
            padding: 15px;
            border-bottom: 1px solid var(--light-color);
        }

        .tasks-table tbody tr {
            cursor: pointer;
            transition: background-color 0.2s;
        }

        .tasks-table tbody tr:hover {
            background-color: #f8f9fa;
        }

        .task-title-cell {
            font-weight: 500;
            color: var(--text-color);
        }

        .task-status-badge {
            display: inline-block;
            padding: 5px 12px;
            border-radius: 15px;
            font-size: 12px;
            font-weight: 500;
        }

        .task-status-badge,
        .task-priority-badge {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 4px;
            font-size: 12px;
            font-weight: 500;
        }

        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #95a5a6;
        }

        .empty-state-icon {
            font-size: 64px;
            margin-bottom: 15px;
        }

        .empty-state-text {
            font-size: 18px;
            margin-bottom: 10px;
        }

        .deadline-cell {
            font-size: 13px;
            color: #7f8c8d;
        }

        .deadline-urgent {
            color: var(--danger-color);
            font-weight: 500;
        }
    </style>
</head>
<body>
    <!-- 导航栏 -->
    <nav class="navbar">
        <div class="navbar-container">
            <div class="navbar-brand">
                <h1>📋 任务管理系统</h1>
            </div>
            <div class="navbar-menu">
                <a href="../index.jsp" class="navbar-item">工作台</a>
                <a href="task-list.jsp" class="navbar-item active">任务列表</a>
                <a href="notifications.jsp" class="navbar-item">
                    通知中心 <span id="notificationBadge" class="unread-badge" style="display:none;">0</span>
                </a>
                <button class="theme-toggle" onclick="toggleTheme()" title="切换主题">
                    <span class="theme-icon">🌙</span>
                </button>
                <span class="navbar-item">
                    <img src="../images/default-avatar.png" alt="用户头像" class="user-avatar">
                    <%= session.getAttribute("user") != null ?
                        ((com.taskmanager.model.User)session.getAttribute("user")).getNickname() : "未登录" %>
                </span>
                <a href="../user/logout" class="navbar-item">退出</a>
            </div>
        </div>
    </nav>

    <div class="page-content">
        <!-- 页面头部 -->
        <div class="page-header">
            <h2 class="page-title">任务列表</h2>
            <button class="btn btn-primary" onclick="window.location.href='../index.jsp'">+ 创建任务</button>
        </div>

        <!-- 筛选和搜索栏 -->
        <div class="filter-bar">
            <div class="filter-group">
                <span class="filter-label">状态:</span>
                <select id="statusFilter" class="filter-select" onchange="loadTasks()">
                    <option value="">全部</option>
                    <option value="pending">待办</option>
                    <option value="in_progress">进行中</option>
                    <option value="completed">已完成</option>
                </select>
            </div>

            <div class="filter-group">
                <span class="filter-label">显示:</span>
                <select id="showDeleted" class="filter-select" onchange="loadTasks()">
                    <option value="false">正常任务</option>
                    <option value="true">已删除任务</option>
                </select>
            </div>

            <div class="filter-group">
                <span class="filter-label">优先级:</span>
                <select id="priorityFilter" class="filter-select" onchange="loadTasks()">
                    <option value="">全部</option>
                    <option value="high">高</option>
                    <option value="medium">中</option>
                    <option value="low">低</option>
                </select>
            </div>

            <div class="filter-group">
                <span class="filter-label">标签:</span>
                <select id="filterTag" class="filter-select" onchange="loadTasks()">
                    <option value="">所有标签</option>
                    <!-- 标签选项将通过JavaScript动态加载 -->
                </select>
            </div>

            <div class="search-box">
                <input type="text" id="searchInput" class="search-input" placeholder="搜索任务标题或描述..."
                       onkeyup="handleSearch()">
            </div>

            <button class="btn btn-secondary" onclick="resetFilters()">重置</button>
            <button class="btn btn-success" onclick="exportToExcel()" title="导出当前筛选结果为Excel">
                📥 导出Excel
            </button>
            
            <!-- 批量操作按钮组 -->
            <div class="batch-actions" style="margin-left: auto; display: flex; gap: 10px;">
                <select id="batchAction" class="filter-select" style="min-width: 120px;">
                    <option value="">批量操作</option>
                    <option value="update-status">修改状态</option>
                    <option value="delete">删除</option>
                    <option value="restore">恢复</option>
                </select>
                
                <!-- 状态选择（批量修改状态时显示） -->
                <select id="batchStatus" class="filter-select" style="min-width: 100px; display: none;">
                    <option value="pending">待办</option>
                    <option value="in_progress">进行中</option>
                    <option value="completed">已完成</option>
                </select>
                
                <button class="btn btn-danger" onclick="performBatchAction()" disabled id="batchActionBtn">
                    执行
                </button>
            </div>
        </div>

        <!-- 任务表格 -->
        <div class="tasks-container">
            <table class="tasks-table">
                <thead>
                    <tr>
                        <th style="width: 40px;">
                            <input type="checkbox" id="selectAll" onchange="selectAllTasks(this.checked)">
                        </th>
                        <th>标题</th>
                        <th>标签</th>
                        <th>状态</th>
                        <th>优先级</th>
                        <th>创建人</th>
                        <th>截止日期</th>
                        <th>创建时间</th>
                    </tr>
                </thead>
                <tbody id="tasksTableBody">
                    <tr>
                        <td colspan="8" class="empty-state">
                            <div class="empty-state-icon">📭</div>
                            <div class="empty-state-text">加载中...</div>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>

    <script src="../js/task-list.js" charset="UTF-8"></script>
    <script src="../js/tag-manager.js" charset="UTF-8"></script>
</body>
</html>
