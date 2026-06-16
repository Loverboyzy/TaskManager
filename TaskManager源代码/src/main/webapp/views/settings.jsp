<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>系统设置 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <style>
        .settings-container {
            max-width: 900px;
            margin: 0 auto;
            padding: 30px 20px;
        }

        .settings-card {
            background: var(--card-bg);
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }

        .settings-card h3 {
            margin-top: 0;
            color: #667eea;
            border-bottom: 2px solid #f0f0f0;
            padding-bottom: 10px;
            margin-bottom: 20px;
        }

        .setting-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 15px 0;
            border-bottom: 1px solid #f0f0f0;
        }

        .setting-item:last-child {
            border-bottom: none;
        }

        .setting-label {
            flex: 1;
        }

        .setting-label h4 {
            margin: 0 0 5px 0;
            font-size: 16px;
            color: #333;
        }

        .setting-label p {
            margin: 0;
            font-size: 14px;
            color: #666;
        }

        .setting-control {
            margin-left: 20px;
        }

        .switch {
            position: relative;
            display: inline-block;
            width: 50px;
            height: 24px;
        }

        .switch input {
            opacity: 0;
            width: 0;
            height: 0;
        }

        .slider {
            position: absolute;
            cursor: pointer;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background-color: #ccc;
            transition: .4s;
            border-radius: 24px;
        }

        .slider:before {
            position: absolute;
            content: "";
            height: 18px;
            width: 18px;
            left: 3px;
            bottom: 3px;
            background-color: white;
            transition: .4s;
            border-radius: 50%;
        }

        input:checked + .slider {
            background-color: #667eea;
        }

        input:checked + .slider:before {
            transform: translateX(26px);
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
                <a href="notifications.jsp" class="navbar-item">
                    通知中心 <span id="notificationBadge" class="unread-badge" style="display:none;">0</span>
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
                        <a href="profile.jsp">个人信息</a>
                        <a href="settings.jsp" class="active">设置</a>
                        <c:if test="${sessionScope.user.role == 'admin'}">
                            <a href="admin.jsp">管理后台</a>
                        </c:if>
                        <a href="../user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <div class="settings-container">
        <h2>⚙️ 系统设置</h2>

        <!-- 通知设置 -->
        <div class="settings-card">
            <h3>🔔 通知设置</h3>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>邮件通知</h4>
                    <p>当有新任务分配时接收邮件通知</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="emailNotification" checked>
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>浏览器通知</h4>
                    <p>允许浏览器弹出通知提醒</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="browserNotification">
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>任务截止提醒</h4>
                    <p>任务即将到期时提前提醒</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="deadlineReminder" checked>
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
        </div>

        <!-- 显示设置 -->
        <div class="settings-card">
            <h3>🎨 显示设置</h3>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>紧凑模式</h4>
                    <p>使用更紧凑的界面布局</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="compactMode">
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>每页显示数量</h4>
                    <p>列表页面每页显示的任务数</p>
                </div>
                <div class="setting-control">
                    <select class="form-control" id="pageSize">
                        <option value="10">10条</option>
                        <option value="20" selected>20条</option>
                        <option value="50">50条</option>
                        <option value="100">100条</option>
                    </select>
                </div>
            </div>
        </div>

        <!-- 隐私设置 -->
        <div class="settings-card">
            <h3>🔒 隐私设置</h3>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>显示在线状态</h4>
                    <p>让其他用户看到你的在线状态</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="showOnlineStatus" checked>
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>公开个人资料</h4>
                    <p>允许其他用户查看你的个人资料</p>
                </div>
                <div class="setting-control">
                    <label class="switch">
                        <input type="checkbox" id="publicProfile" checked>
                        <span class="slider"></span>
                    </label>
                </div>
            </div>
        </div>

        <!-- 危险操作 -->
        <div class="settings-card">
            <h3>⚠️ 危险操作</h3>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>清除缓存</h4>
                    <p>清除本地缓存数据</p>
                </div>
                <div class="setting-control">
                    <button class="btn btn-secondary" onclick="clearCache()">清除</button>
                </div>
            </div>
            <div class="setting-item">
                <div class="setting-label">
                    <h4>删除账户</h4>
                    <p>永久删除你的账户和所有数据（此操作不可恢复）</p>
                </div>
                <div class="setting-control">
                    <button class="btn btn-danger" onclick="confirmDeleteAccount()">删除账户</button>
                </div>
            </div>
        </div>

        <div style="text-align: center; margin-top: 30px;">
            <button class="btn btn-primary btn-lg" onclick="saveSettings()">保存所有设置</button>
        </div>
    </div>

    <script>
        // 加载设置
        window.addEventListener('DOMContentLoaded', function() {
            loadSettings();
        });

        function loadSettings() {
            // 从服务器加载设置
            fetch('../settings/get')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        const settings = data.data;
                        document.getElementById('emailNotification').checked = settings.emailNotification !== false;
                        document.getElementById('browserNotification').checked = settings.browserNotification || false;
                        document.getElementById('deadlineReminder').checked = settings.deadlineReminder !== false;
                        document.getElementById('compactMode').checked = settings.compactMode || false;
                        document.getElementById('pageSize').value = settings.pageSize || '20';
                        document.getElementById('showOnlineStatus').checked = settings.showOnlineStatus !== false;
                        document.getElementById('publicProfile').checked = settings.publicProfile !== false;
                    }
                })
                .catch(error => {
                    console.error('加载设置失败:', error);
                    // 如果服务器加载失败，尝试从localStorage加载
                    loadSettingsFromLocalStorage();
                });
        }

        function loadSettingsFromLocalStorage() {
            const settings = JSON.parse(localStorage.getItem('userSettings') || '{}');
            document.getElementById('emailNotification').checked = settings.emailNotification !== false;
            document.getElementById('browserNotification').checked = settings.browserNotification || false;
            document.getElementById('deadlineReminder').checked = settings.deadlineReminder !== false;
            document.getElementById('compactMode').checked = settings.compactMode || false;
            document.getElementById('pageSize').value = settings.pageSize || '20';
            document.getElementById('showOnlineStatus').checked = settings.showOnlineStatus !== false;
            document.getElementById('publicProfile').checked = settings.publicProfile !== false;
        }

        function saveSettings() {
            const settings = {
                emailNotification: document.getElementById('emailNotification').checked,
                browserNotification: document.getElementById('browserNotification').checked,
                deadlineReminder: document.getElementById('deadlineReminder').checked,
                compactMode: document.getElementById('compactMode').checked,
                pageSize: document.getElementById('pageSize').value,
                showOnlineStatus: document.getElementById('showOnlineStatus').checked,
                publicProfile: document.getElementById('publicProfile').checked
            };

            // 保存到localStorage（向后兼容）
            localStorage.setItem('userSettings', JSON.stringify(settings));

            // 保存到服务器
            const params = new URLSearchParams(settings);
            fetch('../settings/save', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: params
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    alert('设置已保存到服务器！');
                } else {
                    alert(data.message || '设置已保存到本地，服务器同步失败');
                }
            })
            .catch(error => {
                console.error('保存设置失败:', error);
                alert('设置已保存到本地，服务器同步失败');
            });
        }

        function clearCache() {
            if (confirm('确定要清除缓存吗？')) {
                localStorage.removeItem('userSettings');
                sessionStorage.clear();
                alert('缓存已清除！');
                location.reload();
            }
        }

        function confirmDeleteAccount() {
            if (confirm('警告：此操作将永久删除你的账户和所有数据，且无法恢复！\n\n确定要继续吗？')) {
                if (confirm('请再次确认：真的要删除账户吗？')) {
                    alert('账户删除功能暂未开放，请联系管理员处理。');
                }
            }
        }
    </script>
    <script src="../js/main.js" charset="UTF-8"></script>
</body>
</html>

