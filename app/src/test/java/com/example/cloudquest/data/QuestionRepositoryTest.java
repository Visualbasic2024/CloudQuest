package com.example.cloudquest.data;

import com.example.cloudquest.model.Question;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for the CloudQuest QuestionRepository.
 *
 * Tests repository initialisation, question retrieval,
 * tier distribution, revision functionality,
 * input handling and data integrity.
 */
public class QuestionRepositoryTest {

    private QuestionRepository repository;

    @Before
    public void setUp() {
        repository = new QuestionRepository();
    }

    // ==========================================
    // REPOSITORY INITIALISATION TESTS
    // ==========================================

    @Test
    public void testQuestionCount() {
        assertEquals(30, repository.getQuestionCount());
    }

    @Test
    public void testGetAllQuestions() {
        List<Question> questions = repository.getAllQuestions();

        assertNotNull(questions);
        assertEquals(30, questions.size());
    }

    // ==========================================
    // LEARNING TIER TESTS
    // ==========================================

    @Test
    public void testFoundationalQuestions() {
        List<Question> questions =
                repository.getQuestions(Question.FOUNDATIONAL);

        assertEquals(10, questions.size());

        for (Question question : questions) {
            assertEquals(
                    Question.FOUNDATIONAL,
                    question.getTier()
            );
        }
    }

    @Test
    public void testAssociateQuestions() {
        List<Question> questions =
                repository.getQuestions(Question.ASSOCIATE);

        assertEquals(10, questions.size());

        for (Question question : questions) {
            assertEquals(
                    Question.ASSOCIATE,
                    question.getTier()
            );
        }
    }

    @Test
    public void testProfessionalQuestions() {
        List<Question> questions =
                repository.getQuestions(Question.PROFESSIONAL);

        assertEquals(10, questions.size());

        for (Question question : questions) {
            assertEquals(
                    Question.PROFESSIONAL,
                    question.getTier()
            );
        }
    }

    @Test
    public void testTierLookupIgnoresCase() {
        assertEquals(
                10,
                repository.getQuestions("foundational").size()
        );

        assertEquals(
                10,
                repository.getQuestions("ASSOCIATE").size()
        );

        assertEquals(
                10,
                repository.getQuestions("professional").size()
        );
    }

    @Test
    public void testInvalidTierReturnsEmptyList() {
        assertTrue(
                repository.getQuestions("Expert").isEmpty()
        );

        assertTrue(
                repository.getQuestions("").isEmpty()
        );
    }

    @Test
    public void testNullTierReturnsEmptyList() {
        assertTrue(
                repository.getQuestions(null).isEmpty()
        );
    }

    // ==========================================
    // QUESTION TYPE DISTRIBUTION TESTS
    // ==========================================

    @Test
    public void testQuestionTypeDistribution() {

        String[] tiers = {
                Question.FOUNDATIONAL,
                Question.ASSOCIATE,
                Question.PROFESSIONAL
        };

        for (String tier : tiers) {

            int singleChoiceCount = 0;
            int matchingCount = 0;

            for (Question question :
                    repository.getQuestions(tier)) {

                if (question.isSingleChoice()) {
                    singleChoiceCount++;
                }

                if (question.isMatching()) {
                    matchingCount++;
                }
            }

            assertEquals(8, singleChoiceCount);
            assertEquals(2, matchingCount);
        }
    }

    // ==========================================
    // QUESTION ID RETRIEVAL TESTS
    // ==========================================

    @Test
    public void testGetQuestionByValidId() {
        Question question =
                repository.getQuestionById("F001");

        assertNotNull(question);
        assertEquals("F001", question.getQuestionId());
        assertEquals(
                Question.FOUNDATIONAL,
                question.getTier()
        );

        assertTrue(question.isSingleChoice());

        assertEquals(
                "Amazon S3",
                question.getOptions().get(
                        question.getCorrectAnswerIndex()
                )
        );
    }

    @Test
    public void testGetQuestionByInvalidId() {
        assertNull(repository.getQuestionById("X999"));
        assertNull(repository.getQuestionById(""));
    }

    @Test
    public void testGetQuestionByNullId() {
        assertNull(repository.getQuestionById(null));
    }

    @Test
    public void testQuestionIdIsCaseSensitive() {
        assertNotNull(repository.getQuestionById("F001"));
        assertNull(repository.getQuestionById("f001"));
    }

    // ==========================================
    // INCORRECT QUESTION REVISION TESTS
    // ==========================================

    @Test
    public void testGetQuestionsByIds() {

        List<String> ids = Arrays.asList(
                "F001",
                "A001",
                "P001"
        );

        List<Question> questions =
                repository.getQuestionsByIds(ids);

        assertEquals(3, questions.size());

        // Verify that the requested order is preserved.
        assertEquals("F001", questions.get(0).getQuestionId());
        assertEquals("A001", questions.get(1).getQuestionId());
        assertEquals("P001", questions.get(2).getQuestionId());
    }

    @Test
    public void testDuplicateQuestionIdsAreRemoved() {

        List<String> ids = Arrays.asList(
                "F001",
                "F001",
                "A001",
                "A001"
        );

        List<Question> questions =
                repository.getQuestionsByIds(ids);

        assertEquals(2, questions.size());

        assertEquals("F001", questions.get(0).getQuestionId());
        assertEquals("A001", questions.get(1).getQuestionId());
    }

    @Test
    public void testInvalidQuestionIdsAreIgnored() {

        List<String> ids = Arrays.asList(
                "F001",
                "INVALID",
                null,
                "A001"
        );

        List<Question> questions =
                repository.getQuestionsByIds(ids);

        assertEquals(2, questions.size());

        assertEquals("F001", questions.get(0).getQuestionId());
        assertEquals("A001", questions.get(1).getQuestionId());
    }

    @Test
    public void testEmptyAndNullQuestionIdLists() {

        assertTrue(
                repository.getQuestionsByIds(
                        Collections.emptyList()
                ).isEmpty()
        );

        assertTrue(
                repository.getQuestionsByIds(null).isEmpty()
        );
    }

    // ==========================================
    // DATA INTEGRITY TESTS
    // ==========================================

    @Test
    public void testAllQuestionIdsAreUnique() {

        Set<String> questionIds = new HashSet<>();

        for (Question question :
                repository.getAllQuestions()) {

            assertTrue(
                    "Duplicate question ID: "
                            + question.getQuestionId(),
                    questionIds.add(question.getQuestionId())
            );
        }

        assertEquals(30, questionIds.size());
    }

    @Test
    public void testAllQuestionsContainValidData() {

        for (Question question :
                repository.getAllQuestions()) {

            assertNotNull(question.getQuestionId());
            assertNotNull(question.getTier());
            assertNotNull(question.getPrompt());
            assertNotNull(question.getExplanation());

            assertFalse(question.getQuestionId().trim().isEmpty());
            assertFalse(question.getPrompt().trim().isEmpty());
            assertFalse(question.getExplanation().trim().isEmpty());

            if (question.isSingleChoice()) {

                assertEquals(4, question.getOptions().size());

                assertTrue(
                        question.getCorrectAnswerIndex() >= 0
                );

                assertTrue(
                        question.getCorrectAnswerIndex()
                                < question.getOptions().size()
                );

            } else if (question.isMatching()) {

                assertEquals(
                        4,
                        question.getMatchingPairs().size()
                );

            } else {
                fail("Unsupported question type.");
            }
        }
    }

    // ==========================================
    // DEFENSIVE COPYING TESTS
    // ==========================================

    @Test
    public void testRepositoryIsProtectedFromExternalChanges() {

        List<Question> allQuestions =
                repository.getAllQuestions();

        allQuestions.clear();

        assertEquals(30, repository.getQuestionCount());
        assertEquals(30, repository.getAllQuestions().size());

        List<Question> tierQuestions =
                repository.getQuestions(Question.FOUNDATIONAL);

        tierQuestions.clear();

        assertEquals(
                10,
                repository.getQuestions(
                        Question.FOUNDATIONAL
                ).size()
        );
    }
}