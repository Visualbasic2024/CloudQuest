package com.example.cloudquest.logic;

import com.example.cloudquest.data.QuestionRepository;
import com.example.cloudquest.model.Question;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Manages CloudQuest quiz sessions.
 *
 * Responsible for loading questions, evaluating answers,
 * managing question progression and tracking incorrect answers.
 *
 * Supports standard quizzes and incorrect-question revision.
 */
public class QuizManager {

    // Question repository
    private final QuestionRepository questionRepository;

    // Current quiz session
    private List<Question> questions;
    private final List<String> missedQuestionIds;

    private String selectedTier;
    private int currentQuestionIndex;
    private int correctAnswerCount;

    private boolean answerSubmitted;
    private boolean lastAnswerCorrect;
    private boolean revisionMode;

    /**
     * Initialises the quiz manager.
     */
    public QuizManager() {

        questionRepository = new QuestionRepository();

        questions = new ArrayList<>();
        missedQuestionIds = new ArrayList<>();

        selectedTier = Question.FOUNDATIONAL;
        currentQuestionIndex = 0;
        correctAnswerCount = 0;

        answerSubmitted = false;
        lastAnswerCorrect = false;
        revisionMode = false;
    }

    /**
     * Loads a standard quiz for the selected learning tier.
     *
     * @param tier selected learning tier
     */
    public void loadQuiz(String tier) {

        selectedTier = tier;

        questions = new ArrayList<>(
                questionRepository.getQuestions(tier)
        );

        revisionMode = false;

        resetSession();
    }

    /**
     * Loads previously incorrectly answered questions.
     *
     * @param tier selected learning tier
     * @param questionIds IDs of incorrect questions
     */
    public void loadRevisionQuiz(
            String tier,
            List<String> questionIds) {

        selectedTier = tier;

        questions = new ArrayList<>(
                questionRepository.getQuestionsByIds(
                        questionIds
                )
        );

        revisionMode = true;

        resetSession();
    }

    /**
     * Resets the current quiz session.
     */
    private void resetSession() {

        currentQuestionIndex = 0;
        correctAnswerCount = 0;

        answerSubmitted = false;
        lastAnswerCorrect = false;

        missedQuestionIds.clear();
    }

    /**
     * Returns the current question.
     *
     * @return current question or null if unavailable
     */
    public Question getCurrentQuestion() {

        if (isQuizComplete()) {
            return null;
        }

        return questions.get(currentQuestionIndex);
    }

    /**
     * Evaluates a single-choice answer.
     *
     * @param selectedAnswerIndex selected option index
     * @return true if the answer is correct
     */
    public boolean evaluateAnswer(int selectedAnswerIndex) {

        Question question = getCurrentQuestion();

        if (question == null
                || answerSubmitted
                || !Question.SINGLE_CHOICE.equals(
                question.getQuestionType())) {

            return false;
        }

        // Validate the selected option
        if (selectedAnswerIndex < 0
                || selectedAnswerIndex
                >= question.getOptions().size()) {

            return false;
        }

        boolean isCorrect =
                selectedAnswerIndex
                        == question.getCorrectAnswerIndex();

        recordAnswer(question, isCorrect);

        return isCorrect;
    }

    /**
     * Evaluates a matching exercise.
     *
     * All required pairs must be correct for the
     * question to receive one point.
     *
     * @param submittedPairs user's matching answers
     * @return true if all pairs are correct
     */
    public boolean evaluateAnswer(
            Map<String, String> submittedPairs) {

        Question question = getCurrentQuestion();

        if (question == null
                || answerSubmitted
                || submittedPairs == null
                || !Question.MATCHING.equals(
                question.getQuestionType())) {

            return false;
        }

        Map<String, String> correctPairs =
                question.getMatchingPairs();

        // Require every pair to be submitted
        if (!submittedPairs.keySet().equals(
                correctPairs.keySet())
                || submittedPairs.containsValue(null)
                || submittedPairs.containsValue("")) {

            return false;
        }

        // All submitted pairs must match the correct pairs
        boolean isCorrect =
                correctPairs.equals(submittedPairs);

        recordAnswer(question, isCorrect);

        return isCorrect;
    }

    /**
     * Records the result of a submitted answer.
     *
     * @param question answered question
     * @param isCorrect correctness of the answer
     */
    private void recordAnswer(
            Question question,
            boolean isCorrect) {

        answerSubmitted = true;
        lastAnswerCorrect = isCorrect;

        if (isCorrect) {

            correctAnswerCount++;

        } else {

            String questionId = question.getQuestionId();

            if (!missedQuestionIds.contains(questionId)) {

                missedQuestionIds.add(questionId);
            }
        }
    }

    /**
     * Advances to the next question.
     *
     * A question must be answered before proceeding.
     *
     * @return true if another question is available
     */
    public boolean nextQuestion() {

        if (isQuizComplete() || !answerSubmitted) {

            return false;
        }

        currentQuestionIndex++;

        answerSubmitted = false;
        lastAnswerCorrect = false;

        return !isQuizComplete();
    }

    /**
     * Checks whether the quiz session has ended.
     *
     * @return true if no questions remain
     */
    public boolean isQuizComplete() {

        return currentQuestionIndex >= questions.size();
    }

    /**
     * Returns the current question number.
     */
    public int getCurrentQuestionNumber() {

        return Math.min(
                currentQuestionIndex + 1,
                questions.size()
        );
    }

    /**
     * Returns the current question index.
     */
    public int getCurrentQuestionIndex() {

        return currentQuestionIndex;
    }

    /**
     * Returns the total number of questions.
     */
    public int getTotalQuestions() {

        return questions.size();
    }

    /**
     * Returns the number of correctly answered questions.
     */
    public int getCorrectAnswerCount() {

        return correctAnswerCount;
    }

    /**
     * Returns the number of incorrectly answered questions.
     */
    public int getIncorrectAnswerCount() {

        return missedQuestionIds.size();
    }

    /**
     * Returns a copy of the incorrectly answered question IDs.
     */
    public List<String> getMissedQuestionIds() {

        return new ArrayList<>(missedQuestionIds);
    }

    /**
     * Returns the incorrectly answered question objects.
     */
    public List<Question> getMissedQuestions() {

        return questionRepository.getQuestionsByIds(
                missedQuestionIds
        );
    }

    /**
     * Returns the explanation after an answer is submitted.
     */
    public String getCurrentExplanation() {

        Question question = getCurrentQuestion();

        if (question == null || !answerSubmitted) {

            return "";
        }

        return question.getExplanation();
    }

    /**
     * Checks whether the current answer has been submitted.
     */
    public boolean isAnswerSubmitted() {

        return answerSubmitted;
    }

    /**
     * Returns the correctness of the most recent
     * accepted answer to the current question.
     */
    public boolean wasLastAnswerCorrect() {

        return answerSubmitted && lastAnswerCorrect;
    }

    /**
     * Returns the selected learning tier.
     */
    public String getSelectedTier() {

        return selectedTier;
    }

    /**
     * Checks whether the session is a revision quiz.
     */
    public boolean isRevisionMode() {

        return revisionMode;
    }
}
