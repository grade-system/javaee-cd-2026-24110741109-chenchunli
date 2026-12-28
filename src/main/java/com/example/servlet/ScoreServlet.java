package com.example.servlet;

import com.example.common.AppException;
import com.example.entity.ClassInfo;
import com.example.entity.ScoreRecord;
import com.example.entity.User;
import com.example.service.ClassService;
import com.example.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 教师端成绩管理：列表（班级/科目/关键字/分页）、录入、修改、删除、留痕、导出
 */
@WebServlet("/scores")
public class ScoreServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();
    private final ClassService classService = new ClassService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            showAddForm(request, response);
            return;
        }
        if ("edit".equals(action)) {
            showEdit(request, response);
            return;
        }
        if ("logs".equals(action)) {
            showLogs(request, response);
            return;
        }
        if ("export".equals(action)) {
            exportCsv(request, response);
            return;
        }
        showList(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("update".equals(action)) {
            doUpdate(request, response);
            return;
        }
        if ("delete".equals(action)) {
            doDeleteScore(request, response);
            return;
        }
        doAdd(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer classId = parseInteger(request.getParameter("classId"));
        String subject = request.getParameter("subject");
        String keyword = request.getParameter("keyword");
        int page = Math.max(1, parseInt(request.getParameter("page"), 1));

        double[] summary = scoreService.summary(classId, subject, keyword);
        List<ScoreRecord> list = scoreService.search(classId, subject, keyword, page);
        request.setAttribute("scoreList", list);
        request.setAttribute("total", (int) summary[0]);
        request.setAttribute("average", String.format("%.1f", summary[1]));
        request.setAttribute("passRate", String.format("%.1f", summary[2]));
        request.setAttribute("page", page);
        request.setAttribute("totalPages", scoreService.totalPages(summary[0]));
        request.setAttribute("classId", classId);
        request.setAttribute("subject", subject);
        request.setAttribute("keyword", keyword);
        request.setAttribute("classes", classService.list());
        request.setAttribute("subjects", scoreService.subjects());
        request.getRequestDispatcher("/WEB-INF/views/scores.jsp").forward(request, response);
    }

    private void showEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseInteger(request.getParameter("id"));
        ScoreRecord record = id == null ? null : scoreService.get(id);
        if (record == null) {
            response.sendRedirect(request.getContextPath() + "/scores");
            return;
        }
        request.setAttribute("record", record);
        request.getRequestDispatcher("/WEB-INF/views/edit.jsp").forward(request, response);
    }

    private void showLogs(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentNo = request.getParameter("studentNo");
        request.setAttribute("logs", scoreService.logs(50, studentNo));
        request.setAttribute("studentNo", studentNo);
        request.getRequestDispatcher("/WEB-INF/views/logs.jsp").forward(request, response);
    }

    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String studentNo = request.getParameter("studentNo");
        String subject = request.getParameter("subject");
        String scoreText = request.getParameter("score");
        try {
            double score = Double.parseDouble(scoreText);
            scoreService.add(studentNo, subject, score);
            response.sendRedirect(request.getContextPath() + "/scores?ok=1");
        } catch (NumberFormatException e) {
            forwardAddError(request, response, "分数必须是数字", studentNo, subject, scoreText);
        } catch (AppException e) {
            forwardAddError(request, response, e.getMessage(), studentNo, subject, scoreText);
        }
    }

    private void forwardAddError(HttpServletRequest request, HttpServletResponse response, String message,
                                 String studentNo, String subject, String scoreText)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.setAttribute("studentNo", studentNo);
        request.setAttribute("subject", subject);
        request.setAttribute("score", scoreText);
        showAddForm(request, response);
    }

    /** 录入页：学生下拉 + 科目下拉 */
    void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("students", new com.example.service.UserService().students());
        request.setAttribute("subjects", scoreService.subjects());
        request.getRequestDispatcher("/WEB-INF/views/add.jsp").forward(request, response);
    }

    private void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseInteger(request.getParameter("id"));
        String scoreText = request.getParameter("score");
        String operator = request.getParameter("operator");
        try {
            double score = Double.parseDouble(scoreText);
            scoreService.updateScore(id == null ? -1 : id, score, operator);
            response.sendRedirect(request.getContextPath() + "/scores?updated=1");
        } catch (NumberFormatException e) {
            forwardEditError(request, response, id, "分数必须是数字");
        } catch (AppException e) {
            forwardEditError(request, response, id, e.getMessage());
        }
    }

    private void forwardEditError(HttpServletRequest request, HttpServletResponse response,
                                  Integer id, String message) throws ServletException, IOException {
        ScoreRecord record = id == null ? null : scoreService.get(id);
        if (record == null) {
            response.sendRedirect(request.getContextPath() + "/scores");
            return;
        }
        request.setAttribute("error", message);
        request.setAttribute("record", record);
        request.getRequestDispatcher("/WEB-INF/views/edit.jsp").forward(request, response);
    }

    private void doDeleteScore(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseInteger(request.getParameter("id"));
        String operator = request.getParameter("operator");
        try {
            scoreService.deleteScore(id == null ? -1 : id, operator);
            response.sendRedirect(request.getContextPath() + "/scores?deleted=1");
        } catch (AppException e) {
            response.sendRedirect(request.getContextPath() + "/scores?error="
                    + URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }

    /** 导出当前筛选结果为 CSV（带 BOM，Excel 直接打开不乱码） */
    private void exportCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer classId = parseInteger(request.getParameter("classId"));
        String subject = request.getParameter("subject");
        String keyword = request.getParameter("keyword");
        List<ScoreRecord> list = scoreService.listForExport(classId, subject, keyword);

        String fileName = "scores-" + new SimpleDateFormat("yyyyMMddHHmm").format(new java.util.Date()) + ".csv";
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        PrintWriter out = response.getWriter();
        out.write('\uFEFF');
        out.println("学号,姓名,班级,科目,分数,是否及格,录入时间,修改人,修改时间");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (ScoreRecord r : list) {
            out.println(csv(r.getStudentNo()) + "," + csv(r.getStudentName()) + "," + csv(r.getClassName())
                    + "," + csv(r.getSubject()) + "," + r.getScore() + "," + (r.isPass() ? "及格" : "不及格")
                    + "," + (r.getCreateTime() == null ? "" : fmt.format(r.getCreateTime()))
                    + "," + csv(r.getModifier())
                    + "," + (r.getUpdateTime() == null ? "" : fmt.format(r.getUpdateTime())));
        }
        out.flush();
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseInt(String value, int def) {
        Integer v = parseInteger(value);
        return v == null ? def : v;
    }

    /** 供其他 Servlet 复用：当前登录用户显示名 */
    static String operatorOf(HttpServletRequest request) {
        User user = (User) request.getSession(false).getAttribute("loginUser");
        return user.getRealName();
    }
}
