<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>个人信息 - 任务管理系统</title>
    <link rel="stylesheet" href="../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../css/theme.css" charset="UTF-8">
    <script src="../js/theme.js" charset="UTF-8"></script>
    <style>
        .profile-container {
            max-width: 1000px;
            margin: 0 auto;
            padding: 30px 20px;
        }

        .profile-header {
            text-align: center;
            padding: 40px 20px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 10px;
            margin-bottom: 30px;
        }

        .profile-avatar-container {
            margin-bottom: 20px;
        }

        .profile-avatar {
            width: 120px;
            height: 120px;
            border-radius: 50%;
            border: 5px solid white;
            object-fit: cover;
            box-shadow: 0 4px 10px rgba(0,0,0,0.2);
        }

        .profile-name {
            font-size: 28px;
            font-weight: bold;
            margin: 10px 0;
        }

        .profile-role {
            font-size: 16px;
            opacity: 0.9;
        }

        .profile-content {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
            margin-bottom: 20px;
        }

        .profile-card {
            background: white;
            padding: 25px;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }

        .profile-card h3 {
            margin-top: 0;
            margin-bottom: 20px;
            color: #667eea;
            border-bottom: 2px solid #667eea;
            padding-bottom: 10px;
        }

        .profile-info-group {
            margin-bottom: 15px;
        }

        .profile-info-label {
            font-weight: 600;
            color: #555;
            margin-bottom: 5px;
        }

        .profile-info-value {
            color: #333;
            padding: 8px 0;
        }

        .edit-form {
            display: none;
        }

        .edit-form.active {
            display: block;
        }

        .view-mode.hidden {
            display: none;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 15px;
            margin-top: 20px;
        }

        .stat-box {
            text-align: center;
            padding: 20px;
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: white;
            border-radius: 8px;
        }

        .stat-number {
            font-size: 32px;
            font-weight: bold;
            margin-bottom: 5px;
        }

        .stat-label {
            font-size: 14px;
            opacity: 0.9;
        }

        @media (max-width: 768px) {
            .profile-content {
                grid-template-columns: 1fr;
            }
            .stats-grid {
                grid-template-columns: 1fr;
            }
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
                <a href="template-list.jsp" class="navbar-item">任务模板</a>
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
                        <a href="profile.jsp" class="active">个人信息</a>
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

    <div class="profile-container">
        <!-- 个人资料头部 -->
        <div class="profile-header">
            <div class="profile-avatar-container">
                <img src="${sessionScope.user.avatar}" alt="头像" class="profile-avatar" id="avatarPreview">
            </div>
            <h2 class="profile-name">${sessionScope.user.nickname}</h2>
            <p class="profile-role">
                <c:choose>
                    <c:when test="${sessionScope.user.role == 'admin'}">👑 管理员</c:when>
                    <c:when test="${sessionScope.user.role == 'member'}">👤 成员</c:when>
                    <c:otherwise>👁️ 访客</c:otherwise>
                </c:choose>
            </p>
        </div>

        <!-- 数据统计 -->
        <div class="profile-card">
            <h3>📊 我的数据统计</h3>
            <div class="stats-grid">
                <div class="stat-box">
                    <div class="stat-number" id="totalTasks">0</div>
                    <div class="stat-label">创建的任务</div>
                </div>
                <div class="stat-box" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                    <div class="stat-number" id="completedTasks">0</div>
                    <div class="stat-label">已完成任务</div>
                </div>
                <div class="stat-box" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                    <div class="stat-number" id="completionRate">0%</div>
                    <div class="stat-label">完成率</div>
                </div>
            </div>
        </div>

        <!-- 任务模块 -->
        <div class="profile-content">
            <!-- 即将逾期任务 -->
            <div class="profile-card">
                <h3>⏰ 即将逾期任务</h3>
                <div id="urgentTasksList" class="task-list">
                    <p style="text-align:center;color:#999;">加载中...</p>
                </div>
            </div>

            <!-- 最近参与的任务 -->
            <div class="profile-card">
                <h3>📋 最近参与的任务</h3>
                <div id="recentTasksList" class="task-list">
                    <p style="text-align:center;color:#999;">加载中...</p>
                </div>
            </div>
        </div>

        <div class="profile-content">
            <!-- 基本信息 -->
            <div class="profile-card">
                <h3>👤 基本信息</h3>

                <!-- 查看模式 -->
                <div id="viewMode" class="view-mode">
                    <div class="profile-info-group">
                        <div class="profile-info-label">用户名</div>
                        <div class="profile-info-value">${sessionScope.user.username}</div>
                    </div>
                    <div class="profile-info-group">
                        <div class="profile-info-label">昵称</div>
                        <div class="profile-info-value">${sessionScope.user.nickname}</div>
                    </div>
                    <div class="profile-info-group">
                        <div class="profile-info-label">邮箱</div>
                        <div class="profile-info-value">${sessionScope.user.email}</div>
                    </div>
                    <div class="profile-info-group">
                        <div class="profile-info-label">角色</div>
                        <div class="profile-info-value">
                            <c:choose>
                                <c:when test="${sessionScope.user.role == 'admin'}">管理员</c:when>
                                <c:when test="${sessionScope.user.role == 'member'}">成员</c:when>
                                <c:otherwise>访客</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div class="profile-info-group">
                        <div class="profile-info-label">账户状态</div>
                        <div class="profile-info-value">
                            <c:choose>
                                <c:when test="${sessionScope.user.status == 'active'}">✅ 正常</c:when>
                                <c:when test="${sessionScope.user.status == 'inactive'}">⏸️ 未激活</c:when>
                                <c:otherwise>🔒 已锁定</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <button class="btn btn-primary" onclick="toggleEditMode()">编辑资料</button>
                </div>

                <!-- 编辑模式 -->
                <div id="editMode" class="edit-form">
                    <form id="updateProfileForm">
                        <div class="form-group">
                            <label for="nickname">昵称</label>
                            <input type="text" id="nickname" name="nickname" class="form-control"
                                   value="${sessionScope.user.nickname}" required>
                        </div>
                        <div class="form-group">
                            <label for="email">邮箱</label>
                            <input type="email" id="email" name="email" class="form-control"
                                   value="${sessionScope.user.email}" required>
                        </div>
                        <div class="form-group">
                            <label for="avatarFile">头像</label>
                            <input type="file" id="avatarFile" accept="image/*" class="form-control"
                                   onchange="previewAvatar(event)">
                            <small class="form-hint">支持jpg、png格式，大小不超过2MB</small>
                        </div>
                        <div class="form-actions">
                            <button type="button" class="btn btn-secondary" onclick="toggleEditMode()">取消</button>
                            <button type="submit" class="btn btn-primary">保存修改</button>
                        </div>
                    </form>
                </div>
            </div>

            <!-- 账户安全 -->
            <div class="profile-card">
                <h3>🔐 账户安全</h3>
                <div class="profile-info-group">
                    <div class="profile-info-label">密码</div>
                    <div class="profile-info-value">********</div>
                </div>
                <div class="profile-info-group">
                    <div class="profile-info-label">注册时间</div>
                    <div class="profile-info-value">${sessionScope.user.createdAt}</div>
                </div>
                <div class="profile-info-group">
                    <div class="profile-info-label">最后登录</div>
                    <div class="profile-info-value">${sessionScope.user.lastLoginAt}</div>
                </div>
                <button class="btn btn-warning" onclick="showChangePasswordModal()">修改密码</button>
            </div>
        </div>
    </div>

    <!-- 修改密码模态框 -->
    <div id="changePasswordModal" class="modal">
        <div class="modal-content">
            <div class="modal-header">
                <h2>修改密码</h2>
                <span class="close" onclick="closeChangePasswordModal()">&times;</span>
            </div>
            <form id="changePasswordForm">
                <div class="form-group">
                    <label for="oldPassword">当前密码 *</label>
                    <input type="password" id="oldPassword" name="oldPassword" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="newPassword">新密码 *</label>
                    <input type="password" id="newPassword" name="newPassword" class="form-control"
                           minlength="6" required>
                    <small class="form-hint">至少6个字符</small>
                </div>
                <div class="form-group">
                    <label for="confirmPassword">确认新密码 *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" onclick="closeChangePasswordModal()">取消</button>
                    <button type="submit" class="btn btn-primary">确认修改</button>
                </div>
            </form>
        </div>
    </div>

    <script src="../js/main.js" charset="UTF-8"></script>
    <script src="../js/profile.js" charset="UTF-8"></script>
</body>
</html>
