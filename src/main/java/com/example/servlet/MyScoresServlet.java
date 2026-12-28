package com.example.servlet;

import com.example.entity.ScoreRecord;
import com.example.entity.User;
import com.example.service.ScoreRecordService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 学生端控制层：只展示当前登录学生本人的成绩与汇总，不接受任何学号参数，避免越权查询他人
 */
@WebServlet("/my-scores")
public class MyScoresServlet extends HttpServlet {

    private final ScoreRecordService scoreRecordService = new ScoreRecordService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!user.isStudent()) {
            response.sendRedirect(request.getContextPath() + "/scores");
            return;
        }
        try {
            List<ScoreRecord> list = scoreRecordService.listByStudentNo(user.getStudentNo());
            double sum = 0;
            int pass = 0;
            for (ScoreRecord r : list) {
                sum += r.getScore();
                if (r.getScore() >= 60) {
                    pass++;
                }
            }
            request.setAttribute("scoreList", list);
            request.setAttribute("studentName", user.getDisplayName());
            request.setAttribute("studentNo", user.getStudentNo());
            request.setAttribute("total", String.format("%.1f", sum));
            request.setAttribute("average", String.format("%.1f", list.isEmpty() ? 0 : sum / list.size()));
            request.setAttribute("passCount", pass);
            request.getRequestDispatcher("my-scores.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("my-scores.jsp").forward(request, response);
        }
    }
}
