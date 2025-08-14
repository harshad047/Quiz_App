package com.tss.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.tss.model.Question;
import com.tss.service.QuizService;

@WebServlet("/question")
public class QuestionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private QuizService quizService;

    public QuestionServlet() {
        super();
        this.quizService = new QuizService();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("login.html");
            return;
        }

        try {
            if (session.getAttribute("quizQuestions") == null) {
                quizService.initializeQuiz(session);
            }

            if (quizService.hasNextQuestion(session)) {
                Question question = quizService.getCurrentQuestion(session);
                int currentIndex = (int) session.getAttribute("currentQuestionIndex") + 1; // display purpose
                int totalQuestions = quizService.getTotalQuestions();

                response.setContentType("text/html");
                PrintWriter out = response.getWriter();

                out.println("<!DOCTYPE html>");
                out.println("<html lang='en'>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<title>Quiz Question</title>");
                out.println("<style>");
                out.println("* { box-sizing: border-box; margin: 0; padding: 0; }");
                out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(to right, #eef2f3, #8e9eab); display: flex; justify-content: center; align-items: center; height: 100vh; position: relative; overflow: hidden; }");
                out.println(".shape { position: absolute; opacity: 0.08; z-index: 0; }");
                out.println(".circle { width: 200px; height: 200px; background: #007BFF; border-radius: 50%; top: 10%; left: 10%; }");
                out.println(".triangle { width: 0; height: 0; border-left: 100px solid transparent; border-right: 100px solid transparent; border-bottom: 180px solid #007BFF; bottom: 15%; right: 10%; }");
                out.println(".container { background: white; padding: 30px; border-radius: 12px; width: 500px; box-shadow: 0 4px 12px rgba(0,0,0,0.2); z-index: 1; text-align: center; }");
                out.println(".question-icon { width: 80px; height: 80px; background: #007BFF; color: white; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 2.5rem; margin: 0 auto 20px auto; }");
                out.println("h2 { color: #333; margin-bottom: 10px; }");
                out.println("p { margin-bottom: 20px; font-size: 1.1rem; }");
                out.println(".option { margin: 10px 0; font-size: 1rem; text-align: left; }");
                out.println("input[type='radio'] { margin-right: 10px; }");
                out.println("button { width: 100%; padding: 12px; background-color: #007BFF; color: white; font-weight: bold; border: none; border-radius: 6px; font-size: 1rem; cursor: pointer; transition: background-color 0.3s; }");
                out.println("button:hover { background-color: #0056b3; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<div class='shape circle'></div>");
                out.println("<div class='shape triangle'></div>");
                out.println("<div class='container'>");
                out.println("<div class='question-icon'>?</div>");
                out.println("<h2>Question " + currentIndex + " of " + totalQuestions + "</h2>");
                out.println("<form action='question' method='post'>");
                out.println("<input type='hidden' name='questionId' value='" + question.getId() + "' />");
                out.println("<p>" + question.getQuestionText() + "</p>");

                out.println("<div class='option'><label><input type='radio' name='answer' value='1' required /> " + question.getOption1() + "</label></div>");
                out.println("<div class='option'><label><input type='radio' name='answer' value='2' /> " + question.getOption2() + "</label></div>");
                out.println("<div class='option'><label><input type='radio' name='answer' value='3' /> " + question.getOption3() + "</label></div>");
                out.println("<div class='option'><label><input type='radio' name='answer' value='4' /> " + question.getOption4() + "</label></div>");

                out.println("<button type='submit'>Next</button>");
                out.println("</form>");
                out.println("</div>");
                out.println("</body></html>");

            } else {
                response.sendRedirect("score");
            }
        } catch (SQLException e) {
            response.setContentType("text/html");
            response.getWriter().println("<h3>Error loading question: " + e.getMessage() + "</h3>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("user") == null) {
            response.sendRedirect("login.html");
            return;
        }

        try {
            int questionId = Integer.parseInt(request.getParameter("questionId"));
            int selectedOption = Integer.parseInt(request.getParameter("answer"));
            quizService.processAnswer(session, questionId, selectedOption);
            response.sendRedirect("question");
        } catch (SQLException e) {
            response.setContentType("text/html");
            response.getWriter().println("<h3>Error processing answer: " + e.getMessage() + "</h3>");
        }
    }
}
