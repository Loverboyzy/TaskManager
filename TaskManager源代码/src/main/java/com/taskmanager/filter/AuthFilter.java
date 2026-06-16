package com.taskmanager.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录验证过滤器
 */
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 获取请求URI
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();

        // 排除不需要登录验证的路径
        if (uri.endsWith("/user/login") || uri.endsWith("/user/register")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        // 检查用户是否登录
        if (session == null || session.getAttribute("user") == null) {
            // 未登录，重定向到登录页面
            resp.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        // 已登录，继续请求
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
