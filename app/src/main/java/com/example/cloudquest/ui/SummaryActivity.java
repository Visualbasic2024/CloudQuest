package com.example.cloudquest.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cloudquest.R;
import com.example.cloudquest.logic.ProgressManager;
import com.example.cloudquest.logic.ScoreManager;
import com.example.cloudquest.model.Question;

import java.util.ArrayList;

/**
 * Displays the final results of a CloudQuest quiz.
 *
 * Responsible for displaying scores, performance,
 * tier progression and achievement information.
 *
 * Supports quiz repetition, incorrect-question revision
 * and navigation back to the home screen.
 */
public class SummaryActivity extends AppCompatActivity {


    // Quiz result information
    private String selectedTier;
    private String newlyUnlockedTier;
    private int score;
    private int totalQuestions;
    private int incorrectAnswers;
    private double percentage;
    private boolean passed;

    // Incorrect-question identifiers
    private ArrayList<String> missedQuestionIds;

    // Application logic component
    private ProgressManager progressManager;

    // Header components
    private ImageButton btnSummaryBack;
    private TextView txtSummaryTier;

    // Result card components
    private LinearLayout layoutSummaryResult;
    private ImageView imgSummaryResult;
    private TextView txtSummaryStatus;
    private TextView txtSummaryScore;
    private TextView txtSummaryPercentage;
    private TextView txtSummaryThreshold;

    // Performance breakdown components
    private TextView txtCorrectAnswers;
    private TextView txtIncorrectAnswers;

    // Tier progression components
    private LinearLayout layoutTierProgression;
    private ImageView imgTierProgression;
    private TextView txtTierStatus;
    private TextView txtTierDescription;

    // Achievement components
    private LinearLayout layoutAchievement;
    private ImageView imgAchievement;
    private TextView txtAchievementTitle;
    private TextView txtAchievementDescription;

    // Navigation buttons
    private Button btnReviewIncorrect;
    private Button btnRetryQuiz;
    private Button btnReturnHome;

    /**
     * Initialises the summary activity.
     *
     * @param savedInstanceState previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_summary);

        // Configure system bar spacing
        configureWindowInsets();

        // Initialise application logic
        progressManager = new ProgressManager(this);

        // Connect Java variables to XML components
        initialiseViews();

        // Retrieve completed quiz results
        if (!receiveQuizResults()) {
            returnHome();
            return;
        }

        // Display the quiz summary
        displaySummary();

        // Configure navigation buttons
        setupClickListeners();
    }

    /**
     * Prevents interface components from overlapping
     * the Android status and navigation bars.
     */
    private void configureWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.summaryRoot),
                (view, windowInsets) -> {

                    Insets systemBars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return windowInsets;
                }
        );
    }

    /**
     * Connects Java variables to the corresponding
     * XML interface components.
     */
    private void initialiseViews() {

        // Header
        btnSummaryBack =
                findViewById(R.id.btnSummaryBack);

        txtSummaryTier =
                findViewById(R.id.txtSummaryTier);

        // Result card
        layoutSummaryResult =
                findViewById(R.id.layoutSummaryResult);

        imgSummaryResult =
                findViewById(R.id.imgSummaryResult);

        txtSummaryStatus =
                findViewById(R.id.txtSummaryStatus);

        txtSummaryScore =
                findViewById(R.id.txtSummaryScore);

        txtSummaryPercentage =
                findViewById(R.id.txtSummaryPercentage);

        txtSummaryThreshold =
                findViewById(R.id.txtSummaryThreshold);

        // Performance breakdown
        txtCorrectAnswers =
                findViewById(R.id.txtCorrectAnswers);

        txtIncorrectAnswers =
                findViewById(R.id.txtIncorrectAnswers);

        // Tier progression
        layoutTierProgression =
                findViewById(R.id.layoutTierProgression);

        imgTierProgression =
                findViewById(R.id.imgTierProgression);

        txtTierStatus =
                findViewById(R.id.txtTierStatus);

        txtTierDescription =
                findViewById(R.id.txtTierDescription);

        // Achievements
        layoutAchievement =
                findViewById(R.id.layoutAchievement);

        imgAchievement =
                findViewById(R.id.imgAchievement);

        txtAchievementTitle =
                findViewById(R.id.txtAchievementTitle);

        txtAchievementDescription =
                findViewById(R.id.txtAchievementDescription);

        // Navigation buttons
        btnReviewIncorrect =
                findViewById(R.id.btnReviewIncorrect);

        btnRetryQuiz =
                findViewById(R.id.btnRetryQuiz);

        btnReturnHome =
                findViewById(R.id.btnReturnHome);
    }

    /**
     * Retrieves quiz results from ScenarioQuizActivity.
     *
     * @return true if valid quiz results were received
     */
    private boolean receiveQuizResults() {

        Intent intent = getIntent();

        selectedTier = intent.getStringExtra(
                ScenarioQuizActivity.EXTRA_TIER
        );

        // Retrieve the newly unlocked learning tier
        newlyUnlockedTier = intent.getStringExtra(
                ScenarioQuizActivity.EXTRA_NEWLY_UNLOCKED_TIER
        );

        score = intent.getIntExtra(
                ScenarioQuizActivity.EXTRA_SCORE,
                -1
        );

        totalQuestions = intent.getIntExtra(
                ScenarioQuizActivity.EXTRA_TOTAL_QUESTIONS,
                -1
        );

        missedQuestionIds = intent.getStringArrayListExtra(
                ScenarioQuizActivity.EXTRA_MISSED_IDS
        );

        boolean revisionMode = intent.getBooleanExtra(
                ScenarioQuizActivity.EXTRA_REVISION_MODE,
                false
        );

        // Only standard quizzes use this summary screen
        if (revisionMode) {
            return false;
        }

        // Validate the selected tier
        if (!Question.FOUNDATIONAL.equals(selectedTier)
                && !Question.ASSOCIATE.equals(selectedTier)
                && !Question.PROFESSIONAL.equals(selectedTier)) {

            return false;
        }

        // Validate the assessment results
        if (totalQuestions != ScoreManager.QUESTIONS_PER_TIER
                || score < 0
                || score > totalQuestions) {

            return false;
        }

        // Prevent null incorrect-question lists
        if (missedQuestionIds == null) {
            missedQuestionIds = new ArrayList<>();
        }

        // Calculate performance information
        incorrectAnswers = totalQuestions - score;

        // Delegate assessment calculations to ScoreManager
        percentage = ScoreManager.calculatePercentage(
                score,
                totalQuestions
        );

        passed = ScoreManager.hasPassed(
                score,
                totalQuestions
        );

        return true;
    }

    /**
     * Updates all summary screen components.
     */
    private void displaySummary() {

        displayQuizResult();

        displayPerformanceBreakdown();

        displayTierProgression();

        displayAchievement();

        configureRevisionButton();
    }

    /**
     * Displays the selected tier, final score,
     * percentage and pass or fail status.
     */
    private void displayQuizResult() {

        txtSummaryTier.setText(
                selectedTier + " Tier"
        );

        txtSummaryScore.setText(
                score + " / " + totalQuestions
        );

        txtSummaryPercentage.setText(
                Math.round(percentage) + "%"
        );

        txtSummaryThreshold.setText(
                "Minimum required: "
                        + ScoreManager.PASS_PERCENTAGE
                        + "%"
        );

        if (passed) {

            // Successful quiz result
            layoutSummaryResult.setBackgroundResource(
                    R.drawable.bg_summary_passed
            );

            imgSummaryResult.setImageResource(
                    R.drawable.ic_correct
            );

            txtSummaryStatus.setText("Quiz Passed!");

            txtSummaryStatus.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.correct_green
                    )
            );

            txtSummaryPercentage.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.correct_green
                    )
            );

        } else {

            // Unsuccessful quiz result
            layoutSummaryResult.setBackgroundResource(
                    R.drawable.bg_summary_failed
            );

            imgSummaryResult.setImageResource(
                    R.drawable.ic_incorrect
            );

            txtSummaryStatus.setText("Quiz Not Passed");

            txtSummaryStatus.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.incorrect_red
                    )
            );

            txtSummaryPercentage.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.incorrect_red
                    )
            );
        }
    }

    /**
     * Displays the number of correct and
     * incorrectly answered questions.
     */
    private void displayPerformanceBreakdown() {

        txtCorrectAnswers.setText(
                String.valueOf(score)
        );

        txtIncorrectAnswers.setText(
                String.valueOf(incorrectAnswers)
        );
    }

    /**
     * Displays the current learning progression
     * and next-tier availability.
     */
    private void displayTierProgression() {

        String nextTier =
                ProgressManager.getNextTier(selectedTier);

        // Professional is the final learning tier
        if (nextTier == null) {

            boolean allTiersCompleted =
                    progressManager.isAllTiersCompleted();

            if (allTiersCompleted) {

                imgTierProgression.setImageResource(
                        R.drawable.ic_correct
                );

                setProgressionIconColour(
                        R.color.unlocked_green
                );

                txtTierStatus.setText(
                        "All Tiers Completed!"
                );

                txtTierDescription.setText(
                        "You have completed all CloudQuest learning tiers."
                );

            } else {

                imgTierProgression.setImageResource(
                        R.drawable.ic_cloud
                );

                setProgressionIconColour(
                        R.color.primary_blue
                );

                txtTierStatus.setText(
                        "Final Learning Tier"
                );

                txtTierDescription.setText(
                        "Achieve at least 80% to complete the Professional tier."
                );
            }

            return;
        }

        // Check persistent tier-unlocking status
        boolean nextTierUnlocked =
                progressManager.isTierUnlocked(nextTier);

        if (nextTierUnlocked) {

            imgTierProgression.setImageResource(
                    R.drawable.ic_unlock
            );

            setProgressionIconColour(
                    R.color.unlocked_green
            );

            // Distinguish newly unlocked and previously unlocked tiers
            if (nextTier.equals(newlyUnlockedTier)) {

                txtTierStatus.setText(
                        nextTier + " Tier Unlocked!"
                );

                txtTierDescription.setText(
                        "You can now access the "
                                + nextTier
                                + " learning tier."
                );

            } else {

                txtTierStatus.setText(
                        nextTier + " Tier Available"
                );

                txtTierDescription.setText(
                        "You have already unlocked the "
                                + nextTier
                                + " learning tier."
                );
            }

        } else {

            imgTierProgression.setImageResource(
                    R.drawable.ic_lock
            );

            setProgressionIconColour(
                    R.color.locked_text
            );

            txtTierStatus.setText(
                    nextTier + " Tier Locked"
            );

            txtTierDescription.setText(
                    "Achieve at least 80% to unlock the next learning tier."
            );
        }
    }



    /**
     * Updates the colour of the tier progression icon.
     *
     * @param colourResource colour resource identifier
     */
    private void setProgressionIconColour(
            int colourResource) {

        imgTierProgression.setImageTintList(
                ColorStateList.valueOf(
                        ContextCompat.getColor(
                                this,
                                colourResource
                        )
                )
        );
    }

    /**
     * Displays the achievement associated with
     * a successfully completed learning tier.
     */
    private void displayAchievement() {

        // Retrieve the persistent achievement status
        boolean badgeEarned =
                progressManager.hasAchievementBadge(selectedTier);

        if (badgeEarned) {

            layoutAchievement.setVisibility(
                    View.VISIBLE
            );

            imgAchievement.setImageResource(
                    R.drawable.ic_badge
            );

            imgAchievement.setImageTintList(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(
                                    this,
                                    R.color.achievement_gold
                            )
                    )
            );

            txtAchievementTitle.setText(
                    "Achievement Unlocked"
            );

            txtAchievementDescription.setText(
                    selectedTier + " Badge"
            );

        } else {

            layoutAchievement.setVisibility(
                    View.GONE
            );
        }
    }

    /**
     * Configures the incorrect-question revision button.
     *
     * The button is hidden when there are no
     * incorrectly answered questions available.
     */
    private void configureRevisionButton() {

        if (missedQuestionIds.isEmpty()) {

            btnReviewIncorrect.setVisibility(
                    View.GONE
            );

        } else {

            btnReviewIncorrect.setVisibility(
                    View.VISIBLE
            );

            btnReviewIncorrect.setText(
                    "Review Incorrect Answers ("
                            + missedQuestionIds.size()
                            + ")"
            );
        }
    }

    /**
     * Configures navigation button interactions.
     */
    private void setupClickListeners() {

        btnSummaryBack.setOnClickListener(
                view -> returnHome()
        );

        btnReviewIncorrect.setOnClickListener(
                view -> startRevision()
        );

        btnRetryQuiz.setOnClickListener(
                view -> retryQuiz()
        );

        btnReturnHome.setOnClickListener(
                view -> returnHome()
        );
    }

    /**
     * Starts a revision session containing
     * previously incorrectly answered questions.
     */
    private void startRevision() {

        if (missedQuestionIds.isEmpty()) {
            return;
        }

        Intent intent = new Intent(
                SummaryActivity.this,
                ScenarioQuizActivity.class
        );

        intent.putExtra(
                ScenarioQuizActivity.EXTRA_TIER,
                selectedTier
        );

        intent.putExtra(
                ScenarioQuizActivity.EXTRA_REVISION_MODE,
                true
        );

        intent.putStringArrayListExtra(
                ScenarioQuizActivity.EXTRA_MISSED_IDS,
                new ArrayList<>(missedQuestionIds)
        );

        startActivity(intent);
    }

    /**
     * Starts a new standard quiz using
     * the same learning tier.
     */
    private void retryQuiz() {

        Intent intent = new Intent(
                SummaryActivity.this,
                ScenarioQuizActivity.class
        );

        intent.putExtra(
                ScenarioQuizActivity.EXTRA_TIER,
                selectedTier
        );

        intent.putExtra(
                ScenarioQuizActivity.EXTRA_REVISION_MODE,
                false
        );

        startActivity(intent);

        finish();
    }

    /**
     * Returns the user to the home screen.
     *
     * Clears intermediate activities to prevent
     * returning to a completed quiz.
     */
    private void returnHome() {

        Intent intent = new Intent(
                SummaryActivity.this,
                HomeActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);

        finish();
    }
}
