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

import static org.junit.Assert.*;

/**
 * Android instrumented tests for the CloudQuest ScoreManager.
 *
 * Tests high score storage, retrieval, persistence,
 * tier independence, revision restrictions and validation.
 */
@RunWith(AndroidJUnit4.class)
public class ScoreManagerInstrumentedTest {

    private static final String TEST_PREFS_NAME =
            "CloudQuestScoreTestPrefs";

    private Context testContext;
    private SharedPreferences preferences;
    private ScoreManager scoreManager;

    /**
     * Initialises an isolated testing environment
     * before each test case.
     */
    @Before
    public void setUp() {

        Context appContext = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        preferences = appContext.getSharedPreferences(
                TEST_PREFS_NAME,
                Context.MODE_PRIVATE
        );

        // Clear only the dedicated test preferences.
        assertTrue(preferences.edit().clear().commit());

        // Redirect ScoreManager to isolated test storage.
        testContext = new ContextWrapper(appContext) {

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

        scoreManager = new ScoreManager(testContext);
    }

    /**
     * Removes test data after each test case.
     */
    @After
    public void tearDown() {

        if (preferences != null) {
            assertTrue(preferences.edit().clear().commit());
        }
    }

    // ==========================================
    // 1. Default high score tests
    // ==========================================

    @Test
    public void defaultFoundationalHighScoreIsZero() {

        assertEquals(
                0,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void defaultAssociateHighScoreIsZero() {

        assertEquals(
                0,
                scoreManager.getHighScore(
                        Question.ASSOCIATE
                )
        );
    }

    @Test
    public void defaultProfessionalHighScoreIsZero() {

        assertEquals(
                0,
                scoreManager.getHighScore(
                        Question.PROFESSIONAL
                )
        );
    }

    // ==========================================
    // 2. High score storage and retrieval tests
    // ==========================================

    @Test
    public void newHighScoreIsSaved() {

        boolean updated = scoreManager.updateHighScore(
                Question.FOUNDATIONAL,
                8,
                10,
                false
        );

        assertTrue(updated);

        assertEquals(
                8,
                preferences.getInt(
                        "foundational_high_score",
                        0
                )
        );
    }

    @Test
    public void savedHighScoreIsRetrieved() {

        preferences.edit()
                .putInt("foundational_high_score", 9)
                .commit();

        assertEquals(
                9,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void higherScoreUpdatesPreviousHighScore() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 8, 10, false
        );

        assertTrue(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 9, 10, false
        ));

        assertEquals(
                9,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void lowerScoreDoesNotOverwriteHighScore() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 9, 10, false
        );

        assertFalse(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 7, 10, false
        ));

        assertEquals(
                9,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void equalScoreDoesNotUpdateHighScore() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 8, 10, false
        );

        assertFalse(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 8, 10, false
        ));

        assertEquals(
                8,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    // ==========================================
    // 3. Tier independence and persistence tests
    // ==========================================

    @Test
    public void eachTierMaintainsIndependentHighScore() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 9, 10, false
        );

        scoreManager.updateHighScore(
                Question.ASSOCIATE, 8, 10, false
        );

        scoreManager.updateHighScore(
                Question.PROFESSIONAL, 10, 10, false
        );

        assertEquals(
                9,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );

        assertEquals(
                8,
                scoreManager.getHighScore(
                        Question.ASSOCIATE
                )
        );

        assertEquals(
                10,
                scoreManager.getHighScore(
                        Question.PROFESSIONAL
                )
        );
    }

    @Test
    public void highScorePersistsAcrossManagerInstances() {

        scoreManager.updateHighScore(
                Question.PROFESSIONAL, 9, 10, false
        );

        ScoreManager newScoreManager =
                new ScoreManager(testContext);

        assertEquals(
                9,
                newScoreManager.getHighScore(
                        Question.PROFESSIONAL
                )
        );
    }

    // ==========================================
    // 4. Revision and quiz restriction tests
    // ==========================================

    @Test
    public void revisionQuizCannotUpdateHighScore() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 8, 10, false
        );

        assertFalse(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 10, 10, true
        ));

        assertEquals(
                8,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void nonStandardQuizCannotUpdateHighScore() {

        assertFalse(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 5, 5, false
        ));

        assertEquals(
                0,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    // ==========================================
    // 5. Input validation tests
    // ==========================================

    @Test(expected = IllegalArgumentException.class)
    public void invalidLearningTierThrowsException() {

        scoreManager.getHighScore("InvalidTier");
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeScoreThrowsException() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, -1, 10, false
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void excessiveScoreThrowsException() {

        scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 11, 10, false
        );
    }

    // ==========================================
    // 6. Boundary condition tests
    // ==========================================

    @Test
    public void maximumHighScoreIsSaved() {

        assertTrue(scoreManager.updateHighScore(
                Question.PROFESSIONAL, 10, 10, false
        ));

        assertEquals(
                10,
                scoreManager.getHighScore(
                        Question.PROFESSIONAL
                )
        );
    }

    @Test
    public void zeroScoreDoesNotUpdateHighScore() {

        assertFalse(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 0, 10, false
        ));

        assertEquals(
                0,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }

    @Test
    public void scoreBelowPassingThresholdCanBeSaved() {

        assertTrue(scoreManager.updateHighScore(
                Question.FOUNDATIONAL, 7, 10, false
        ));

        assertEquals(
                7,
                scoreManager.getHighScore(
                        Question.FOUNDATIONAL
                )
        );
    }
}
