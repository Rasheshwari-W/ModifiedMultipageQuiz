package com.quizapp.servlets;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

import com.quizapp.db.DBConnection;
import com.quizapp.model.Question;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class FinalScoreServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("index.html");
            return;
        }

        List<Question> questions = (List<Question>) session.getAttribute("questions");
        Map<Integer, String> answers = (Map<Integer, String>) session.getAttribute("answers");

        if (questions == null || answers == null) {
            resp.sendRedirect("question");
            return;
        }

        int total = questions.size();
        int score = 0;
        for (Question q : questions) {
            String userAns = answers.get(q.getId());
            if (userAns != null && userAns.equalsIgnoreCase(q.getCorrectOption())) {
                score++;
            }
        }

        // Save result to DB if userId present
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO results (user_id, score, total_questions) VALUES (?,?,?)")) {
                ps.setInt(1, userId);
                ps.setInt(2, score);
                ps.setInt(3, total);
                ps.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Render final page with review and Restart/Logout
        resp.setContentType("text/html; charset=UTF-8");
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>")
            .append("<title>Final Score</title>")
            .append("<link rel='stylesheet' href='css/style.css'>")
            .append("</head><body>")
            .append("<div class='container card' style='text-align:center'>")
            .append("<h2>Your Score</h2>")
            .append("<p style='font-size:28px;margin:8px 0'><strong>").append(score).append(" / ").append(total).append("</strong></p>")
            .append("<p style='color:#666'>Review:</p>");

        html.append("<div style='text-align:left;margin-top:12px'>");
        for (Question q : questions) {
            String userAns = answers.get(q.getId());
            html.append("<div style='padding:12px;border-bottom:1px solid #eee'>");
            html.append("<div style='font-weight:600'>").append(esc(q.getQuestionText())).append("</div>");
            html.append("<div style='margin-top:6px'>Your answer: <strong>").append(userAns == null ? "Skipped" : esc(optionText(userAns, q))).append("</strong></div>");
            html.append("<div>Correct answer: <strong>").append(esc(optionText(q.getCorrectOption(), q))).append("</strong></div>");
            html.append("</div>");
        }
        html.append("</div>");

        html.append("<div style='margin-top:18px'>")
            .append("<a class='btn' href='question?restart=true'>Restart Quiz</a>")
            .append("&nbsp;<a class='btn btn-logout' href='logout'>Logout</a>")
            .append("</div>");

        html.append("</div></body></html>");

        // clear quiz state but keep user login
        session.removeAttribute("questions");
        session.removeAttribute("currentIndex");
        session.removeAttribute("answers");

        resp.getWriter().write(html.toString());
    }

    private static String optionText(String code, Question q) {
        if (code == null) return "Skipped";
        switch (code.toUpperCase()) {
            case "A": return q.getOptionA();
            case "B": return q.getOptionB();
            case "C": return q.getOptionC();
            case "D": return q.getOptionD();
            default: return code;
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}
