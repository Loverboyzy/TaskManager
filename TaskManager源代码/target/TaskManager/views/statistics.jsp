<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>统计分析 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <script src="https://cdn.jsdelivr.net/npm/echarts@5.4.3/dist/echarts.min.js" charset="UTF-8"></script>
    <style>
        /* ECharts甘特图样式 */
        #ganttChart {
            overflow-x: auto;
            padding: 20px;
            background: #fff;
        }
    </style>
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
                <a href="kanban.jsp" class="navbar-item">看板视图</a>
                <a href="statistics.jsp" class="navbar-item active">统计分析</a>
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
        <div class="statistics-container">
            <h2>数据统计分析</h2>

            <!-- 统计卡片 -->
            <div class="stats-overview">
                <div class="stat-card">
                    <div class="stat-icon" style="background-color: #3498db;">📊</div>
                    <div class="stat-info">
                        <h3 id="totalTasks">0</h3>
                        <p>总任务数</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon" style="background-color: #f39c12;">⏳</div>
                    <div class="stat-info">
                        <h3 id="pendingTasks">0</h3>
                        <p>待处理</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon" style="background-color: #9b59b6;">⚡</div>
                    <div class="stat-info">
                        <h3 id="inProgressTasks">0</h3>
                        <p>进行中</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon" style="background-color: #2ecc71;">✅</div>
                    <div class="stat-info">
                        <h3 id="completedTasks">0</h3>
                        <p>已完成</p>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon" style="background-color: #e74c3c;">⏰</div>
                    <div class="stat-info">
                        <h3 id="completionRate">0%</h3>
                        <p>完成率</p>
                    </div>
                </div>
            </div>

            <!-- 图表区域 -->
            <div class="charts-grid">
                <!-- 任务状态分布 -->
                <div class="chart-card">
                    <h3>任务状态分布</h3>
                    <div id="statusPieChart" style="width: 100%; height: 300px;"></div>
                </div>

                <!-- 优先级分布 -->
                <div class="chart-card">
                    <h3>优先级分布</h3>
                    <div id="priorityBarChart" style="width: 100%; height: 300px;"></div>
                </div>

                <!-- 任务完成趋势 -->
                <div class="chart-card chart-card-full">
                    <h3>任务完成趋势(最近7天)</h3>
                    <div id="trendLineChart" style="width: 100%; height: 300px;"></div>
                </div>

                <!-- 成员任务分布 -->
                <div class="chart-card chart-card-full">
                    <h3>成员任务分布</h3>
                    <div id="memberBarChart" style="width: 100%; height: 300px;"></div>
                </div>

                <!-- 甘特图 -->
                <div class="chart-card chart-card-full">
                    <h3>任务甘特图</h3>
                    <div id="ganttChart" style="width: 100%; height: 500px;"></div>
                </div>
            </div>
        </div>
    </div>

    <script src="../js/statistics.js" charset="UTF-8"></script>
</body>
</html>
