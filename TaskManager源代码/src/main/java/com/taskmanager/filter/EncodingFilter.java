package com.taskmanager.filter;

import jakarta.servlet.*;
import java.io.IOException;

/**
 * 编码过滤器
 */
public class EncodingFilter implements Filter {
    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String encodingParam = filterConfig.getInitParameter("encoding");
        if (encodingParam != null && !encodingParam.trim().isEmpty()) {
            encoding = encodingParam;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 设置请求和响应的字符编码
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);

        // 注意: 不在这里设置Content-Type，让各个Servlet根据实际情况设置
        // 如果在这里设置text/html，会覆盖后续Servlet中设置的application/json

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
