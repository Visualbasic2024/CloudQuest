package com.example.cloudquest.logic;

import com.example.cloudquest.model.Question;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for the CloudQuest QuizManager.
 *
 * Tests quiz initialisation, answer evaluation,
 * input validation, question progression, scoring,
 * revision functionality and session management.
 */
public class QuizManagerTest {

    private QuizManager quizManager;

    @Before
    public void setUp() {
        quizManager = new QuizManager();
    }

    // -------------------------------------------------
    // 1. Quiz initialisation and loading
    // -------------------------------------------------

    @Test
    public void testInitialState() {

        assertEquals(0, quizManager.getTotalQuestions());
        assertEquals(0, quizManager.getCorrectAnswerCount());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
        assertEquals(0, quizManager.getCurrentQuestionIndex());
        assertEquals(0, quizManager.getCurrentQuestionNumber());

        assertEquals(
                Question.FOUNDATIONAL,
                quizManager.getSelectedTier()
        );

        assertFalse(quizManager.isAnswerSubmitted());
        assertFalse(quizManager.wasLastAnswerCorrect());
        assertFalse(quizManager.isRevisionMode());
        assertTrue(quizManager.isQuizComplete());
        assertNull(quizManager.getCurrentQuestion());
    }

    @Test
    public void testLoadFoundationalQuiz() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        assertEquals(10, quizManager.getTotalQuestions());

        assertEquals(
                Question.FOUNDATIONAL,
                quizManager.getSelectedTier()
        );

        assertNotNull(quizManager.getCurrentQuestion());
        assertFalse(quizManager.isQuizComplete());
        assertFalse(quizManager.isRevisionMode());
    }

    @Test
    public void testLoadAssociateQuiz() {

        quizManager.loadQuiz(Question.ASSOCIATE);

        assertEquals(10, quizManager.getTotalQuestions());

        assertEquals(
                Question.ASSOCIATE,
                quizManager.getSelectedTier()
        );

        assertEquals(
                Question.ASSOCIATE,
                quizManager.getCurrentQuestion().getTier()
        );
    }

    @Test
    public void testLoadProfessionalQuiz() {

        quizManager.loadQuiz(Question.PROFESSIONAL);

        assertEquals(10, quizManager.getTotalQuestions());

        assertEquals(
                Question.PROFESSIONAL,
                quizManager.getSelectedTier()
        );

        assertEquals(
                Question.PROFESSIONAL,
                quizManager.getCurrentQuestion().getTier()
        );
    }

    @Test
    public void testInitialQuestionPosition() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        assertEquals(0, quizManager.getCurrentQuestionIndex());
        assertEquals(1, quizManager.getCurrentQuestionNumber());
    }

    // -------------------------------------------------
    // 2. Single-choice answer evaluation
    // -------------------------------------------------

    @Test
    public void testCorrectSingleChoiceAnswer() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int previousScore =
                quizManager.getCorrectAnswerCount();

        assertTrue(
                quizManager.evaluateAnswer(
                        question.getCorrectAnswerIndex()
                )
        );

        assertEquals(
                previousScore + 1,
                quizManager.getCorrectAnswerCount()
        );

        assertTrue(quizManager.isAnswerSubmitted());
        assertTrue(quizManager.wasLastAnswerCorrect());
    }

    @Test
    public void testIncorrectSingleChoiceAnswer() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int incorrectIndex =
                (question.getCorrectAnswerIndex() + 1)
                        % question.getOptions().size();

        int previousScore =
                quizManager.getCorrectAnswerCount();

        assertFalse(
                quizManager.evaluateAnswer(incorrectIndex)
        );

        assertEquals(
                previousScore,
                quizManager.getCorrectAnswerCount()
        );

        assertEquals(1, quizManager.getIncorrectAnswerCount());
        assertTrue(quizManager.isAnswerSubmitted());
        assertFalse(quizManager.wasLastAnswerCorrect());
    }

    @Test
    public void testNegativeAnswerIndex() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        int previousScore =
                quizManager.getCorrectAnswerCount();

        assertFalse(quizManager.evaluateAnswer(-1));

        assertFalse(quizManager.isAnswerSubmitted());

        assertEquals(
                previousScore,
                quizManager.getCorrectAnswerCount()
        );

        assertEquals(0, quizManager.getIncorrectAnswerCount());
    }

    @Test
    public void testAnswerIndexOutsideOptions() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int invalidIndex = question.getOptions().size();

        assertFalse(
                quizManager.evaluateAnswer(invalidIndex)
        );

        assertFalse(quizManager.isAnswerSubmitted());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
    }

    @Test
    public void testDuplicateSingleChoiceSubmission() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        int correctIndex = quizManager
                .getCurrentQuestion()
                .getCorrectAnswerIndex();

        assertTrue(
                quizManager.evaluateAnswer(correctIndex)
        );

        int scoreAfterFirstSubmission =
                quizManager.getCorrectAnswerCount();

        assertFalse(
                quizManager.evaluateAnswer(correctIndex)
        );

        assertEquals(
                scoreAfterFirstSubmission,
                quizManager.getCorrectAnswerCount()
        );

        assertTrue(quizManager.wasLastAnswerCorrect());
    }

    // -------------------------------------------------
    // 3. Matching answer evaluation
    // -------------------------------------------------

    @Test
    public void testCorrectMatchingAnswer() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> correctPairs =
                quizManager.getCurrentQuestion()
                        .getMatchingPairs();

        int previousScore =
                quizManager.getCorrectAnswerCount();

        assertTrue(
                quizManager.evaluateAnswer(correctPairs)
        );

        assertEquals(
                previousScore + 1,
                quizManager.getCorrectAnswerCount()
        );

        assertTrue(quizManager.isAnswerSubmitted());
        assertTrue(quizManager.wasLastAnswerCorrect());
    }

    @Test
    public void testIncorrectMatchingAnswer() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> incorrectPairs =
                new LinkedHashMap<>(
                        quizManager.getCurrentQuestion()
                                .getMatchingPairs()
                );

        String firstKey =
                incorrectPairs.keySet().iterator().next();

        incorrectPairs.put(
                firstKey,
                incorrectPairs.get(firstKey) + " (incorrect)"
        );

        int previousScore =
                quizManager.getCorrectAnswerCount();

        assertFalse(
                quizManager.evaluateAnswer(incorrectPairs)
        );

        assertEquals(
                previousScore,
                quizManager.getCorrectAnswerCount()
        );

        assertEquals(1, quizManager.getIncorrectAnswerCount());
        assertTrue(quizManager.isAnswerSubmitted());
        assertFalse(quizManager.wasLastAnswerCorrect());
    }

    @Test
    public void testIncompleteMatchingAnswer() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> incompletePairs =
                new LinkedHashMap<>(
                        quizManager.getCurrentQuestion()
                                .getMatchingPairs()
                );

        String firstKey =
                incompletePairs.keySet().iterator().next();

        incompletePairs.remove(firstKey);

        assertFalse(
                quizManager.evaluateAnswer(incompletePairs)
        );

        assertFalse(quizManager.isAnswerSubmitted());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
    }

    @Test
    public void testNullMatchingAnswer() {

        moveToQuestionType(Question.MATCHING);

        assertFalse(
                quizManager.evaluateAnswer(
                        (Map<String, String>) null
                )
        );

        assertFalse(quizManager.isAnswerSubmitted());
    }

    @Test
    public void testMatchingAnswerWithEmptyValue() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> submittedPairs =
                new LinkedHashMap<>(
                        quizManager.getCurrentQuestion()
                                .getMatchingPairs()
                );

        String firstKey =
                submittedPairs.keySet().iterator().next();

        submittedPairs.put(firstKey, "");

        assertFalse(
                quizManager.evaluateAnswer(submittedPairs)
        );

        assertFalse(quizManager.isAnswerSubmitted());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
    }

    @Test
    public void testMatchingAnswerWithNullValue() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> submittedPairs =
                new LinkedHashMap<>(
                        quizManager.getCurrentQuestion()
                                .getMatchingPairs()
                );

        String firstKey =
                submittedPairs.keySet().iterator().next();

        submittedPairs.put(firstKey, null);

        assertFalse(
                quizManager.evaluateAnswer(submittedPairs)
        );

        assertFalse(quizManager.isAnswerSubmitted());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
    }

    @Test
    public void testDuplicateMatchingSubmission() {

        moveToQuestionType(Question.MATCHING);

        Map<String, String> correctPairs =
                quizManager.getCurrentQuestion()
                        .getMatchingPairs();

        assertTrue(
                quizManager.evaluateAnswer(correctPairs)
        );

        int scoreAfterFirstSubmission =
                quizManager.getCorrectAnswerCount();

        assertFalse(
                quizManager.evaluateAnswer(correctPairs)
        );

        assertEquals(
                scoreAfterFirstSubmission,
                quizManager.getCorrectAnswerCount()
        );
    }

    // -------------------------------------------------
    // 4. Question type validation
    // -------------------------------------------------

    @Test
    public void testSingleChoiceAnswerForMatchingQuestion() {

        moveToQuestionType(Question.MATCHING);

        assertFalse(quizManager.evaluateAnswer(0));
        assertFalse(quizManager.isAnswerSubmitted());
    }

    @Test
    public void testMatchingAnswerForSingleChoiceQuestion() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Map<String, String> submittedPairs =
                new LinkedHashMap<>();

        submittedPairs.put("Amazon S3", "Object storage");

        assertFalse(
                quizManager.evaluateAnswer(submittedPairs)
        );

        assertFalse(quizManager.isAnswerSubmitted());
    }

    // -------------------------------------------------
    // 5. Question navigation and completion
    // -------------------------------------------------

    @Test
    public void testCannotAdvanceWithoutAnswer() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        assertFalse(quizManager.nextQuestion());

        assertEquals(0, quizManager.getCurrentQuestionIndex());
        assertEquals(1, quizManager.getCurrentQuestionNumber());
    }

    @Test
    public void testAdvanceAfterAnswerSubmission() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        answerCurrentQuestionCorrectly();

        assertTrue(quizManager.nextQuestion());

        assertEquals(1, quizManager.getCurrentQuestionIndex());
        assertEquals(2, quizManager.getCurrentQuestionNumber());

        assertFalse(quizManager.isAnswerSubmitted());
        assertFalse(quizManager.wasLastAnswerCorrect());
    }

    @Test
    public void testCompleteQuizWithAllCorrectAnswers() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        while (!quizManager.isQuizComplete()) {

            answerCurrentQuestionCorrectly();

            quizManager.nextQuestion();
        }

        assertTrue(quizManager.isQuizComplete());
        assertEquals(10, quizManager.getCorrectAnswerCount());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
        assertEquals(10, quizManager.getCurrentQuestionNumber());

        assertNull(quizManager.getCurrentQuestion());
    }

    @Test
    public void testCannotAdvanceAfterQuizCompletion() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        while (!quizManager.isQuizComplete()) {

            answerCurrentQuestionCorrectly();

            quizManager.nextQuestion();
        }

        assertFalse(quizManager.nextQuestion());
        assertEquals(10, quizManager.getCurrentQuestionIndex());
        assertNull(quizManager.getCurrentQuestion());
    }

    // -------------------------------------------------
    // 6. Incorrect-answer tracking and data integrity
    // -------------------------------------------------

    @Test
    public void testMissedQuestionIdTracking() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int incorrectIndex =
                (question.getCorrectAnswerIndex() + 1)
                        % question.getOptions().size();

        quizManager.evaluateAnswer(incorrectIndex);

        assertEquals(1, quizManager.getMissedQuestionIds().size());

        assertTrue(
                quizManager.getMissedQuestionIds()
                        .contains(question.getQuestionId())
        );
    }

    @Test
    public void testRetrieveMissedQuestionObjects() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int incorrectIndex =
                (question.getCorrectAnswerIndex() + 1)
                        % question.getOptions().size();

        quizManager.evaluateAnswer(incorrectIndex);

        List<Question> missedQuestions =
                quizManager.getMissedQuestions();

        assertEquals(1, missedQuestions.size());

        assertEquals(
                question.getQuestionId(),
                missedQuestions.get(0).getQuestionId()
        );
    }

    @Test
    public void testMissedQuestionIdsDefensiveCopy() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int incorrectIndex =
                (question.getCorrectAnswerIndex() + 1)
                        % question.getOptions().size();

        quizManager.evaluateAnswer(incorrectIndex);

        List<String> copiedIds =
                quizManager.getMissedQuestionIds();

        copiedIds.clear();

        assertEquals(1, quizManager.getIncorrectAnswerCount());
        assertEquals(1, quizManager.getMissedQuestionIds().size());
    }

    // -------------------------------------------------
    // 7. Answer explanation
    // -------------------------------------------------

    @Test
    public void testExplanationBeforeAnswerSubmission() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        assertEquals(
                "",
                quizManager.getCurrentExplanation()
        );
    }

    @Test
    public void testExplanationAfterAnswerSubmission() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        String expectedExplanation =
                quizManager.getCurrentQuestion()
                        .getExplanation();

        answerCurrentQuestionCorrectly();

        assertEquals(
                expectedExplanation,
                quizManager.getCurrentExplanation()
        );
    }

    // -------------------------------------------------
    // 8. Revision functionality and session reset
    // -------------------------------------------------

    @Test
    public void testLoadRevisionQuiz() {

        moveToQuestionType(Question.SINGLE_CHOICE);

        Question question = quizManager.getCurrentQuestion();

        int incorrectIndex =
                (question.getCorrectAnswerIndex() + 1)
                        % question.getOptions().size();

        quizManager.evaluateAnswer(incorrectIndex);

        List<String> missedIds =
                quizManager.getMissedQuestionIds();

        quizManager.loadRevisionQuiz(
                Question.FOUNDATIONAL,
                missedIds
        );

        assertTrue(quizManager.isRevisionMode());
        assertEquals(1, quizManager.getTotalQuestions());
        assertEquals(0, quizManager.getCorrectAnswerCount());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
        assertEquals(0, quizManager.getCurrentQuestionIndex());
        assertFalse(quizManager.isAnswerSubmitted());

        assertEquals(
                question.getQuestionId(),
                quizManager.getCurrentQuestion().getQuestionId()
        );
    }

    @Test
    public void testLoadQuizResetsPreviousSession() {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        String questionId =
                quizManager.getCurrentQuestion().getQuestionId();

        quizManager.loadRevisionQuiz(
                Question.FOUNDATIONAL,
                Collections.singletonList(questionId)
        );

        answerCurrentQuestionCorrectly();

        quizManager.nextQuestion();

        quizManager.loadQuiz(Question.ASSOCIATE);

        assertEquals(10, quizManager.getTotalQuestions());
        assertEquals(0, quizManager.getCorrectAnswerCount());
        assertEquals(0, quizManager.getIncorrectAnswerCount());
        assertEquals(0, quizManager.getCurrentQuestionIndex());
        assertEquals(1, quizManager.getCurrentQuestionNumber());

        assertFalse(quizManager.isAnswerSubmitted());
        assertFalse(quizManager.wasLastAnswerCorrect());
        assertFalse(quizManager.isRevisionMode());
        assertFalse(quizManager.isQuizComplete());

        assertTrue(quizManager.getMissedQuestionIds().isEmpty());

        assertEquals(
                Question.ASSOCIATE,
                quizManager.getSelectedTier()
        );
    }

    // -------------------------------------------------
    // Helper methods
    // -------------------------------------------------

    /**
     * Locates the first question of the requested type
     * without depending on a fixed question order.
     */
    private void moveToQuestionType(String questionType) {

        quizManager.loadQuiz(Question.FOUNDATIONAL);

        while (!quizManager.isQuizComplete()) {

            Question question =
                    quizManager.getCurrentQuestion();

            if (questionType.equals(
                    question.getQuestionType())) {

                return;
            }

            answerCurrentQuestionCorrectly();

            quizManager.nextQuestion();
        }

        fail("Question type not found: " + questionType);
    }

    /**
     * Submits the correct answer for either supported
     * question type.
     */
    private void answerCurrentQuestionCorrectly() {

        Question question =
                quizManager.getCurrentQuestion();

        assertNotNull(question);

        if (question.isSingleChoice()) {

            assertTrue(
                    quizManager.evaluateAnswer(
                            question.getCorrectAnswerIndex()
                    )
            );

        } else if (question.isMatching()) {

            assertTrue(
                    quizManager.evaluateAnswer(
                            question.getMatchingPairs()
                    )
            );

        } else {

            fail("Unsupported question type.");
        }
    }
}
