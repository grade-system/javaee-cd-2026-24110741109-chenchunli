package com.example.servlet;

import com.example.entity.User;
import com.example.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录控制层：GET 展示登录页，POST 校验账号口令并写入会话
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loginUser") != null) {
            User logged = (User) session.getAttribute("loginUser");
            response.sendRedirect(request.getContextPath() + (logged.isStudent() ? "/my-scores" : "/scores"));
            return;
        }
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        try {
            User user = userService.authenticate(username, password);
            if (user == null) {
                forwardError(request, response, "用户名或密码错误");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("loginUser", user);
            session.setMaxInactiveInterval(30 * 60);
            response.sendRedirect(request.getContextPath() + (user.isStudent() ? "/my-scores" : "/scores"));
        } catch (IllegalArgumentException e) {
            forwardError(request, response, e.getMessage());
        }
    }

    private void forwardError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.setAttribute("username", request.getParameter("username"));
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }
}
