package com.example.servlet;

import com.example.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 教师端统计：科目维度与班级维度 */
@WebServlet("/stats")
public class StatsServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("subjectStats", scoreService.subjectStats());
        request.setAttribute("classStats", scoreService.classStats());
        request.setAttribute("totalRecords", scoreService.countAll());
        request.getRequestDispatcher("/WEB-INF/views/stats.jsp").forward(request, response);
    }
}
