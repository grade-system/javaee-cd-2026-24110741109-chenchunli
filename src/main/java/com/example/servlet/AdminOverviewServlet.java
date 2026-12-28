package com.example.servlet;

import com.example.entity.User;
import com.example.service.ScoreService;
import com.example.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 管理员 - 数据总览：用户数、成绩数、班级/科目统计与最近操作留痕 */
@WebServlet("/admin/overview")
public class AdminOverviewServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int admins = userService.list(User.ROLE_ADMIN, null).size();
        int teachers = userService.list(User.ROLE_TEACHER, null).size();
        int students = userService.list(User.ROLE_STUDENT, null).size();
        request.setAttribute("adminCount", admins);
        request.setAttribute("teacherCount", teachers);
        request.setAttribute("studentCount", students);
        request.setAttribute("recordCount", scoreService.countAll());
        request.setAttribute("classStats", scoreService.classStats());
        request.setAttribute("subjectStats", scoreService.subjectStats());
        request.setAttribute("logs", scoreService.logs(20, null));
        request.getRequestDispatcher("/WEB-INF/views/admin/overview.jsp").forward(request, response);
    }
}
