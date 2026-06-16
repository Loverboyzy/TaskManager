<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>管理后台 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <style>
        .admin-container {
            max-width: 1400px;
            margin: 0 auto;
            padding: 30px 20px;
        }

        .stats-overview {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }

        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            text-align: center;
        }

        .stat-card h3 {
            margin: 0 0 10px 0;
            font-size: 36px;
            color: #667eea;
        }

        .stat-card p {
            margin: 0;
            color: #666;
            font-size: 14px;
        }

        .admin-tabs {
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            overflow: hidden;
        }

        .tab-buttons {
            display: flex;
            border-bottom: 2px solid #f0f0f0;
        }

        .tab-button {
            flex: 1;
            padding: 15px 20px;
            background: none;
            border: none;
            cursor: pointer;
            font-size: 16px;
            transition: all 0.3s;
        }

        .tab-button.active {
            background: #667eea;
            color: white;
        }

        .tab-content {
            padding: 30px;
            display: none;
        }

        .tab-content.active {
            display: block;
        }

        .users-table {
            width: 100%;
            border-collapse: collapse;
        }

        .users-table th, .users-table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #f0f0f0;
        }

        .users-table th {
            background: #f8f9fa;
            font-weight: 600;
        }

        .user-avatar-small {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            object-fit: cover;
        }

        .badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 500;
        }

        .badge-admin {
            background: #ff6b6b;
            color: white;
        }

        .badge-member {
            background: #4ecdc4;
            color: white;
        }

        .badge-active {
            background: #51cf66;
            color: white;
        }

        .badge-inactive {
            background: #ffd93d;
            color: #333;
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
                        <a href="admin.jsp" class="active">管理后台</a>
                        <a href="../user/logout">退出登录</a>
                    </div>
                </div>
            </div>
        </div>
    </nav>

    <div class="admin-container">
        <h2>👑 管理后台</h2>

        <!-- 统计概览 -->
        <div class="stats-overview">
            <div class="stat-card">
                <h3 id="totalUsers">0</h3>
                <p>总用户数</p>
            </div>
            <div class="stat-card">
                <h3 id="totalTasks">0</h3>
                <p>总任务数</p>
            </div>
            <div class="stat-card">
                <h3 id="activeUsers">0</h3>
                <p>活跃用户</p>
            </div>
            <div class="stat-card">
                <h3 id="todayTasks">0</h3>
                <p>今日新增任务</p>
            </div>
        </div>

        <!-- 管理标签页 -->
        <div class="admin-tabs">
            <div class="tab-buttons">
                <button class="tab-button active" onclick="switchTab('users')">用户管理</button>
                <button class="tab-button" onclick="switchTab('tasks')">任务管理</button>
                <button class="tab-button" onclick="switchTab('system')">系统设置</button>
            </div>

            <!-- 用户管理 -->
            <div id="users-tab" class="tab-content active">
                <h3>用户列表</h3>
                <table class="users-table">
                    <thead>
                        <tr>
                            <th>头像</th>
                            <th>用户名</th>
                            <th>昵称</th>
                            <th>邮箱</th>
                            <th>角色</th>
                            <th>状态</th>
                            <th>注册时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody id="usersTableBody">
                        <tr>
                            <td colspan="8" style="text-align: center;">加载中...</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- 任务管理 -->
            <div id="tasks-tab" class="tab-content">
                <h3>任务统计</h3>
                <p>任务管理功能开发中...</p>
            </div>

            <!-- 系统设置 -->
            <div id="system-tab" class="tab-content">
                <h3>系统配置</h3>
                <div class="form-group">
                    <label>系统名称</label>
                    <input type="text" class="form-control" value="任务管理系统" readonly>
                </div>
                <div class="form-group">
                    <label>版本信息</label>
                    <input type="text" class="form-control" value="1.0-SNAPSHOT" readonly>
                </div>
                <div class="form-group">
                    <label>数据库状态</label>
                    <input type="text" class="form-control" value="正常" readonly>
                </div>
            </div>
        </div>
    </div>

    <!-- 编辑用户模态框 -->
    <div id="editUserModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>编辑用户</h2>
                <span class="close" onclick="closeEditUserModal()">&times;</span>
            </div>
            <form id="editUserForm">
                <input type="hidden" id="editUserId" name="userId">
                <div class="form-group">
                    <label for="editUsername">用户名</label>
                    <input type="text" id="editUsername" class="form-control" readonly>
                </div>
                <div class="form-group">
                    <label for="editNickname">昵称 *</label>
                    <input type="text" id="editNickname" name="nickname" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="editEmail">邮箱 *</label>
                    <input type="email" id="editEmail" name="email" class="form-control" required>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="editRole">角色</label>
                        <select id="editRole" name="role" class="form-control">
                            <option value="admin">管理员</option>
                            <option value="member">成员</option>
                            <option value="guest">访客</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="editStatus">状态</label>
                        <select id="editStatus" name="status" class="form-control">
                            <option value="active">正常</option>
                            <option value="inactive">未激活</option>
                            <option value="locked">已锁定</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeEditUserModal()">取消</button>
                    <button type="submit" class="btn btn-primary">保存修改</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        // 页面加载时初始化
        document.addEventListener('DOMContentLoaded', function() {
            loadAdminStats();
            loadUsers();
        });

        // 切换标签页
        function switchTab(tabName) {
            // 隐藏所有标签页
            document.querySelectorAll('.tab-content').forEach(tab => {
                tab.classList.remove('active');
            });
            document.querySelectorAll('.tab-button').forEach(btn => {
                btn.classList.remove('active');
            });

            // 显示选中的标签页
            document.getElementById(tabName + '-tab').classList.add('active');
            event.target.classList.add('active');
        }

        // 加载统计数据
        function loadAdminStats() {
            fetch('../admin/stats')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        document.getElementById('totalUsers').textContent = data.data.totalUsers || 0;
                        document.getElementById('totalTasks').textContent = data.data.totalTasks || 0;
                        document.getElementById('activeUsers').textContent = data.data.activeUsers || 0;
                        document.getElementById('todayTasks').textContent = data.data.todayTasks || 0;
                    }
                })
                .catch(error => {
                    console.error('加载统计数据失败:', error);
                });
        }

        // 加载用户列表
        function loadUsers() {
            fetch('../user/list')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        renderUsers(data.data);
                    }
                })
                .catch(error => {
                    console.error('加载用户列表失败:', error);
                });
        }

        // 渲染用户列表
        function renderUsers(users) {
            const tbody = document.getElementById('usersTableBody');
            if (!users || users.length === 0) {
                tbody.innerHTML = '<tr><td colspan="8" style="text-align: center;">暂无用户</td></tr>';
                return;
            }

            tbody.innerHTML = users.map(user => `
                <tr>
                    <td><img src="${user.avatar || '/images/default-avatar.png'}" class="user-avatar-small" alt="avatar"></td>
                    <td>${user.username}</td>
                    <td>${user.nickname}</td>
                    <td>${user.email}</td>
                    <td><span class="badge badge-${user.role}">\${getRoleText(user.role)}</span></td>
                    <td><span class="badge badge-${user.status}">\${getStatusText(user.status)}</span></td>
                    <td>\${formatDate(user.createdAt)}</td>
                    <td>
                        <button class="btn btn-sm btn-secondary" onclick="editUser(${user.userId})">编辑</button>
                        <button class="btn btn-sm btn-danger" onclick="deleteUser(${user.userId})">删除</button>
                    </td>
                </tr>
            `).join('');
        }

        function getRoleText(role) {
            const roleMap = {
                'admin': '管理员',
                'member': '成员',
                'guest': '访客'
            };
            return roleMap[role] || role;
        }

        function getStatusText(status) {
            const statusMap = {
                'active': '正常',
                'inactive': '未激活',
                'locked': '已锁定'
            };
            return statusMap[status] || status;
        }

        function formatDate(dateStr) {
            if (!dateStr) return '-';
            const date = new Date(dateStr);
            return date.toLocaleDateString('zh-CN');
        }

        function editUser(userId) {
            // 从当前用户列表中查找用户数据
            fetch('../user/list')
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        const user = data.data.find(u => u.userId === userId);
                        if (user) {
                            // 填充表单
                            document.getElementById('editUserId').value = user.userId;
                            document.getElementById('editUsername').value = user.username;
                            document.getElementById('editNickname').value = user.nickname;
                            document.getElementById('editEmail').value = user.email;
                            document.getElementById('editRole').value = user.role;
                            document.getElementById('editStatus').value = user.status;

                            // 显示模态框
                            document.getElementById('editUserModal').style.display = 'block';
                        }
                    }
                })
                .catch(error => {
                    console.error('加载用户数据失败:', error);
                    alert('加载用户数据失败');
                });
        }

        function closeEditUserModal() {
            document.getElementById('editUserModal').style.display = 'none';
            document.getElementById('editUserForm').reset();
        }

        // 编辑用户表单提交
        document.addEventListener('DOMContentLoaded', function() {
            document.getElementById('editUserForm').addEventListener('submit', function(e) {
                e.preventDefault();

                const formData = new FormData(this);
                const params = new URLSearchParams(formData);

                fetch('../user/adminUpdate', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded',
                    },
                    body: params
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        alert('用户更新成功！');
                        closeEditUserModal();
                        loadUsers(); // 重新加载用户列表
                    } else {
                        alert(data.message || '更新失败');
                    }
                })
                .catch(error => {
                    console.error('更新失败:', error);
                    alert('更新失败，请检查网络连接');
                });
            });
        });

        function deleteUser(userId) {
            if (!confirm('确定要删除此用户吗？此操作不可恢复！')) {
                return;
            }

            fetch('../user/delete', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'userId=' + userId
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    alert('用户删除成功！');
                    loadUsers(); // 重新加载用户列表
                } else {
                    alert(data.message || '删除失败');
                }
            })
            .catch(error => {
                console.error('删除失败:', error);
                alert('删除失败，请检查网络连接');
            });
        }

        // 点击模态框外部关闭
        window.addEventListener('click', function(event) {
            const modal = document.getElementById('editUserModal');
            if (event.target === modal) {
                closeEditUserModal();
            }
        });
    </script>
</body>
</html>
