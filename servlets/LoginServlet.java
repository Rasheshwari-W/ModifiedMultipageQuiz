package com.quizapp.servlets;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.quizapp.db.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        String sql = "SELECT id, username FROM users WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                HttpSession session = req.getSession();
                session.setAttribute("user", username);
                session.setAttribute("userId", userId);
                // clear any old quiz state
                session.removeAttribute("questions");
                session.removeAttribute("currentIndex");
                session.removeAttribute("answers");
                session.removeAttribute("score");
                resp.sendRedirect("quiz.html"); // instruction page
            } else {
                resp.getWriter().println("Invalid credentials. <a href='index.html'>Back</a>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.getWriter().println("Error during login: " + e.getMessage());
        }
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect("index.html");
    }
}
