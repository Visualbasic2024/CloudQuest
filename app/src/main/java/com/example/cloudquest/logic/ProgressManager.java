package com.example.cloudquest.logic;

import android.content.Context;

import com.example.cloudquest.model.Question;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages CloudQuest learning progression.
 *
 * Responsible for tier unlocking, tier completion,
 * achievement badges and overall learning progress.
 *
 * Progress is derived from persistent high scores
 * managed by ScoreManager.
 */
public class ProgressManager {

    // Total number of learning tiers
    public static final int TOTAL_TIERS = 3;

    // Score management component
    private final ScoreManager scoreManager;

    /**
     * Initialises the progress manager.
     *
     * @param context Android application context
     */
    public ProgressManager(Context context) {

        scoreManager = new ScoreManager(context);
    }

    /**
     * Determines whether a standard quiz qualifies
     * for learning progression.
     *
     * Revision quizzes do not qualify.
     *
     * @param score final quiz score
     * @param totalQuestions total number of questions
     * @param revisionMode whether revision mode is active
     * @return true if progression requirements are met
     */
    public static boolean qualifiesForProgression(
            int score,
            int totalQuestions,
            boolean revisionMode) {

        if (revisionMode) {
            return false;
        }

        if (totalQuestions != ScoreManager.QUESTIONS_PER_TIER) {
            return false;
        }

        return ScoreManager.hasPassed(
                score,
                totalQuestions
        );
    }

    /**
     * Determines whether a learning tier is completed.
     *
     * A tier is completed when its highest score
     * reaches the required 80% threshold.
     *
     * @param tier selected learning tier
     * @return true if the tier is completed
     */
    public boolean isTierCompleted(String tier) {

        int highScore = scoreManager.getHighScore(tier);

        return ScoreManager.hasPassed(
                highScore,
                ScoreManager.QUESTIONS_PER_TIER
        );
    }

    /**
     * Determines whether a learning tier is unlocked.
     *
     * Foundational is unlocked by default.
     * Associate requires Foundational completion.
     * Professional requires Associate completion.
     *
     * @param tier selected learning tier
     * @return true if the tier is unlocked
     */
    public boolean isTierUnlocked(String tier) {

        switch (tier) {

            case Question.FOUNDATIONAL:
                return true;

            case Question.ASSOCIATE:
                return isTierCompleted(
                        Question.FOUNDATIONAL
                );

            case Question.PROFESSIONAL:
                return isTierCompleted(
                        Question.FOUNDATIONAL
                ) && isTierCompleted(
                        Question.ASSOCIATE
                );

            default:
                throw new IllegalArgumentException(
                        "Invalid learning tier: " + tier
                );
        }
    }

    /**
     * Returns the next learning tier.
     *
     * @param currentTier current learning tier
     * @return next tier, or null if no next tier exists
     */
    public static String getNextTier(String currentTier) {

        switch (currentTier) {

            case Question.FOUNDATIONAL:
                return Question.ASSOCIATE;

            case Question.ASSOCIATE:
                return Question.PROFESSIONAL;

            case Question.PROFESSIONAL:
                return null;

            default:
                throw new IllegalArgumentException(
                        "Invalid learning tier: " + currentTier
                );
        }
    }

    /**
     * Records the result of a completed quiz.
     *
     * Only unlocked tiers and standard quizzes
     * can update official learning progress.
     *
     * @param tier selected learning tier
     * @param score final quiz score
     * @param totalQuestions total number of questions
     * @param revisionMode whether revision mode is active
     * @return newly unlocked tier, or null
     */
    public String recordQuizResult(
            String tier,
            int score,
            int totalQuestions,
            boolean revisionMode) {

        if (revisionMode) {
            return null;
        }

        if (!isTierUnlocked(tier)) {
            return null;
        }

        if (totalQuestions != ScoreManager.QUESTIONS_PER_TIER) {
            return null;
        }

        String nextTier = getNextTier(tier);

        // Check the previous unlock status
        boolean previouslyUnlocked =
                nextTier != null
                        && isTierUnlocked(nextTier);

        // Save the result if it is a new high score
        scoreManager.updateHighScore(
                tier,
                score,
                totalQuestions,
                false
        );

        // Determine whether a new tier was unlocked
        if (qualifiesForProgression(
                score,
                totalQuestions,
                false
        ) && nextTier != null
                && !previouslyUnlocked
                && isTierUnlocked(nextTier)) {

            return nextTier;
        }

        return null;
    }

    /**
     * Returns the number of completed learning tiers.
     *
     * @return completed tier count
     */
    public int getCompletedTierCount() {

        int completedTiers = 0;

        if (isTierCompleted(Question.FOUNDATIONAL)) {
            completedTiers++;
        }

        if (isTierCompleted(Question.ASSOCIATE)) {
            completedTiers++;
        }

        if (isTierCompleted(Question.PROFESSIONAL)) {
            completedTiers++;
        }

        return completedTiers;
    }

    /**
     * Calculates overall learning progress.
     *
     * @return percentage of completed learning tiers
     */
    public double getOverallProgressPercentage() {

        return (getCompletedTierCount() * 100.0)
                / TOTAL_TIERS;
    }

    /**
     * Returns all currently unlocked learning tiers.
     *
     * @return list of unlocked tiers
     */
    public List<String> getUnlockedTiers() {

        List<String> unlockedTiers = new ArrayList<>();

        unlockedTiers.add(Question.FOUNDATIONAL);

        if (isTierUnlocked(Question.ASSOCIATE)) {

            unlockedTiers.add(Question.ASSOCIATE);
        }

        if (isTierUnlocked(Question.PROFESSIONAL)) {

            unlockedTiers.add(Question.PROFESSIONAL);
        }

        return unlockedTiers;
    }

    /**
     * Returns all completed learning tiers.
     *
     * @return list of completed tiers
     */
    public List<String> getCompletedTiers() {

        List<String> completedTiers = new ArrayList<>();

        if (isTierCompleted(Question.FOUNDATIONAL)) {

            completedTiers.add(Question.FOUNDATIONAL);
        }

        if (isTierCompleted(Question.ASSOCIATE)) {

            completedTiers.add(Question.ASSOCIATE);
        }

        if (isTierCompleted(Question.PROFESSIONAL)) {

            completedTiers.add(Question.PROFESSIONAL);
        }

        return completedTiers;
    }

    /**
     * Determines whether a tier achievement badge
     * has been earned.
     *
     * A badge is awarded when its associated
     * learning tier is completed.
     *
     * @param tier selected learning tier
     * @return true if the badge has been earned
     */
    public boolean hasAchievementBadge(String tier) {

        return isTierCompleted(tier);
    }

    /**
     * Returns the number of earned achievement badges.
     *
     * @return earned badge count
     */
    public int getEarnedBadgeCount() {

        return getCompletedTierCount();
    }

    /**
     * Determines whether all learning tiers
     * have been completed.
     *
     * @return true if all three tiers are completed
     */
    public boolean isAllTiersCompleted() {

        return getCompletedTierCount() == TOTAL_TIERS;
    }
}
