package com.example.cloudquest.logic;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for the CloudQuest ScoreManager.
 *
 * Tests score calculation, percentage calculation,
 * pass determination, boundary conditions
 * and input validation.
 */
public class ScoreManagerTest {

    private static final double DELTA = 0.0001;

    // =========================================
    // 1. Quiz configuration tests
    // =========================================

    @Test
    public void questionsPerTier_isTen() {

        assertEquals(10, ScoreManager.QUESTIONS_PER_TIER);
    }

    @Test
    public void passPercentage_isEighty() {

        assertEquals(80, ScoreManager.PASS_PERCENTAGE);
    }

    // =========================================
    // 2. Score calculation tests
    // =========================================

    @Test
    public void calculateScore_validScore_returnsCorrectScore() {

        assertEquals(7, ScoreManager.calculateScore(7, 10));
    }

    @Test
    public void calculateScore_zeroCorrectAnswers_returnsZero() {

        assertEquals(0, ScoreManager.calculateScore(0, 10));
    }

    @Test
    public void calculateScore_allCorrectAnswers_returnsMaximum() {

        assertEquals(10, ScoreManager.calculateScore(10, 10));
    }

    @Test
    public void calculateScore_emptyQuiz_returnsZero() {

        assertEquals(0, ScoreManager.calculateScore(0, 0));
    }

    // =========================================
    // 3. Percentage calculation tests
    // =========================================

    @Test
    public void calculatePercentage_validScore_returnsPercentage() {

        assertEquals(
                70.0,
                ScoreManager.calculatePercentage(7, 10),
                DELTA
        );
    }

    @Test
    public void calculatePercentage_zeroScore_returnsZero() {

        assertEquals(
                0.0,
                ScoreManager.calculatePercentage(0, 10),
                DELTA
        );
    }

    @Test
    public void calculatePercentage_fullScore_returnsOneHundred() {

        assertEquals(
                100.0,
                ScoreManager.calculatePercentage(10, 10),
                DELTA
        );
    }

    @Test
    public void calculatePercentage_emptyQuiz_returnsZero() {

        assertEquals(
                0.0,
                ScoreManager.calculatePercentage(0, 0),
                DELTA
        );
    }

    @Test
    public void calculatePercentage_fractionalScore_returnsAccurateValue() {

        assertEquals(
                66.6666667,
                ScoreManager.calculatePercentage(2, 3),
                DELTA
        );
    }

    // =========================================
    // 4. Pass and fail determination tests
    // =========================================

    @Test
    public void hasPassed_belowThreshold_returnsFalse() {

        assertFalse(ScoreManager.hasPassed(7, 10));
    }

    @Test
    public void hasPassed_exactThreshold_returnsTrue() {

        assertTrue(ScoreManager.hasPassed(8, 10));
    }

    @Test
    public void hasPassed_aboveThreshold_returnsTrue() {

        assertTrue(ScoreManager.hasPassed(9, 10));
    }

    @Test
    public void hasPassed_zeroScore_returnsFalse() {

        assertFalse(ScoreManager.hasPassed(0, 10));
    }

    @Test
    public void hasPassed_fullScore_returnsTrue() {

        assertTrue(ScoreManager.hasPassed(10, 10));
    }

    @Test
    public void hasPassed_emptyQuiz_returnsFalse() {

        assertFalse(ScoreManager.hasPassed(0, 0));
    }

    // =========================================
    // 5. Boundary value analysis
    // =========================================

    @Test
    public void hasPassed_seventyNinePercent_returnsFalse() {

        assertFalse(ScoreManager.hasPassed(79, 100));
    }

    @Test
    public void hasPassed_eightyPercent_returnsTrue() {

        assertTrue(ScoreManager.hasPassed(80, 100));
    }

    @Test
    public void hasPassed_eightyOnePercent_returnsTrue() {

        assertTrue(ScoreManager.hasPassed(81, 100));
    }

    // =========================================
    // 6. Input validation tests
    // =========================================

    @Test(expected = IllegalArgumentException.class)
    public void calculateScore_negativeScore_throwsException() {

        ScoreManager.calculateScore(-1, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void calculateScore_negativeQuestionCount_throwsException() {

        ScoreManager.calculateScore(0, -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void calculateScore_scoreExceedsTotal_throwsException() {

        ScoreManager.calculateScore(11, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void calculatePercentage_invalidScore_throwsException() {

        ScoreManager.calculatePercentage(11, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void hasPassed_invalidScore_throwsException() {

        ScoreManager.hasPassed(-1, 10);
    }
}
