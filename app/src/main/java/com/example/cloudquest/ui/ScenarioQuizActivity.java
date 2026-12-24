package com.example.cloudquest.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cloudquest.R;
import com.example.cloudquest.logic.ScoreManager;
import com.example.cloudquest.logic.ProgressManager;
import com.example.cloudquest.logic.QuizManager;
import com.example.cloudquest.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Displays interactive CloudQuest quiz questions.
 *
 * Supports single-choice questions, matching exercises,
 * immediate feedback and incorrect-question revision.
 *
 * Delegates answer evaluation and quiz progression
 * to QuizManager.
 */
public class ScenarioQuizActivity extends AppCompatActivity {

    // Intent extra keys
    public static final String EXTRA_TIER = "EXTRA_TIER";
    public static final String EXTRA_SCORE = "EXTRA_SCORE";
    public static final String EXTRA_TOTAL_QUESTIONS =
            "EXTRA_TOTAL_QUESTIONS";
    public static final String EXTRA_MISSED_IDS =
            "EXTRA_MISSED_IDS";
    public static final String EXTRA_REVISION_MODE =
            "EXTRA_REVISION_MODE";
    public static final String EXTRA_NEWLY_UNLOCKED_TIER =
            "EXTRA_NEWLY_UNLOCKED_TIER";

    // Application logic components
    private QuizManager quizManager;
    private ProgressManager progressManager;

    // Quiz session information
    private String selectedTier;
    private boolean revisionMode;

    // Quiz header and progress
    private TextView txtQuizTier;
    private TextView txtQuizScore;
    private TextView txtQuestionProgress;
    private ProgressBar progressQuiz;

    // Question information
    private TextView txtQuestionType;
    private TextView txtQuestion;
    private TextView txtQuestionInstruction;

    // Question containers
    private LinearLayout containerSingleChoice;
    private LinearLayout containerMatching;

    // Dynamically generated answer components
    private RadioGroup radioGroupAnswers;

    private final Map<String, Spinner> matchingSpinners =
            new LinkedHashMap<>();

    // Feedback components
    private LinearLayout containerFeedback;
    private ImageView imgFeedback;
    private TextView txtFeedbackTitle;
    private TextView txtFeedbackPoints;
    private TextView txtCorrectAnswer;
    private TextView txtExplanation;

    // Navigation buttons
    private ImageButton btnBack;
    private Button btnSubmitAnswer;
    private Button btnNextQuestion;

    /**
     * Initialises the quiz activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_scenario_quiz);

        configureWindowInsets();

        quizManager = new QuizManager();
        progressManager = new ProgressManager(this);

        initialiseViews();
        initialiseListeners();

        if (initialiseQuiz()) {
            displayQuestion();
        }
    }

    /**
     * Prevents content from overlapping system bars.
     */
    private void configureWindowInsets() {

        View root = findViewById(R.id.main);

        if (root != null) {

            int left = root.getPaddingLeft();
            int top = root.getPaddingTop();
            int right = root.getPaddingRight();
            int bottom = root.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(
                    root, (view, insets) -> {

                        androidx.core.graphics.Insets bars =
                                insets.getInsets(
                                        WindowInsetsCompat.Type.systemBars());

                        view.setPadding(
                                left + bars.left,
                                top + bars.top,
                                right + bars.right,
                                bottom + bars.bottom
                        );

                        return insets;
                    });

            ViewCompat.requestApplyInsets(root);
        }
    }

    /**
     * Connects Java variables to XML components.
     */
    private void initialiseViews() {

        txtQuizTier = findViewById(R.id.txtQuizTier);
        txtQuizScore = findViewById(R.id.txtQuizScore);

        txtQuestionProgress =
                findViewById(R.id.txtQuestionProgress);

        progressQuiz = findViewById(R.id.progressQuiz);

        txtQuestionType = findViewById(R.id.txtQuestionType);
        txtQuestion = findViewById(R.id.txtQuestion);

        txtQuestionInstruction =
                findViewById(R.id.txtQuestionInstruction);

        containerSingleChoice =
                findViewById(R.id.containerSingleChoice);

        containerMatching =
                findViewById(R.id.containerMatching);

        containerFeedback =
                findViewById(R.id.containerFeedback);

        imgFeedback = findViewById(R.id.imgFeedback);

        txtFeedbackTitle =
                findViewById(R.id.txtFeedbackTitle);

        txtFeedbackPoints =
                findViewById(R.id.txtFeedbackPoints);

        txtCorrectAnswer =
                findViewById(R.id.txtCorrectAnswer);

        txtExplanation = findViewById(R.id.txtExplanation);

        btnBack = findViewById(R.id.btnBack);

        btnSubmitAnswer =
                findViewById(R.id.btnSubmitAnswer);

        btnNextQuestion =
                findViewById(R.id.btnNextQuestion);
    }

    /**
     * Configures button and back navigation events.
     */
    private void initialiseListeners() {

        btnBack.setOnClickListener(
                view -> showExitConfirmation());

        btnSubmitAnswer.setOnClickListener(
                view -> submitAnswer());

        btnNextQuestion.setOnClickListener(
                view -> moveToNextQuestion());

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        showExitConfirmation();
                    }
                });
    }

    /**
     * Loads either a standard quiz or revision quiz.
     *
     * @return true if questions were successfully loaded
     */
    private boolean initialiseQuiz() {

        Intent intent = getIntent();

        selectedTier = intent.getStringExtra(EXTRA_TIER);

        revisionMode = intent.getBooleanExtra(
                EXTRA_REVISION_MODE, false);

        // Default tier
        if (selectedTier == null) {
            selectedTier = Question.FOUNDATIONAL;
        }

        // Prevent access to locked tiers
        if (!progressManager.isTierUnlocked(selectedTier)) {

            Toast.makeText(
                    this,
                    R.string.quiz_tier_locked,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return false;
        }

        if (revisionMode) {

            ArrayList<String> missedIds =
                    intent.getStringArrayListExtra(
                            EXTRA_MISSED_IDS);

            if (missedIds == null || missedIds.isEmpty()) {

                Toast.makeText(
                        this,
                        R.string.quiz_no_questions,
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return false;
            }

            quizManager.loadRevisionQuiz(
                    selectedTier, missedIds);

            txtQuizTier.setText(
                    R.string.quiz_revision_title);

        } else {

            quizManager.loadQuiz(selectedTier);
            txtQuizTier.setText(selectedTier);
        }
// Validate the standard quiz question count
        if (!revisionMode
                && quizManager.getTotalQuestions()
                != ScoreManager.QUESTIONS_PER_TIER) {

            Toast.makeText(
                    this,
                    R.string.quiz_invalid_question_count,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return false;
        }
        if (quizManager.getTotalQuestions() == 0) {

            Toast.makeText(
                    this,
                    R.string.quiz_no_questions,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return false;
        }

        return true;
    }

    /**
     * Displays the current quiz question.
     */
    private void displayQuestion() {

        Question question =
                quizManager.getCurrentQuestion();

        if (question == null) {
            finishQuiz();
            return;
        }

        resetQuestionInterface();
        updateQuizProgress();

        txtQuestion.setText(question.getPrompt());

        if (question.isSingleChoice()) {

            txtQuestionType.setText(
                    R.string.quiz_single_choice);

            txtQuestionInstruction.setText(
                    R.string.quiz_select_answer);

            displaySingleChoiceQuestion(question);

        } else if (question.isMatching()) {

            txtQuestionType.setText(
                    R.string.quiz_matching);

            txtQuestionInstruction.setText(
                    R.string.quiz_match_answers);

            displayMatchingQuestion(question);
        }
    }

    /**
     * Resets the interface before displaying a new question.
     */
    private void resetQuestionInterface() {

        containerSingleChoice.removeAllViews();
        containerMatching.removeAllViews();

        containerSingleChoice.setVisibility(View.GONE);
        containerMatching.setVisibility(View.GONE);

        containerFeedback.setVisibility(View.GONE);

        matchingSpinners.clear();
        radioGroupAnswers = null;

        btnSubmitAnswer.setEnabled(true);
        btnSubmitAnswer.setVisibility(View.VISIBLE);

        btnNextQuestion.setVisibility(View.GONE);
    }

    /**
     * Updates question numbering, progress and score.
     */
    private void updateQuizProgress() {

        int currentQuestion =
                quizManager.getCurrentQuestionNumber();

        int totalQuestions =
                quizManager.getTotalQuestions();

        int currentScore =
                quizManager.getCorrectAnswerCount();

        txtQuestionProgress.setText(
                getString(
                        R.string.quiz_question_progress,
                        currentQuestion,
                        totalQuestions
                ));

        txtQuizScore.setText(
                getString(
                        R.string.quiz_score_format,
                        currentScore,
                        totalQuestions
                ));

        progressQuiz.setMax(totalQuestions);
        progressQuiz.setProgress(currentQuestion);
    }

    /**
     * Dynamically generates single-choice answer options.
     *
     * @param question current single-choice question
     */
    private void displaySingleChoiceQuestion(
            Question question) {

        containerSingleChoice.setVisibility(View.VISIBLE);

        radioGroupAnswers = new RadioGroup(this);

        radioGroupAnswers.setOrientation(
                RadioGroup.VERTICAL);

        List<String> options = question.getOptions();

        for (int i = 0; i < options.size(); i++) {

            RadioButton answer = new RadioButton(this);

            answer.setId(View.generateViewId());
            answer.setTag(i);

            answer.setText(options.get(i));
            answer.setTextSize(15);

            answer.setTextColor(
                    getColor(R.color.text_primary));

            answer.setMinHeight(dpToPx(56));

            answer.setPadding(
                    dpToPx(12),
                    dpToPx(10),
                    dpToPx(12),
                    dpToPx(10)
            );

            answer.setBackgroundResource(
                    R.drawable.bg_answer_default);

            RadioGroup.LayoutParams params =
                    new RadioGroup.LayoutParams(
                            RadioGroup.LayoutParams.MATCH_PARENT,
                            RadioGroup.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 0, 0, dpToPx(10));

            radioGroupAnswers.addView(answer, params);
        }

        radioGroupAnswers.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    for (int i = 0;
                         i < group.getChildCount(); i++) {

                        View option = group.getChildAt(i);

                        if (option.getId() == checkedId) {

                            option.setBackgroundResource(
                                    R.drawable.bg_answer_selected);

                        } else {

                            option.setBackgroundResource(
                                    R.drawable.bg_answer_default);
                        }
                    }
                });

        containerSingleChoice.addView(radioGroupAnswers);
    }

    /**
     * Dynamically generates matching questions using
     * dropdown answer selectors.
     *
     * @param question current matching question
     */
    private void displayMatchingQuestion(
            Question question) {

        containerMatching.setVisibility(View.VISIBLE);

        Map<String, String> pairs =
                question.getMatchingPairs();

        List<String> answerOptions =
                new ArrayList<>(pairs.values());

        // Randomise answers to avoid revealing correct pairs
        Collections.shuffle(answerOptions);

        answerOptions.add(
                0, getString(R.string.quiz_select_match));

        for (String item : pairs.keySet()) {

            LinearLayout matchingRow =
                    new LinearLayout(this);

            matchingRow.setOrientation(
                    LinearLayout.VERTICAL);

            matchingRow.setPadding(
                    dpToPx(12),
                    dpToPx(12),
                    dpToPx(12),
                    dpToPx(12)
            );

            matchingRow.setBackgroundResource(
                    R.drawable.bg_answer_default);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            rowParams.setMargins(0, 0, 0, dpToPx(10));

            TextView label = new TextView(this);

            label.setText(item);
            label.setTextSize(15);

            label.setTextColor(
                    getColor(R.color.text_primary));

            label.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD);

            Spinner spinner = new Spinner(this);

            spinner.setId(View.generateViewId());
            spinner.setMinimumHeight(dpToPx(48));
            spinner.setContentDescription(item);

            ArrayAdapter<String> adapter =
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            answerOptions
                    );

            adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item);

            spinner.setAdapter(adapter);

            label.setLabelFor(spinner.getId());

            matchingRow.addView(label);
            matchingRow.addView(spinner);

            containerMatching.addView(
                    matchingRow, rowParams);

            matchingSpinners.put(item, spinner);
        }
    }

    /**
     * Validates and evaluates the submitted answer.
     */
    private void submitAnswer() {

        // Prevent duplicate submissions
        if (quizManager.isAnswerSubmitted()) {
            return;
        }

        Question question =
                quizManager.getCurrentQuestion();

        if (question == null) {
            return;
        }

        boolean correct;

        if (question.isSingleChoice()) {

            int selectedId =
                    radioGroupAnswers.getCheckedRadioButtonId();

            if (selectedId == View.NO_ID) {

                Toast.makeText(
                        this,
                        R.string.quiz_no_answer_selected,
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            RadioButton selectedAnswer =
                    radioGroupAnswers.findViewById(selectedId);

            int selectedIndex =
                    (Integer) selectedAnswer.getTag();

            correct = quizManager.evaluateAnswer(
                    selectedIndex);

            highlightSingleChoiceAnswers(
                    question, selectedIndex);

        } else {

            Map<String, String> submittedPairs =
                    new LinkedHashMap<>();

            for (Map.Entry<String, Spinner> entry :
                    matchingSpinners.entrySet()) {

                Spinner spinner = entry.getValue();

                if (spinner.getSelectedItemPosition() == 0) {

                    Toast.makeText(
                            this,
                            R.string.quiz_incomplete_matching,
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                submittedPairs.put(
                        entry.getKey(),
                        spinner.getSelectedItem().toString()
                );
            }

            correct = quizManager.evaluateAnswer(
                    submittedPairs);

            highlightMatchingAnswers(
                    question, submittedPairs);
        }

// Ensure the answer was successfully recorded
        if (!quizManager.isAnswerSubmitted()) {

            return;
        }

        displayFeedback(question, correct);
        updateQuizProgress();

        btnSubmitAnswer.setEnabled(false);
        btnSubmitAnswer.setVisibility(View.GONE);

        btnNextQuestion.setVisibility(View.VISIBLE);

        if (quizManager.getCurrentQuestionNumber()
                == quizManager.getTotalQuestions()) {

            if (revisionMode) {

                btnNextQuestion.setText(
                        R.string.quiz_finish_revision);

            } else {

                btnNextQuestion.setText("View Results");
            }

        } else {

            btnNextQuestion.setText(
                    R.string.quiz_next_question);
        }
    }

    /**
     * Highlights correct and incorrect single-choice answers.
     */
    private void highlightSingleChoiceAnswers(
            Question question,
            int selectedIndex) {

        int correctIndex =
                question.getCorrectAnswerIndex();

        for (int i = 0;
             i < radioGroupAnswers.getChildCount(); i++) {

            RadioButton answer =
                    (RadioButton) radioGroupAnswers.getChildAt(i);

            answer.setEnabled(false);

            if (i == correctIndex) {

                answer.setBackgroundResource(
                        R.drawable.bg_answer_correct);

            } else if (i == selectedIndex) {

                answer.setBackgroundResource(
                        R.drawable.bg_answer_incorrect);

            } else {

                answer.setBackgroundResource(
                        R.drawable.bg_answer_default);
            }
        }
    }

    /**
     * Highlights correct and incorrect matching selections.
     */
    private void highlightMatchingAnswers(
            Question question,
            Map<String, String> submittedPairs) {

        Map<String, String> correctPairs =
                question.getMatchingPairs();

        for (Map.Entry<String, Spinner> entry :
                matchingSpinners.entrySet()) {

            String item = entry.getKey();

            Spinner spinner = entry.getValue();

            spinner.setEnabled(false);

            View matchingRow =
                    (View) spinner.getParent();

            if (correctPairs.get(item).equals(
                    submittedPairs.get(item))) {

                matchingRow.setBackgroundResource(
                        R.drawable.bg_answer_correct);

            } else {

                matchingRow.setBackgroundResource(
                        R.drawable.bg_answer_incorrect);
            }
        }
    }

    /**
     * Displays immediate feedback and an explanation.
     */
    private void displayFeedback(
            Question question,
            boolean correct) {

        containerFeedback.setVisibility(View.VISIBLE);

        if (correct) {

            containerFeedback.setBackgroundResource(
                    R.drawable.bg_feedback_correct);

            imgFeedback.setImageResource(
                    R.drawable.ic_correct);

            txtFeedbackTitle.setText("Correct!");

            txtFeedbackTitle.setTextColor(
                    getColor(R.color.correct_green));

            txtFeedbackPoints.setText("+1 point");

        } else {

            containerFeedback.setBackgroundResource(
                    R.drawable.bg_feedback_incorrect);

            imgFeedback.setImageResource(
                    R.drawable.ic_incorrect);

            txtFeedbackTitle.setText("Incorrect");

            txtFeedbackTitle.setTextColor(
                    getColor(R.color.incorrect_red));

            txtFeedbackPoints.setText("+0 points");
        }

        txtCorrectAnswer.setText(
                buildCorrectAnswerText(question));

        txtExplanation.setText(
                question.getExplanation());
    }

    /**
     * Generates readable correct-answer information.
     */
    private String buildCorrectAnswerText(
            Question question) {

        StringBuilder answer =
                new StringBuilder("Correct answer:\n");

        if (question.isSingleChoice()) {

            answer.append(
                    question.getOptions().get(
                            question.getCorrectAnswerIndex()));

        } else {

            for (Map.Entry<String, String> pair :
                    question.getMatchingPairs().entrySet()) {

                answer.append(pair.getKey())
                        .append(" → ")
                        .append(pair.getValue())
                        .append("\n");
            }
        }

        return answer.toString().trim();
    }

    /**
     * Advances to the next question or completes the quiz.
     */
    private void moveToNextQuestion() {

        // Prevent progression before an answer is submitted
        if (!quizManager.isAnswerSubmitted()) {
            return;
        }

        // Advance the quiz session
        quizManager.nextQuestion();

        // Determine whether the quiz has been completed
        if (quizManager.isQuizComplete()) {

            finishQuiz();

        } else {

            displayQuestion();
        }
    }

    /**
     * Records completed quiz results and prepares
     * navigation to the summary screen.
     */
    private void finishQuiz() {

        int score =
                quizManager.getCorrectAnswerCount();

        int totalQuestions =
                quizManager.getTotalQuestions();

        // Stores the newly unlocked tier, if applicable
        String newlyUnlockedTier = null;

// Revision quizzes do not affect official progress
        if (!revisionMode) {

            newlyUnlockedTier =
                    progressManager.recordQuizResult(
                            selectedTier,
                            score,
                            totalQuestions,
                            false
                    );
        }

        if (revisionMode) {

            Toast.makeText(
                    this,
                    R.string.quiz_revision_complete,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }


// Create an Intent to launch the summary activity
        Intent intent = new Intent(
                ScenarioQuizActivity.this,
                SummaryActivity.class
        );

// Transfer the selected learning tier
        intent.putExtra(EXTRA_TIER, selectedTier);

// Transfer the final quiz score
        intent.putExtra(EXTRA_SCORE, score);

// Transfer the total number of questions
        intent.putExtra(
                EXTRA_TOTAL_QUESTIONS,
                totalQuestions
        );

// Transfer incorrectly answered question IDs
        intent.putStringArrayListExtra(
                EXTRA_MISSED_IDS,
                new ArrayList<>(quizManager.getMissedQuestionIds())
        );

// Identify this as a standard quiz session
        intent.putExtra(EXTRA_REVISION_MODE, false);
        intent.putExtra(
                EXTRA_NEWLY_UNLOCKED_TIER,
                newlyUnlockedTier
        );

// Launch the summary activity
        startActivity(intent);

// Close the completed quiz activity
        finish();

    }

    /**
     * Requests confirmation before abandoning a quiz.
     */
    private void showExitConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.quiz_exit_title)
                .setMessage(R.string.quiz_exit_message)

                .setNegativeButton(
                        R.string.quiz_continue,
                        (dialog, which) -> dialog.dismiss())

                .setPositiveButton(
                        R.string.quiz_confirm_exit,
                        (dialog, which) -> finish())

                .show();
    }

    /**
     * Converts density-independent pixels to screen pixels.
     */
    private int dpToPx(int dp) {

        return Math.round(
                dp * getResources()
                        .getDisplayMetrics().density);
    }
}
