package com.example.servlet;

import com.example.common.AppException;
import com.example.entity.ScoreRecord;
import com.example.entity.StudentTrend;
import com.example.entity.User;
import com.example.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 学生端：只展示本人成绩与趋势，学号取自会话，不接受任何外部学号参数
 */
@WebServlet("/my-scores")
public class MyScoresServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("loginUser");
        try {
            List<ScoreRecord> list = scoreService.myScores(user.getStudentNo());
            List<StudentTrend> trend = scoreService.myTrend(user.getStudentNo());
            double[] summary = scoreService.studentSummary(list);

            request.setAttribute("scoreList", list);
            request.setAttribute("trend", trend);
            request.setAttribute("totalScore", String.format("%.1f", summary[0]));
            request.setAttribute("average", String.format("%.1f", summary[1]));
            request.setAttribute("passCount", (int) summary[2]);
            request.getRequestDispatcher("/WEB-INF/views/my-scores.jsp").forward(request, response);
        } catch (AppException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/my-scores.jsp").forward(request, response);
        }
    }
}
