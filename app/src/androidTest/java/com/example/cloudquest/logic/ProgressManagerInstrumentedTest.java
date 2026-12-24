package com.example.cloudquest.logic;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.cloudquest.model.Question;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Android instrumented tests for the CloudQuest ProgressManager.
 *
 * Tests tier unlocking, tier completion, achievement badges,
 * learning progress, persistence and progression restrictions.
 */
@RunWith(AndroidJUnit4.class)
public class ProgressManagerInstrumentedTest {

    private static final String TEST_PREFS_NAME =
            "CloudQuestProgressTestPrefs";

    private static final double DELTA = 0.0001;

    private Context testContext;
    private SharedPreferences preferences;
    private ProgressManager progressManager;
    private ScoreManager scoreManager;

    /**
     * Initialises isolated test storage before each test.
     */
    @Before
    public void setUp() {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        testContext = new ContextWrapper(context) {

            @Override
            public SharedPreferences getSharedPreferences(
                    String name,
                    int mode) {

                return super.getSharedPreferences(
                        TEST_PREFS_NAME,
                        mode
                );
            }
        };

        preferences = testContext.getSharedPreferences(
                TEST_PREFS_NAME,
                Context.MODE_PRIVATE
        );

        preferences.edit().clear().commit();

        progressManager = new ProgressManager(testContext);
        scoreManager = new ScoreManager(testContext);
    }

    /**
     * Removes test data after each test.
     */
    @After
    public void tearDown() {

        preferences.edit().clear().commit();
    }

    // ==========================================
    // 1. Initial progression tests
    // ==========================================

    @Test
    public void totalTiersIsThree() {

        assertEquals(3, ProgressManager.TOTAL_TIERS);
    }

    @Test
    public void foundationalIsUnlockedByDefault() {

        assertTrue(progressManager.isTierUnlocked(
                Question.FOUNDATIONAL));
    }

    @Test
    public void associateIsLockedByDefault() {

        assertFalse(progressManager.isTierUnlocked(
                Question.ASSOCIATE));
    }

    @Test
    public void professionalIsLockedByDefault() {

        assertFalse(progressManager.isTierUnlocked(
                Question.PROFESSIONAL));
    }

    @Test
    public void noTiersAreInitiallyCompleted() {

        assertEquals(
                0,
                progressManager.getCompletedTierCount()
        );

        assertTrue(
                progressManager.getCompletedTiers().isEmpty()
        );

        assertFalse(progressManager.isAllTiersCompleted());
    }

    @Test
    public void initialProgressIsZero() {

        assertEquals(
                0.0,
                progressManager.getOverallProgressPercentage(),
                DELTA
        );
    }

    // ==========================================
    // 2. Progression qualification tests
    // ==========================================

    @Test
    public void scoreBelowThresholdDoesNotQualify() {

        assertFalse(
                ProgressManager.qualifiesForProgression(
                        7, 10, false)
        );
    }

    @Test
    public void scoreAtThresholdQualifies() {

        assertTrue(
                ProgressManager.qualifiesForProgression(
                        8, 10, false)
        );
    }

    @Test
    public void scoreAboveThresholdQualifies() {

        assertTrue(
                ProgressManager.qualifiesForProgression(
                        9, 10, false)
        );
    }

    @Test
    public void perfectScoreQualifies() {

        assertTrue(
                ProgressManager.qualifiesForProgression(
                        10, 10, false)
        );
    }

    @Test
    public void revisionQuizDoesNotQualify() {

        assertFalse(
                ProgressManager.qualifiesForProgression(
                        10, 10, true)
        );
    }

    @Test
    public void nonStandardQuizDoesNotQualify() {

        assertFalse(
                ProgressManager.qualifiesForProgression(
                        4, 5, false)
        );
    }

    // ==========================================
    // 3. Tier unlocking and completion tests
    // ==========================================

    @Test
    public void failingFoundationalDoesNotUnlockAssociate() {

        String unlockedTier = progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                7,
                10,
                false
        );

        assertNull(unlockedTier);

        assertFalse(progressManager.isTierCompleted(
                Question.FOUNDATIONAL));

        assertFalse(progressManager.isTierUnlocked(
                Question.ASSOCIATE));

        assertEquals(7, scoreManager.getHighScore(
                Question.FOUNDATIONAL));
    }

    @Test
    public void passingFoundationalUnlocksAssociate() {

        String unlockedTier = progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                8,
                10,
                false
        );

        assertEquals(Question.ASSOCIATE, unlockedTier);

        assertTrue(progressManager.isTierCompleted(
                Question.FOUNDATIONAL));

        assertTrue(progressManager.isTierUnlocked(
                Question.ASSOCIATE));

        assertFalse(progressManager.isTierUnlocked(
                Question.PROFESSIONAL));
    }

    @Test
    public void passingAssociateUnlocksProfessional() {

        completeFoundational();

        String unlockedTier = progressManager.recordQuizResult(
                Question.ASSOCIATE,
                8,
                10,
                false
        );

        assertEquals(Question.PROFESSIONAL, unlockedTier);

        assertTrue(progressManager.isTierCompleted(
                Question.ASSOCIATE));

        assertTrue(progressManager.isTierUnlocked(
                Question.PROFESSIONAL));
    }

    @Test
    public void completingProfessionalReturnsNoNextTier() {

        completeFoundational();
        completeAssociate();

        String unlockedTier = progressManager.recordQuizResult(
                Question.PROFESSIONAL,
                8,
                10,
                false
        );

        assertNull(unlockedTier);

        assertTrue(progressManager.isTierCompleted(
                Question.PROFESSIONAL));

        assertTrue(progressManager.isAllTiersCompleted());
    }

    @Test
    public void lockedTierCannotRecordQuizResult() {

        String unlockedTier = progressManager.recordQuizResult(
                Question.ASSOCIATE,
                10,
                10,
                false
        );

        assertNull(unlockedTier);

        assertEquals(0, scoreManager.getHighScore(
                Question.ASSOCIATE));

        assertFalse(progressManager.isTierCompleted(
                Question.ASSOCIATE));

        assertFalse(progressManager.isTierUnlocked(
                Question.PROFESSIONAL));
    }

    @Test
    public void completedTierDoesNotUnlockSameTierAgain() {

        completeFoundational();

        String unlockedTier = progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                10,
                10,
                false
        );

        assertNull(unlockedTier);

        assertTrue(progressManager.isTierUnlocked(
                Question.ASSOCIATE));

        assertEquals(10, scoreManager.getHighScore(
                Question.FOUNDATIONAL));
    }

    // ==========================================
    // 4. Achievement badge tests
    // ==========================================

    @Test
    public void noAchievementBadgesAreInitiallyEarned() {

        assertEquals(0, progressManager.getEarnedBadgeCount());

        assertFalse(progressManager.hasAchievementBadge(
                Question.FOUNDATIONAL));

        assertFalse(progressManager.hasAchievementBadge(
                Question.ASSOCIATE));

        assertFalse(progressManager.hasAchievementBadge(
                Question.PROFESSIONAL));
    }

    @Test
    public void failingQuizDoesNotAwardBadge() {

        progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                7,
                10,
                false
        );

        assertFalse(progressManager.hasAchievementBadge(
                Question.FOUNDATIONAL));

        assertEquals(0, progressManager.getEarnedBadgeCount());
    }

    @Test
    public void completingTierAwardsAchievementBadge() {

        completeFoundational();

        assertTrue(progressManager.hasAchievementBadge(
                Question.FOUNDATIONAL));

        assertEquals(1, progressManager.getEarnedBadgeCount());
    }

    @Test
    public void completingAllTiersAwardsThreeBadges() {

        completeAllTiers();

        assertTrue(progressManager.hasAchievementBadge(
                Question.FOUNDATIONAL));

        assertTrue(progressManager.hasAchievementBadge(
                Question.ASSOCIATE));

        assertTrue(progressManager.hasAchievementBadge(
                Question.PROFESSIONAL));

        assertEquals(3, progressManager.getEarnedBadgeCount());
    }

    // ==========================================
    // 5. Overall learning progress tests
    // ==========================================

    @Test
    public void oneCompletedTierProducesCorrectProgress() {

        completeFoundational();

        assertEquals(
                1,
                progressManager.getCompletedTierCount()
        );

        assertEquals(
                100.0 / 3.0,
                progressManager.getOverallProgressPercentage(),
                DELTA
        );
    }

    @Test
    public void twoCompletedTiersProduceCorrectProgress() {

        completeFoundational();
        completeAssociate();

        assertEquals(
                2,
                progressManager.getCompletedTierCount()
        );

        assertEquals(
                200.0 / 3.0,
                progressManager.getOverallProgressPercentage(),
                DELTA
        );
    }

    @Test
    public void allCompletedTiersProduceFullProgress() {

        completeAllTiers();

        assertEquals(
                3,
                progressManager.getCompletedTierCount()
        );

        assertEquals(
                100.0,
                progressManager.getOverallProgressPercentage(),
                DELTA
        );

        assertTrue(progressManager.isAllTiersCompleted());
    }

    // ==========================================
    // 6. Tier lists and progression restrictions
    // ==========================================

    @Test
    public void unlockedAndCompletedTierListsAreCorrect() {

        assertEquals(
                Collections.singletonList(Question.FOUNDATIONAL),
                progressManager.getUnlockedTiers()
        );

        completeFoundational();

        assertEquals(
                Arrays.asList(
                        Question.FOUNDATIONAL,
                        Question.ASSOCIATE
                ),
                progressManager.getUnlockedTiers()
        );

        assertEquals(
                Collections.singletonList(Question.FOUNDATIONAL),
                progressManager.getCompletedTiers()
        );

        completeAssociate();

        assertEquals(
                Arrays.asList(
                        Question.FOUNDATIONAL,
                        Question.ASSOCIATE,
                        Question.PROFESSIONAL
                ),
                progressManager.getUnlockedTiers()
        );

        assertEquals(
                Arrays.asList(
                        Question.FOUNDATIONAL,
                        Question.ASSOCIATE
                ),
                progressManager.getCompletedTiers()
        );

        completeProfessional();

        assertEquals(
                Arrays.asList(
                        Question.FOUNDATIONAL,
                        Question.ASSOCIATE,
                        Question.PROFESSIONAL
                ),
                progressManager.getCompletedTiers()
        );
    }

    @Test
    public void revisionAndNonStandardQuizzesCannotUpdateProgress() {

        assertNull(progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                10,
                10,
                true
        ));

        assertNull(progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                5,
                5,
                false
        ));

        assertEquals(0, scoreManager.getHighScore(
                Question.FOUNDATIONAL));

        assertEquals(0, progressManager.getCompletedTierCount());

        assertEquals(0, progressManager.getEarnedBadgeCount());

        assertFalse(progressManager.isTierUnlocked(
                Question.ASSOCIATE));
    }

    @Test
    public void lowerScoreDoesNotReverseExistingProgress() {

        completeFoundational();

        progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                3,
                10,
                false
        );

        assertEquals(8, scoreManager.getHighScore(
                Question.FOUNDATIONAL));

        assertTrue(progressManager.isTierCompleted(
                Question.FOUNDATIONAL));

        assertTrue(progressManager.isTierUnlocked(
                Question.ASSOCIATE));

        assertTrue(progressManager.hasAchievementBadge(
                Question.FOUNDATIONAL));
    }

    // ==========================================
    // 7. Persistence and input validation tests
    // ==========================================

    @Test
    public void progressPersistsAcrossManagerInstances() {

        completeFoundational();
        completeAssociate();

        ProgressManager restoredManager =
                new ProgressManager(testContext);

        assertEquals(
                2,
                restoredManager.getCompletedTierCount()
        );

        assertEquals(
                2,
                restoredManager.getEarnedBadgeCount()
        );

        assertTrue(restoredManager.isTierUnlocked(
                Question.PROFESSIONAL));

        assertEquals(
                200.0 / 3.0,
                restoredManager.getOverallProgressPercentage(),
                DELTA
        );
    }

    @Test
    public void nextTierAndInputValidationAreCorrect() {

        assertEquals(
                Question.ASSOCIATE,
                ProgressManager.getNextTier(
                        Question.FOUNDATIONAL)
        );

        assertEquals(
                Question.PROFESSIONAL,
                ProgressManager.getNextTier(
                        Question.ASSOCIATE)
        );

        assertNull(ProgressManager.getNextTier(
                Question.PROFESSIONAL));

        assertThrows(
                IllegalArgumentException.class,
                () -> ProgressManager.getNextTier("Invalid")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> progressManager.isTierUnlocked("Invalid")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> progressManager.isTierCompleted("Invalid")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ProgressManager.qualifiesForProgression(
                        -1, 10, false)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ProgressManager.qualifiesForProgression(
                        11, 10, false)
        );
    }

    // ==========================================
    // Helper methods
    // ==========================================

    private void completeFoundational() {

        progressManager.recordQuizResult(
                Question.FOUNDATIONAL,
                8,
                10,
                false
        );
    }

    private void completeAssociate() {

        progressManager.recordQuizResult(
                Question.ASSOCIATE,
                8,
                10,
                false
        );
    }

    private void completeProfessional() {

        progressManager.recordQuizResult(
                Question.PROFESSIONAL,
                8,
                10,
                false
        );
    }

    private void completeAllTiers() {

        completeFoundational();
        completeAssociate();
        completeProfessional();
    }
}
