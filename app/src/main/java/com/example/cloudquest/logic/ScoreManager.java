package com.example.cloudquest.logic;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.cloudquest.model.Question;

/**
 * Manages CloudQuest quiz scores and high scores.
 *
 * Responsible for calculating scores, percentages
 * and maintaining the highest score for each learning tier.
 *
 * Revision quizzes do not affect official high scores.
 */
public class ScoreManager {

    // SharedPreferences configuration
    private static final String PREFS_NAME = "CloudQuestPrefs";

    // High score storage keys
    private static final String KEY_FOUNDATIONAL_SCORE =
            "foundational_high_score";

    private static final String KEY_ASSOCIATE_SCORE =
            "associate_high_score";

    private static final String KEY_PROFESSIONAL_SCORE =
            "professional_high_score";

    // Standard quiz configuration
    public static final int QUESTIONS_PER_TIER = 10;
    public static final int PASS_PERCENTAGE = 80;

    // Local data storage
    private final SharedPreferences preferences;

    /**
     * Initialises the score manager.
     *
     * @param context Android application context
     */
    public ScoreManager(Context context) {

        preferences = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );
    }

    /**
     * Calculates the final quiz score.
     *
     * Each correctly answered question earns one point.
     *
     * @param correctAnswers number of correct answers
     * @param totalQuestions total number of questions
     * @return final quiz score
     */
    public static int calculateScore(
            int correctAnswers,
            int totalQuestions) {

        validateScore(correctAnswers, totalQuestions);

        return correctAnswers;
    }

    /**
     * Calculates the percentage achieved in a quiz.
     *
     * @param correctAnswers number of correct answers
     * @param totalQuestions total number of questions
     * @return percentage achieved
     */
    public static double calculatePercentage(
            int correctAnswers,
            int totalQuestions) {

        validateScore(correctAnswers, totalQuestions);

        if (totalQuestions == 0) {
            return 0.0;
        }

        return (correctAnswers * 100.0) / totalQuestions;
    }

    /**
     * Determines whether the required pass percentage
     * has been achieved.
     *
     * @param correctAnswers number of correct answers
     * @param totalQuestions total number of questions
     * @return true if the percentage is at least 80%
     */
    public static boolean hasPassed(
            int correctAnswers,
            int totalQuestions) {

        return calculatePercentage(
                correctAnswers,
                totalQuestions
        ) >= PASS_PERCENTAGE;
    }

    /**
     * Retrieves the highest recorded score for a tier.
     *
     * @param tier selected learning tier
     * @return stored high score
     */
    public int getHighScore(String tier) {

        String key = getHighScoreKey(tier);

        return preferences.getInt(key, 0);
    }

    /**
     * Updates the high score when a completed standard
     * quiz achieves a higher score than the previous record.
     *
     * Revision quizzes cannot update official high scores.
     *
     * @param tier selected learning tier
     * @param score final quiz score
     * @param totalQuestions total number of questions
     * @param revisionMode whether revision mode is active
     * @return true if a new high score was recorded
     */
    public boolean updateHighScore(
            String tier,
            int score,
            int totalQuestions,
            boolean revisionMode) {

        validateScore(score, totalQuestions);

        // Exclude revision quizzes
        if (revisionMode) {
            return false;
        }

        // Only standard ten-question quizzes qualify
        if (totalQuestions != QUESTIONS_PER_TIER) {
            return false;
        }

        int previousHighScore = getHighScore(tier);

        // Save only when the previous record is exceeded
        if (score > previousHighScore) {

            preferences.edit()
                    .putInt(getHighScoreKey(tier), score)
                    .apply();

            return true;
        }

        return false;
    }

    /**
     * Returns the SharedPreferences key associated
     * with the selected learning tier.
     *
     * @param tier selected learning tier
     * @return high score storage key
     */
    private String getHighScoreKey(String tier) {

        switch (tier) {

            case Question.FOUNDATIONAL:
                return KEY_FOUNDATIONAL_SCORE;

            case Question.ASSOCIATE:
                return KEY_ASSOCIATE_SCORE;

            case Question.PROFESSIONAL:
                return KEY_PROFESSIONAL_SCORE;

            default:
                throw new IllegalArgumentException(
                        "Invalid learning tier: " + tier
                );
        }
    }

    /**
     * Validates quiz scoring values.
     *
     * Prevents negative scores and scores exceeding
     * the total number of questions.
     */
    private static void validateScore(
            int correctAnswers,
            int totalQuestions) {

        if (totalQuestions < 0
                || correctAnswers < 0
                || correctAnswers > totalQuestions) {

            throw new IllegalArgumentException(
                    "Invalid quiz score or question count."
            );
        }
    }
}
