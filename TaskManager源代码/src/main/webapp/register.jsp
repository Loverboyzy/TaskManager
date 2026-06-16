<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 - 任务管理系统</title>
    <link rel="stylesheet" href="css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="css/theme.css" charset="UTF-8">
    <script src="js/theme.js" charset="UTF-8"></script>
</head>
<body class="login-page">
    <button class="theme-toggle" onclick="toggleTheme()" title="切换主题" style="position: fixed; top: 20px; right: 20px; z-index: 1000;">
        <span class="theme-icon">🌙</span>
    </button>
    <div class="login-container">
        <div class="login-box">
            <h1 class="login-title">用户注册</h1>
            <p class="login-subtitle">Register</p>

            <form id="registerForm" class="login-form">
                <div class="form-group">
                    <label for="username">用户名 *</label>
                    <input type="text" id="username" name="username" required placeholder="请输入用户名（字母、数字、下划线）">
                </div>

                <div class="form-group">
                    <label for="email">邮箱 *</label>
                    <input type="email" id="email" name="email" required placeholder="请输入邮箱">
                </div>

                <div class="form-group">
                    <label for="nickname">昵称</label>
                    <input type="text" id="nickname" name="nickname" placeholder="请输入昵称（可选）">
                </div>

                <div class="form-group">
                    <label for="password">密码 *</label>
                    <input type="password" id="password" name="password" required placeholder="请输入密码（至少6位）">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">确认密码 *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required placeholder="请再次输入密码">
                </div>

                <button type="submit" class="btn btn-primary btn-block">注册</button>

                <div class="form-footer">
                    <p>已有账号？ <a href="login.jsp">立即登录</a></p>
                </div>
            </form>
        </div>
    </div>

    <script src="js/register.js" charset="UTF-8"></script>
</body>
</html>
