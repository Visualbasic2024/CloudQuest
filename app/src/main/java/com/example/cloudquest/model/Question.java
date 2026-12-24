package com.example.cloudquest.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an individual CloudQuest quiz question.
 *
 * Supports scenario-based single-choice questions
 * and matching exercises.
 */
public class Question {

    // Supported learning tiers
    public static final String FOUNDATIONAL = "Foundational";
    public static final String ASSOCIATE = "Associate";
    public static final String PROFESSIONAL = "Professional";

    // Supported question types
    public static final String SINGLE_CHOICE = "SINGLE_CHOICE";
    public static final String MATCHING = "MATCHING";

    // Common question attributes
    private final String questionId;
    private final String tier;
    private final String questionType;
    private final String prompt;
    private final String explanation;

    // Single-choice question attributes
    private final List<String> options;
    private final int correctAnswerIndex;

    // Matching question attributes
    private final Map<String, String> matchingPairs;

    /**
     * Creates a scenario-based single-choice question.
     *
     * @param questionId Unique question identifier
     * @param tier Learning difficulty tier
     * @param prompt Question or scenario text
     * @param options Available answer options
     * @param correctAnswerIndex Index of the correct answer
     * @param explanation Explanation of the correct answer
     */
    public Question(
            String questionId,
            String tier,
            String prompt,
            List<String> options,
            int correctAnswerIndex,
            String explanation) {

        validateCommonAttributes(
                questionId,
                tier,
                prompt,
                explanation
        );

        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two answer options are required.");
        }
// Validate individual answer options
        for (String option : options) {

            if (option == null || option.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Answer options cannot be empty.");
            }
        }

        if (correctAnswerIndex < 0
                || correctAnswerIndex >= options.size()) {
            throw new IllegalArgumentException(
                    "Invalid correct answer index.");
        }

        this.questionId = questionId;
        this.tier = tier;
        this.questionType = SINGLE_CHOICE;
        this.prompt = prompt;
        this.explanation = explanation;

        this.options = Collections.unmodifiableList(
                new ArrayList<>(options));

        this.correctAnswerIndex = correctAnswerIndex;
        this.matchingPairs = Collections.emptyMap();
    }

    /**
     * Creates a matching question.
     *
     * @param questionId Unique question identifier
     * @param tier Learning difficulty tier
     * @param prompt Matching exercise instructions
     * @param matchingPairs Correct matching relationships
     * @param explanation Explanation of the correct matches
     */
    public Question(
            String questionId,
            String tier,
            String prompt,
            Map<String, String> matchingPairs,
            String explanation) {

        validateCommonAttributes(
                questionId,
                tier,
                prompt,
                explanation
        );

        if (matchingPairs == null || matchingPairs.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two matching pairs are required.");
        }
// Validate individual matching pairs
        for (Map.Entry<String, String> pair
                : matchingPairs.entrySet()) {

            if (pair.getKey() == null
                    || pair.getKey().trim().isEmpty()
                    || pair.getValue() == null
                    || pair.getValue().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Matching pairs cannot contain empty values.");
            }
        }

        this.questionId = questionId;
        this.tier = tier;
        this.questionType = MATCHING;
        this.prompt = prompt;
        this.explanation = explanation;

        this.options = Collections.emptyList();
        this.correctAnswerIndex = -1;

        this.matchingPairs = Collections.unmodifiableMap(
                new LinkedHashMap<>(matchingPairs));
    }

    /**
     * Validates attributes shared by all question types.
     *
     * @param questionId unique question identifier
     * @param tier selected learning tier
     * @param prompt question text
     * @param explanation answer explanation
     */
    private static void validateCommonAttributes(
            String questionId,
            String tier,
            String prompt,
            String explanation) {

        if (questionId == null
                || questionId.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Question ID is required.");
        }

        if (!FOUNDATIONAL.equals(tier)
                && !ASSOCIATE.equals(tier)
                && !PROFESSIONAL.equals(tier)) {

            throw new IllegalArgumentException(
                    "Invalid learning tier.");
        }

        if (prompt == null
                || prompt.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Question prompt is required.");
        }

        if (explanation == null
                || explanation.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Answer explanation is required.");
        }
    }

    // Common question getters

    public String getQuestionId() {
        return questionId;
    }

    public String getTier() {
        return tier;
    }

    public String getQuestionType() {
        return questionType;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getExplanation() {
        return explanation;
    }

    // Single-choice question getters

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    // Matching question getter

    public Map<String, String> getMatchingPairs() {
        return matchingPairs;
    }

    /**
     * Determines whether this is a single-choice question.
     */
    public boolean isSingleChoice() {
        return SINGLE_CHOICE.equals(questionType);
    }

    /**
     * Determines whether this is a matching question.
     */
    public boolean isMatching() {
        return MATCHING.equals(questionType);
    }
}
