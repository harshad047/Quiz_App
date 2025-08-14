package com.tss.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.sql.Timestamp;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.tss.dao.ResultDAO;
import com.tss.model.Result;
import com.tss.model.User;
import com.tss.service.QuizService;

@WebServlet("/score")
public class ScoreServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private QuizService quizService;
    private ResultDAO resultDAO;

    public ScoreServlet() {
        super();
        this.quizService = new QuizService();
        this.resultDAO = new ResultDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int score = quizService.getFinalScore(session);
        User user = (User) session.getAttribute("user");

        try {
            Timestamp now = new Timestamp(System.currentTimeMillis());
            Result result = new Result(0, user.getId(), score, now, user.getUsername());
            resultDAO.saveResult(result);

            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Quiz Result</title>");
            out.println("<style>");
            out.println("* { box-sizing: border-box; margin: 0; padding: 0; }");
            out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(to right, #eef2f3, #8e9eab); display: flex; justify-content: center; align-items: center; height: 100vh; position: relative; overflow: hidden; }");
            out.println(".shape { position: absolute; opacity: 0.08; z-index: 0; }");
            out.println(".circle { width: 200px; height: 200px; background: #007BFF; border-radius: 50%; top: 10%; left: 10%; }");
            out.println(".triangle { width: 0; height: 0; border-left: 100px solid transparent; border-right: 100px solid transparent; border-bottom: 180px solid #007BFF; bottom: 15%; right: 10%; }");
            out.println(".container { background: white; padding: 40px; border-radius: 15px; width: 450px; box-shadow: 0 4px 15px rgba(0,0,0,0.2); text-align: center; z-index: 1; }");
            out.println(".score-icon { width: 90px; height: 90px; background: #007BFF; color: white; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 2.5rem; margin: 0 auto 20px auto; }");
            out.println("h2 { color: #333; margin-bottom: 15px; }");
            out.println("p { margin-bottom: 10px; font-size: 1.1rem; }");
            out.println(".score-value { font-size: 2rem; font-weight: bold; color: #007BFF; margin: 15px 0; }");
            out.println("button { width: 100%; padding: 12px; background-color: #007BFF; color: white; font-weight: bold; border: none; border-radius: 6px; font-size: 1rem; cursor: pointer; transition: background-color 0.3s; }");
            out.println("button:hover { background-color: #0056b3; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='shape circle'></div>");
            out.println("<div class='shape triangle'></div>");
            out.println("<div class='container'>");
            out.println("<div class='score-icon'>&#127942;</div>"); // Trophy emoji
            out.println("<h2>Quiz Completed!</h2>");
            out.println("<p>Hello, <strong>" + user.getUsername() + "</strong></p>");
            out.println("<p class='score-value'>" + score + " Points</p>");
            out.println("<p>Completed on: " + now + "</p>");
            out.println("<form action='logout' method='post'>");
            out.println("<button type='submit'>Logout</button>");
            out.println("</form>");
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

            session.invalidate();

        } catch (SQLException e) {
            response.setContentType("text/html");
            response.getWriter().println("<h3>Error saving score: " + e.getMessage() + "</h3>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
