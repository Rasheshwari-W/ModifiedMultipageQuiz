package com.quizapp.servlets;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.quizapp.model.Question;
import com.quizapp.util.QuestionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class QuestionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int QUIZ_SIZE = 5;
    private static final int TIMER_SECONDS = 30;

    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("index.html");
            return;
        }

        // restart if query param set
        if ("true".equalsIgnoreCase(req.getParameter("restart"))) {
            session.removeAttribute("questions");
            session.removeAttribute("currentIndex");
            session.removeAttribute("answers");
            session.removeAttribute("score");
        }

        List<Question> questions = (List<Question>) session.getAttribute("questions");
        Integer currentIndex = (Integer) session.getAttribute("currentIndex");
        Map<Integer, String> answers = (Map<Integer, String>) session.getAttribute("answers");
        Integer score = (Integer) session.getAttribute("score");

        if (questions == null) {
            questions = QuestionUtil.getRandomQuestions(QUIZ_SIZE);
            session.setAttribute("questions", questions);
            currentIndex = 0;
            answers = new HashMap<>();
            score = 0;
            session.setAttribute("currentIndex", currentIndex);
            session.setAttribute("answers", answers);
            session.setAttribute("score", score);
        }
        if (currentIndex == null) { currentIndex = 0; session.setAttribute("currentIndex", currentIndex); }
        if (answers == null) { answers = new HashMap<>(); session.setAttribute("answers", answers); }
        if (score == null) { score = 0; session.setAttribute("score", score); }

        if (currentIndex >= questions.size()) {
            resp.sendRedirect("finalScore");
            return;
        }

        Question q = questions.get(currentIndex);
        // get selected option if any
        String selected = answers.get(q.getId());

        resp.setContentType("text/html; charset=UTF-8");
        StringBuilder html = new StringBuilder();

        html.append("<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>")
            .append("<title>Question ").append(currentIndex + 1).append("</title>")
            .append("<link rel='stylesheet' href='css/style.css'>")
            // inline small styles for progress fraction
            .append("<style>.progress{height:10px;background:#eef5ff;border-radius:8px;overflow:hidden}.progress-bar{height:100%;background:linear-gradient(90deg,#4caf50,#1976d2);width:")
            .append((int)(100.0 * currentIndex / questions.size()))
            .append("%}</style>")
            // Timer JS
            .append("<script>")
            .append("let timeLeft=").append(TIMER_SECONDS).append(";")
            .append("function tick(){const el=document.getElementById('timeLeft'); if(!el) return; el.textContent=timeLeft; if(timeLeft<=0){ clearInterval(window._t); // auto-submit with no action (treated as next/auto)")
            .append(" document.getElementById('autoSubmit').value='timeout'; document.getElementById('quizForm').submit(); return; } timeLeft--; }")
            .append("window.addEventListener('load', function(){ tick(); window._t=setInterval(tick,1000); });")
            .append("</script>")
            .append("</head><body>");

        html.append("<div class='container card'>");
        html.append("<div class='top-row'><div>Question ").append(currentIndex + 1).append(" / ").append(questions.size()).append("</div>")
            .append("<div class='timer'>Time left: <span id='timeLeft'>").append(TIMER_SECONDS).append("</span>s</div></div>");

        html.append("<div class='progress'><div class='progress-bar'></div></div>");

        html.append("<h3>").append(esc(q.getQuestionText())).append("</h3>");

        // form posts to SubmitAnswerServlet
        html.append("<form id='quizForm' action='submitAnswer' method='post'>");

        // hidden field to denote auto/explicit action
        html.append("<input type='hidden' id='autoSubmit' name='autoAction' value=''>");

        // show options row-wise; pre-select if selected equals option letter
        html.append("<div class='options'>");
        html.append(renderOption("A", q.getOptionA(), selected));
        html.append(renderOption("B", q.getOptionB(), selected));
        html.append(renderOption("C", q.getOptionC(), selected));
        html.append(renderOption("D", q.getOptionD(), selected));
        html.append("</div>");

        // action buttons: previous, skip, next
        html.append("<div class='actions'>");
        // previous button disabled on first question
        if (currentIndex > 0) {
            html.append("<button class='btn btn-light' type='submit' name='action' value='prev'>Previous</button>");
        } else {
            html.append("<button class='btn btn-light' type='button' disabled>Previous</button>");
        }
        html.append("<button class='btn btn-secondary' type='submit' name='action' value='skip'>Skip</button>");
        html.append("<button class='btn' type='submit' name='action' value='next'>Next</button>");
        html.append("<a class='btn btn-logout' href='logout' style='margin-left:auto'>Logout</a>");
        html.append("</div>");

        html.append("</form>");
        html.append("</div>"); // card
        html.append("</body></html>");

        resp.getWriter().write(html.toString());
    }

    private String renderOption(String code, String label, String selected) {
        StringBuilder sb = new StringBuilder();
        String checked = (selected != null && selected.equalsIgnoreCase(code)) ? "checked" : "";
        sb.append("<label class='opt'>")
          .append("<input type='radio' name='answer' value='").append(code).append("' ").append(checked).append(">")
          .append("<span class='opt-text'>").append(esc(label)).append("</span>")
          .append("</label>");
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }
}
