package com.tss.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.servlet.http.HttpSession;

import com.tss.dao.QuestionDAO;
import com.tss.model.Question;

public class QuizService {
    private QuestionDAO questionDAO = new QuestionDAO();
    private static final int TOTAL_QUESTIONS = 10;

    public void initializeQuiz(HttpSession session) throws SQLException {
        List<Question> allQuestions = questionDAO.getAllQuestions();
        Collections.shuffle(allQuestions); // Randomize order
        List<Question> quizQuestions = allQuestions.subList(0, Math.min(TOTAL_QUESTIONS, allQuestions.size()));

        session.setAttribute("quizQuestions", quizQuestions);
        session.setAttribute("currentQuestionIndex", 0);
        session.setAttribute("score", 0);
        session.setAttribute("answers", new ArrayList<Integer>());
    }

    public Question getCurrentQuestion(HttpSession session) {
        List<Question> quizQuestions = (List<Question>) session.getAttribute("quizQuestions");
        int currentIndex = (int) session.getAttribute("currentQuestionIndex");
        if (quizQuestions != null && currentIndex < quizQuestions.size()) {
            return quizQuestions.get(currentIndex);
        }
        return null;
    }

    public void processAnswer(HttpSession session, int questionId, int selectedOption) throws SQLException {
        List<Question> quizQuestions = (List<Question>) session.getAttribute("quizQuestions");
        int currentIndex = (int) session.getAttribute("currentQuestionIndex");

        Question question = quizQuestions.get(currentIndex);
        if (question != null && selectedOption == question.getCorrectOption()) {
            session.setAttribute("score", (int) session.getAttribute("score") + 1);
        }
        List<Integer> answers = (List<Integer>) session.getAttribute("answers");
        answers.add(selectedOption);
        session.setAttribute("answers", answers);
        session.setAttribute("currentQuestionIndex", currentIndex + 1);
    }

    public boolean hasNextQuestion(HttpSession session) {
        int currentIndex = (int) session.getAttribute("currentQuestionIndex");
        List<Question> quizQuestions = (List<Question>) session.getAttribute("quizQuestions");
        return quizQuestions != null && currentIndex < quizQuestions.size();
    }

    public int getFinalScore(HttpSession session) {
        return (int) session.getAttribute("score");
    }

    public int getTotalQuestions() {
        return TOTAL_QUESTIONS;
    }
}
