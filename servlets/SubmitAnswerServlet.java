package com.quizapp.servlets;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.quizapp.model.Question;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class SubmitAnswerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("index.html");
            return;
        }

        List<Question> questions = (List<Question>) session.getAttribute("questions");
        Integer currentIndex = (Integer) session.getAttribute("currentIndex");
        Map<Integer, String> answers = (Map<Integer, String>) session.getAttribute("answers");
        Integer score = (Integer) session.getAttribute("score");

        if (questions == null || currentIndex == null || answers == null || score == null) {
            resp.sendRedirect("question");
            return;
        }

        String action = req.getParameter("action"); // prev/next/skip
        String autoAction = req.getParameter("autoAction"); // "timeout" when auto submitted
        String userAnswer = req.getParameter("answer"); // may be null (no selection)

        // If autoAction indicated timeout, treat as 'next' but answer may be null
        if (autoAction != null && autoAction.equals("timeout")) {
            action = "next";
        }

        // Store current answer (even null to mark skipped)
        Question current = questions.get(currentIndex);
        if (userAnswer != null) {
            answers.put(current.getId(), userAnswer);
        } else {
            // if skip or no selection, store null (explicit skip or timeout)
            if ("skip".equalsIgnoreCase(action) || userAnswer == null) {
                answers.put(current.getId(), null);
            }
        }

        // Update score: only update score when moving forward and answer present
        // But to avoid double counting when moving back and forth, calculate score only on final page
        // Simpler: we won't increment score here persistently; final score computed in FinalScoreServlet

        // Update index based on action
        if ("prev".equalsIgnoreCase(action)) {
            if (currentIndex > 0) currentIndex = currentIndex - 1;
        } else if ("skip".equalsIgnoreCase(action) || "next".equalsIgnoreCase(action)) {
            if (currentIndex < questions.size() - 1) currentIndex = currentIndex + 1;
            else currentIndex = questions.size(); // end
        } else {
            // default go next
            if (currentIndex < questions.size() - 1) currentIndex++;
            else currentIndex = questions.size();
        }

        session.setAttribute("currentIndex", currentIndex);
        session.setAttribute("answers", answers);

        if (currentIndex >= questions.size()) {
            resp.sendRedirect("finalScore");
        } else {
            resp.sendRedirect("question");
        }
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect("question");
    }
}
