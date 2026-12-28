package com.example.filter;

import com.example.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与角色校验过滤器：
 * 1) 未登录访问受保护路径时重定向到登录页；
 * 2) 学生（STUDENT）只能访问 /my-scores，访问 /scores、/stats 一律跳回学生页；
 * 3) 教师（TEACHER）访问 /my-scores 时跳回管理页。
 * 白名单：/login、/logout、/health（健康检查供部署自检使用，不需要登录）。
 */
@WebFilter(urlPatterns = {"/scores", "/stats", "/my-scores"})
public class AuthFilter implements Filter {

    private static final String STUDENT_HOME = "/my-scores";
    private static final String TEACHER_HOME = "/scores";

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if ("/health".equals(path) || "/login".equals(path) || "/logout".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 角色分流：防止学生越权访问管理端，也防止教师误入学生页
        if (user.isStudent() && !STUDENT_HOME.equals(path)) {
            resp.sendRedirect(req.getContextPath() + STUDENT_HOME);
            return;
        }
        if (!user.isStudent() && STUDENT_HOME.equals(path)) {
            resp.sendRedirect(req.getContextPath() + TEACHER_HOME);
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
