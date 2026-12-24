package com.example.cloudquest.model;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for the CloudQuest Question model.
 *
 * Tests question creation, input validation,
 * question types and data integrity.
 */
public class QuestionTest {

    private List<String> options;
    private Map<String, String> matchingPairs;

    /**
     * Prepares fresh test data before each test.
     */
    @Before
    public void setUp() {

        options = new ArrayList<>(Arrays.asList(
                "Amazon EC2",
                "Amazon S3",
                "Amazon VPC",
                "AWS IAM"
        ));

        matchingPairs = new LinkedHashMap<>();

        matchingPairs.put("Amazon S3", "Object storage");
        matchingPairs.put("Amazon EC2", "Virtual servers");
        matchingPairs.put("Amazon VPC", "Virtual networking");
        matchingPairs.put("AWS IAM", "Access management");
    }

    /**
     * Creates a valid single-choice question
     * for reuse in test methods.
     */
    private Question createSingleChoiceQuestion() {

        return new Question(
                "F001",
                Question.FOUNDATIONAL,
                "Which AWS service provides object storage?",
                options,
                1,
                "Amazon S3 provides scalable object storage."
        );
    }

    /**
     * Creates a valid matching question
     * for reuse in test methods.
     */
    private Question createMatchingQuestion() {

        return new Question(
                "F009",
                Question.FOUNDATIONAL,
                "Match each AWS service with its function.",
                matchingPairs,
                "Each AWS service provides a specific function."
        );
    }

    // ==========================================
    // POSITIVE TEST CASES
    // ==========================================

    // QT-001: Valid single-choice question
    @Test
    public void testSingleChoiceQuestionCreation() {

        Question question = createSingleChoiceQuestion();

        assertEquals("F001", question.getQuestionId());

        assertEquals(
                Question.FOUNDATIONAL,
                question.getTier()
        );

        assertEquals(
                Question.SINGLE_CHOICE,
                question.getQuestionType()
        );

        assertEquals(
                "Which AWS service provides object storage?",
                question.getPrompt()
        );

        assertEquals(options, question.getOptions());

        assertEquals(1, question.getCorrectAnswerIndex());

        assertEquals(
                "Amazon S3 provides scalable object storage.",
                question.getExplanation()
        );

        assertTrue(question.getMatchingPairs().isEmpty());
    }

    // QT-002: Valid matching question
    @Test
    public void testMatchingQuestionCreation() {

        Question question = createMatchingQuestion();

        assertEquals("F009", question.getQuestionId());

        assertEquals(
                Question.FOUNDATIONAL,
                question.getTier()
        );

        assertEquals(
                Question.MATCHING,
                question.getQuestionType()
        );

        assertEquals(
                "Match each AWS service with its function.",
                question.getPrompt()
        );

        assertEquals(
                matchingPairs,
                question.getMatchingPairs()
        );

        assertEquals(
                "Each AWS service provides a specific function.",
                question.getExplanation()
        );

        assertTrue(question.getOptions().isEmpty());

        assertEquals(-1, question.getCorrectAnswerIndex());
    }

    // QT-003: Single-choice question identification
    @Test
    public void testIsSingleChoice() {

        Question question = createSingleChoiceQuestion();

        assertTrue(question.isSingleChoice());
        assertFalse(question.isMatching());
    }

    // QT-004: Matching question identification
    @Test
    public void testIsMatching() {

        Question question = createMatchingQuestion();

        assertTrue(question.isMatching());
        assertFalse(question.isSingleChoice());
    }

    // ==========================================
    // NEGATIVE TEST CASES
    // ==========================================

    // QT-005: Empty question ID
    @Test(expected = IllegalArgumentException.class)
    public void testEmptyQuestionId() {

        new Question(
                "",
                Question.FOUNDATIONAL,
                "Which service provides object storage?",
                options,
                1,
                "Amazon S3 provides object storage."
        );
    }

    // QT-006: Invalid learning tier
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidLearningTier() {

        new Question(
                "F001",
                "InvalidTier",
                "Which service provides object storage?",
                options,
                1,
                "Amazon S3 provides object storage."
        );
    }

    // QT-007: Empty question prompt
    @Test(expected = IllegalArgumentException.class)
    public void testEmptyQuestionPrompt() {

        new Question(
                "F001",
                Question.FOUNDATIONAL,
                "",
                options,
                1,
                "Amazon S3 provides object storage."
        );
    }

    // QT-008: Empty answer explanation
    @Test(expected = IllegalArgumentException.class)
    public void testEmptyExplanation() {

        new Question(
                "F001",
                Question.FOUNDATIONAL,
                "Which service provides object storage?",
                options,
                1,
                ""
        );
    }

    // QT-009: Insufficient answer options
    @Test(expected = IllegalArgumentException.class)
    public void testInsufficientAnswerOptions() {

        List<String> invalidOptions =
                Arrays.asList("Amazon S3");

        new Question(
                "F001",
                Question.FOUNDATIONAL,
                "Which service provides object storage?",
                invalidOptions,
                0,
                "Amazon S3 provides object storage."
        );
    }

    // QT-010: Empty answer option
    @Test(expected = IllegalArgumentException.class)
    public void testEmptyAnswerOption() {

        options.set(1, "");

        createSingleChoiceQuestion();
    }

    // QT-011: Negative correct answer index
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCorrectAnswerIndex() {

        new Question(
                "F001",
                Question.FOUNDATIONAL,
                "Which service provides object storage?",
                options,
                -1,
                "Amazon S3 provides object storage."
        );
    }

    // QT-012: Correct answer index outside valid range
    @Test(expected = IllegalArgumentException.class)
    public void testCorrectAnswerIndexOutOfRange() {

        new Question(
                "F001",
                Question.FOUNDATIONAL,
                "Which service provides object storage?",
                options,
                options.size(),
                "Amazon S3 provides object storage."
        );
    }

    // QT-013: Insufficient matching pairs
    @Test(expected = IllegalArgumentException.class)
    public void testInsufficientMatchingPairs() {

        Map<String, String> invalidPairs =
                new LinkedHashMap<>();

        invalidPairs.put("Amazon S3", "Object storage");

        new Question(
                "F009",
                Question.FOUNDATIONAL,
                "Match each service with its function.",
                invalidPairs,
                "Each service has a specific function."
        );
    }

    // QT-014: Empty matching value
    @Test(expected = IllegalArgumentException.class)
    public void testEmptyMatchingValue() {

        matchingPairs.put("Amazon S3", "");

        createMatchingQuestion();
    }

    // ==========================================
    // DATA INTEGRITY TEST CASES
    // ==========================================

    // QT-015: Answer options cannot be modified
    @Test(expected = UnsupportedOperationException.class)
    public void testAnswerOptionsAreUnmodifiable() {

        Question question = createSingleChoiceQuestion();

        question.getOptions().add("Amazon RDS");
    }

    // QT-016: Matching pairs cannot be modified
    @Test(expected = UnsupportedOperationException.class)
    public void testMatchingPairsAreUnmodifiable() {

        Question question = createMatchingQuestion();

        question.getMatchingPairs().put(
                "Amazon RDS",
                "Relational database"
        );
    }

    // QT-017: Defensive copying of answer options
    @Test
    public void testDefensiveCopyOfAnswerOptions() {

        Question question = createSingleChoiceQuestion();

        options.set(1, "Amazon RDS");

        assertEquals(
                "Amazon S3",
                question.getOptions().get(1)
        );
    }

    // QT-018: Defensive copying of matching pairs
    @Test
    public void testDefensiveCopyOfMatchingPairs() {

        Question question = createMatchingQuestion();

        matchingPairs.put("Amazon S3", "Virtual servers");

        assertEquals(
                "Object storage",
                question.getMatchingPairs().get("Amazon S3")
        );
    }
}
