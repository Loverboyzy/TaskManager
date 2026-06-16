<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - 页面未找到</title>
    <link rel="stylesheet" href="../../css/style.css" charset="UTF-8">
    <link rel="stylesheet" href="../../css/responsive.css" charset="UTF-8">
    <link rel="stylesheet" href="../../css/theme.css" charset="UTF-8">
    <script src="../../js/theme.js" charset="UTF-8"></script>
    <style>
        .error-page {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        .error-container {
            text-align: center;
            color: white;
            padding: 40px;
        }
        .error-code {
            font-size: 120px;
            font-weight: bold;
            margin: 0;
            line-height: 1;
        }
        .error-message {
            font-size: 28px;
            margin: 20px 0;
        }
        .error-description {
            font-size: 16px;
            margin: 20px 0;
            opacity: 0.9;
        }
        .error-actions {
            margin-top: 30px;
        }
        .btn-home {
            display: inline-block;
            padding: 12px 30px;
            background: white;
            color: #667eea;
            text-decoration: none;
            border-radius: 5px;
            font-weight: 600;
            transition: transform 0.2s;
        }
        .btn-home:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(0,0,0,0.2);
        }
    </style>
</head>
<body class="error-page">
    <button class="theme-toggle" onclick="toggleTheme()" title="切换主题" style="position: fixed; top: 20px; right: 20px; z-index: 1000;">
        <span class="theme-icon">🌙</span>
    </button>
    <div class="error-container">
        <h1 class="error-code">404</h1>
        <p class="error-message">页面未找到</p>
        <p class="error-description">抱歉，您访问的页面不存在或已被移除。</p>
        <div class="error-actions">
            <a href="<%= request.getContextPath() %>/index.jsp" class="btn-home">返回首页</a>
        </div>
    </div>
</body>
</html>
