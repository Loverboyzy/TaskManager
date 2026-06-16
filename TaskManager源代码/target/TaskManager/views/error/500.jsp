<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - 服务器错误</title>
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
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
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
            color: #f5576c;
            text-decoration: none;
            border-radius: 5px;
            font-weight: 600;
            transition: transform 0.2s;
            margin: 0 10px;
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
        <h1 class="error-code">500</h1>
        <p class="error-message">服务器内部错误</p>
        <p class="error-description">抱歉，服务器遇到了一个错误，无法完成您的请求。</p>

        <%-- 显示详细错误信息（开发环境） --%>
        <% if (exception != null) { %>
        <div style="background: rgba(255,255,255,0.95); color: #333; padding: 20px; margin: 20px auto; max-width: 800px; border-radius: 10px; text-align: left; overflow: auto; max-height: 400px;">
            <h3 style="color: #e74c3c; margin-top: 0;">错误详情：</h3>
            <p><strong>异常类型：</strong><%= exception.getClass().getName() %></p>
            <p><strong>错误消息：</strong><%= exception.getMessage() %></p>
            <h4>堆栈跟踪：</h4>
            <pre style="background: #f8f9fa; padding: 10px; border-radius: 5px; font-size: 12px; overflow-x: auto;"><%
                java.io.StringWriter sw = new java.io.StringWriter();
                java.io.PrintWriter pw = new java.io.PrintWriter(sw);
                exception.printStackTrace(pw);
                out.print(sw.toString());
            %></pre>
        </div>
        <% } %>

        <div class="error-actions">
            <a href="<%= request.getContextPath() %>/index.jsp" class="btn-home">返回首页</a>
            <a href="javascript:history.back()" class="btn-home">返回上一页</a>
        </div>
    </div>
</body>
</html>
