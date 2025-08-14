package com.tss.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.tss.dao.UserDAO;
import com.tss.model.User;
import com.tss.service.QuizService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private UserDAO userDAO;
	private QuizService quizService;

	public LoginServlet() {
		super();
		this.userDAO = new UserDAO();
		this.quizService = new QuizService();
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String username = request.getParameter("username");
		String password = request.getParameter("password");

		try {
			User user = userDAO.loginUser(username, password);

			if (user != null) {
				// Successful login
				HttpSession session = request.getSession();
				session.setAttribute("user", user);

				// Initialize quiz state
				quizService.initializeQuiz(session);

				// Redirect to question page
				response.sendRedirect("question");
			} else {
				// Failed login
				request.setAttribute("error", "Invalid username or password.");
				request.getRequestDispatcher("login.html").forward(request, response);
			}
		} catch (SQLException e) {
			// Error occurred
			request.setAttribute("error", "Login failed: " + e.getMessage());
			request.getRequestDispatcher("login.html").forward(request, response);
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// Redirect to login page if accessed via GET
		response.sendRedirect("login.html");
	}
}
