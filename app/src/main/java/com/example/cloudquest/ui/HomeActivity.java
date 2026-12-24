package com.example.cloudquest.ui;

import com.example.cloudquest.logic.ProgressManager;
import com.example.cloudquest.logic.ScoreManager;
import com.example.cloudquest.model.Question;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cloudquest.R;

/**
 * Displays learning tiers, progress, high scores
 * and achievement badges.
 */
public class HomeActivity extends AppCompatActivity {


    // Application logic components
    private ScoreManager scoreManager;
    private ProgressManager progressManager;

    // Learning tier buttons
    private Button btnFoundational;
    private Button btnAssociate;
    private Button btnProfessional;

    // Progress indicators
    private ProgressBar progressBar;
    private TextView txtProgress;

    // High score indicators
    private TextView txtFoundationalScore;
    private TextView txtAssociateScore;
    private TextView txtProfessionalScore;

    // Tier status icons
    private ImageView imgFoundationalStatus;
    private ImageView imgAssociateStatus;
    private ImageView imgProfessionalStatus;

    // Achievement badges
    private ImageView imgFoundationalBadge;
    private ImageView imgAssociateBadge;
    private ImageView imgProfessionalBadge;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home);

        // Initialise application logic components
        scoreManager = new ScoreManager(this);
        progressManager = new ProgressManager(this);

        // Prevent overlapping with Android system bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });


        initialiseViews();
        setupClickListeners();
    }

    /**
     * Refreshes the home screen whenever the user returns.
     */
    @Override
    protected void onResume() {
        super.onResume();
        updateHomeScreen();
    }

    /**
     * Connects Java variables to XML interface components.
     */
    private void initialiseViews() {

        btnFoundational = findViewById(R.id.btnFoundational);
        btnAssociate = findViewById(R.id.btnAssociate);
        btnProfessional = findViewById(R.id.btnProfessional);

        progressBar = findViewById(R.id.progressLearning);
        txtProgress = findViewById(R.id.txtProgress);

        txtFoundationalScore =
                findViewById(R.id.txtFoundationalScore);

        txtAssociateScore =
                findViewById(R.id.txtAssociateScore);

        txtProfessionalScore =
                findViewById(R.id.txtProfessionalScore);

        imgFoundationalStatus =
                findViewById(R.id.imgFoundationalStatus);

        imgAssociateStatus =
                findViewById(R.id.imgAssociateStatus);

        imgProfessionalStatus =
                findViewById(R.id.imgProfessionalStatus);

        imgFoundationalBadge =
                findViewById(R.id.imgFoundationalBadge);

        imgAssociateBadge =
                findViewById(R.id.imgAssociateBadge);

        imgProfessionalBadge =
                findViewById(R.id.imgProfessionalBadge);
    }

    /**
     * Retrieves saved scores and updates the interface.
     */
    private void updateHomeScreen() {

        // Retrieve persistent high scores
        int foundationalScore =
                scoreManager.getHighScore(Question.FOUNDATIONAL);

        int associateScore =
                scoreManager.getHighScore(Question.ASSOCIATE);

        int professionalScore =
                scoreManager.getHighScore(Question.PROFESSIONAL);


        // Determine unlocked learning tiers
        boolean foundationalUnlocked =
                progressManager.isTierUnlocked(Question.FOUNDATIONAL);

        boolean associateUnlocked =
                progressManager.isTierUnlocked(Question.ASSOCIATE);

        boolean professionalUnlocked =
                progressManager.isTierUnlocked(Question.PROFESSIONAL);

        // Display high scores
        txtFoundationalScore.setText(
                "High score: " + foundationalScore
                        + "/" + ScoreManager.QUESTIONS_PER_TIER);

        txtAssociateScore.setText(
                "High score: " + associateScore
                        + "/" + ScoreManager.QUESTIONS_PER_TIER);

        txtProfessionalScore.setText(
                "High score: " + professionalScore
                        + "/" + ScoreManager.QUESTIONS_PER_TIER);

        // Update learning tier states
        updateTier(btnFoundational,
                imgFoundationalStatus, foundationalUnlocked);

        updateTier(btnAssociate,
                imgAssociateStatus, associateUnlocked);

        updateTier(btnProfessional,
                imgProfessionalStatus, professionalUnlocked);


        // Retrieve overall learning progress
        int completedTiers =
                progressManager.getCompletedTierCount();

        int progressPercentage =
                (int) progressManager.getOverallProgressPercentage();

        // Update the overall learning progress bar
        progressBar.setMax(100);
        progressBar.setProgress(progressPercentage);

// Update the overall learning progress text
        txtProgress.setText(
                completedTiers + "/" + ProgressManager.TOTAL_TIERS
                        + " Tiers Completed"
        );

        // Retrieve achievement badge status
        boolean foundationalBadge =
                progressManager.hasAchievementBadge(Question.FOUNDATIONAL);

        boolean associateBadge =
                progressManager.hasAchievementBadge(Question.ASSOCIATE);

        boolean professionalBadge =
                progressManager.hasAchievementBadge(Question.PROFESSIONAL);

        // Update achievement badge appearance
        updateBadge(imgFoundationalBadge, foundationalBadge);
        updateBadge(imgAssociateBadge, associateBadge);
        updateBadge(imgProfessionalBadge, professionalBadge);
    }

    /**
     * Updates the appearance and availability of a tier.
     */
    private void updateTier(Button button,
                            ImageView statusIcon,
                            boolean unlocked) {

        button.setEnabled(unlocked);

        if (unlocked) {

            button.setText("Start Quiz");

            button.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(R.color.primary_blue)));

            button.setTextColor(
                    getColor(R.color.white));

            statusIcon.setImageResource(
                    R.drawable.ic_unlock);

        } else {

            button.setText("Locked");

            button.setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(R.color.locked_background)));

            button.setTextColor(
                    getColor(R.color.locked_text));

            statusIcon.setImageResource(
                    R.drawable.ic_lock);
        }
    }

    /**
     * Updates the appearance of an achievement badge.
     *
     * @param badge the achievement badge icon
     * @param earned whether the achievement has been earned
     */
    private void updateBadge(ImageView badge,
                             boolean earned) {

        if (earned) {

            badge.setColorFilter(
                    getColor(R.color.achievement_gold));

            badge.setAlpha(1.0f);

        } else {

            badge.setColorFilter(
                    getColor(R.color.achievement_locked));

            badge.setAlpha(0.5f);
        }
    }

    /**
     * Handles learning tier button interactions.
     */
    private void setupClickListeners() {

        btnFoundational.setOnClickListener(
                view -> startQuiz(Question.FOUNDATIONAL));

        btnAssociate.setOnClickListener(
                view -> startQuiz(Question.ASSOCIATE));

        btnProfessional.setOnClickListener(
                view -> startQuiz(Question.PROFESSIONAL));
    }


    /**
     * Launches the interactive quiz activity for the selected
     * learning tier.
     *
     * @param tier the selected learning tier
     */
    private void startQuiz(String tier) {

        // Create an Intent to launch the quiz activity
        Intent intent = new Intent(
                HomeActivity.this,
                ScenarioQuizActivity.class
        );

        // Pass the selected learning tier
        intent.putExtra(
                ScenarioQuizActivity.EXTRA_TIER,
                tier
        );

        // Launch the quiz screen
        startActivity(intent);
    }

}
