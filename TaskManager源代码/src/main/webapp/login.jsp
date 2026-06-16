<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 - 任务管理系统</title>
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
            <h1 class="login-title">任务管理系统</h1>
            <p class="login-subtitle">Task Manager</p>

            <form id="loginForm" class="login-form">
                <div class="form-group">
                    <label for="username">用户名</label>
                    <input type="text" id="username" name="username" required placeholder="请输入用户名">
                </div>

                <div class="form-group">
                    <label for="password">密码</label>
                    <input type="password" id="password" name="password" required placeholder="请输入密码">
                </div>

                <div class="form-group checkbox-group">
                    <label>
                        <input type="checkbox" name="remember" value="true">
                        记住我
                    </label>
                </div>

                <button type="submit" class="btn btn-primary btn-block">登录</button>

                <div class="form-footer">
                    <p>还没有账号？ <a href="register.jsp">立即注册</a></p>
                </div>
            </form>
        </div>
    </div>

    <script src="js/login.js" charset="UTF-8"></script>
</body>
</html>
