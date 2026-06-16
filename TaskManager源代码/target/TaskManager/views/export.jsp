<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>数据导出 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <style>
        .export-container {
            max-width: 800px;
            margin: 0 auto;
            padding: 30px 20px;
        }

        .export-card {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }

        .export-options {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin: 30px 0;
        }

        .export-option {
            border: 2px solid #e0e0e0;
            border-radius: 10px;
            padding: 30px 20px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
        }

        .export-option:hover {
            border-color: #667eea;
            background: #f8f9ff;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
        }

        .export-option.selected {
            border-color: #667eea;
            background: #667eea;
            color: white;
        }

        .export-icon {
            font-size: 48px;
            margin-bottom: 10px;
        }

        .export-option h3 {
            margin: 10px 0;
            font-size: 18px;
        }

        .export-option p {
            margin: 0;
            font-size: 14px;
            opacity: 0.8;
        }

        .filter-section {
            margin: 30px 0;
            padding: 20px;
            background: #f8f9fa;
            border-radius: 8px;
        }

        .filter-section h4 {
            margin-top: 0;
            color: #667eea;
        }

        .export-btn-container {
            text-align: center;
            margin-top: 30px;
        }

        .file-info {
            background: #e3f2fd;
            border-left: 4px solid #2196f3;
            padding: 15px 20px;
            margin: 20px 0;
            border-radius: 4px;
        }

        .file-info p {
            margin: 5px 0;
            color: #1976d2;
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
                <a href="statistics.jsp" class="navbar-item">统计分析</a>
                <button class="theme-toggle" onclick="toggleTheme()" title="切换主题">
                    <span class="theme-icon">🌙</span>
                </button>
                <div class="navbar-item dropdown">
                    <span id="userMenuBtn">
                        <img src="${sessionScope.user.avatar}" alt="avatar" class="user-avatar">
                        ${sessionScope.user.nickname}
                    </span>
                    <div class="dropdown-menu">
                        <a href="profile.jsp">个人信息</a>
                        <a href="settings.jsp">设置</a>
                        <c:if test="${sessionScope.user.role == 'admin'}">
                            <a href="admin.jsp">管理后台</a>
                        </c:if>
                        <a href="../user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <div class="export-container">
        <h2>📤 数据导出</h2>

        <div class="export-card">
            <h3>选择导出格式</h3>
            <div class="export-options">
                <div class="export-option selected" onclick="selectFormat('excel')" data-format="excel">
                    <div class="export-icon">📊</div>
                    <h3>Excel</h3>
                    <p>导出为 .xlsx 格式</p>
                </div>
                <div class="export-option" onclick="selectFormat('pdf')" data-format="pdf">
                    <div class="export-icon">📄</div>
                    <h3>PDF</h3>
                    <p>导出为 .pdf 格式</p>
                </div>
                <div class="export-option" onclick="selectFormat('csv')" data-format="csv">
                    <div class="export-icon">📋</div>
                    <h3>CSV</h3>
                    <p>导出为 .csv 格式</p>
                </div>
            </div>

            <div class="filter-section">
                <h4>筛选条件</h4>
                <div class="form-row">
                    <div class="form-group">
                        <label for="statusFilter">任务状态</label>
                        <select id="statusFilter" class="form-control">
                            <option value="">全部</option>
                            <option value="pending">待办</option>
                            <option value="in_progress">进行中</option>
                            <option value="completed">已完成</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="priorityFilter">优先级</label>
                        <select id="priorityFilter" class="form-control">
                            <option value="">全部</option>
                            <option value="high">高</option>
                            <option value="medium">中</option>
                            <option value="low">低</option>
                        </select>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="startDate">开始日期</label>
                        <input type="date" id="startDate" class="form-control">
                    </div>
                    <div class="form-group">
                        <label for="endDate">结束日期</label>
                        <input type="date" id="endDate" class="form-control">
                    </div>
                </div>
            </div>

            <div class="file-info">
                <p><strong>💡 提示：</strong></p>
                <p>• Excel格式：适合数据分析和编辑</p>
                <p>• PDF格式：适合打印和归档</p>
                <p>• CSV格式：适合数据导入和处理</p>
            </div>

            <div class="export-btn-container">
                <button class="btn btn-primary btn-lg" onclick="exportData()">
                    🚀 开始导出
                </button>
            </div>
        </div>
    </div>

    <script>
        let selectedFormat = 'excel';

        function selectFormat(format) {
            selectedFormat = format;

            // 移除所有选中状态
            document.querySelectorAll('.export-option').forEach(option => {
                option.classList.remove('selected');
            });

            // 添加选中状态
            document.querySelector(`[data-format="${format}"]`).classList.add('selected');
        }

        function exportData() {
            // 获取筛选条件
            const status = document.getElementById('statusFilter').value;
            const priority = document.getElementById('priorityFilter').value;
            const startDate = document.getElementById('startDate').value;
            const endDate = document.getElementById('endDate').value;

            // 构建URL参数
            const params = new URLSearchParams();
            params.append('format', selectedFormat);
            if (status) params.append('status', status);
            if (priority) params.append('priority', priority);
            if (startDate) params.append('startDate', startDate);
            if (endDate) params.append('endDate', endDate);

            // 根据格式选择不同的导出接口
            let exportUrl = '';
            switch (selectedFormat) {
                case 'excel':
                    exportUrl = '../export/excel';
                    break;
                case 'pdf':
                    exportUrl = '../export/pdf';
                    break;
                case 'csv':
                    exportUrl = '../export/csv';
                    break;
            }

            // 添加参数
            exportUrl += '?' + params.toString();

            // 打开新窗口下载文件
            window.open(exportUrl, '_blank');

            // 显示提示
            setTimeout(() => {
                alert('导出任务已开始，请稍候...');
            }, 100);
        }
    </script>
</body>
</html>
