package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import io.smallrye.config.ConfigValidationException.Problem;
import static io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValidationException_getProblemCount_Test {

    private ConfigValidationException exception;

    private Problem[] problems;

    @BeforeEach
    void setupBeforeEach() {
        // Default fixture: a non‑empty array of 3 mocked Problem instances.
        problems = new Problem[3];
        for (int i = 0; i < problems.length; i++) {
            problems[i] = mock(Problem.class);
        }
        exception = new ConfigValidationException(problems);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse in other tests.
        exception = null;
        problems = null;
    }

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// empty array
        Arguments.of(0, 0), // single problem
        Arguments.of(1, 1), // three problems
        Arguments.of(3, 3));
    }

    @Test
    void getProblemCount_returnsCorrectLength_forNonEmptyArray() {
        // given – the setup already created a 3‑element array
        int expected = problems.length;
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expected, actual, "getProblemCount() should return the length of the problems array");
    }

    @Test
    void getProblemCount_returnsZero_whenArrayIsEmpty() {
        // given
        problems = new Problem[0];
        exception = new ConfigValidationException(problems);
        int expected = 0;
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expected, actual, "getProblemCount() should return 0 for an empty problems array");
    }

    /* --------------------------------------------------------------
     * Basic scenarios – parameterized to avoid duplicated code.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: arraySize={0} → expectedCount={1}")
    @MethodSource("basicScenariosProvider")
    void getProblemCount_basicScenarios(int arraySize, int expectedCount) {
        // given – create an array with the requested size (filled with mocks)
        problems = new Problem[arraySize];
        for (int i = 0; i < arraySize; i++) {
            problems[i] = mock(Problem.class);
        }
        exception = new ConfigValidationException(problems);
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expectedCount, actual, "getProblemCount() should return the length of the problems array");
    }

    /* --------------------------------------------------------------
     * Edge case – explicit empty array (already covered by basic, but kept
     * for readability as per the original test case description).
     * -------------------------------------------------------------- */
    @Test
    void getProblemCount_explicitEmptyArray() {
        // given
        problems = new Problem[0];
        exception = new ConfigValidationException(problems);
        int expected = 0;
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expected, actual, "Explicitly constructed empty array should yield count 0");
    }

    /* --------------------------------------------------------------
     * Edge case – large collection (100 Problem instances).
     * -------------------------------------------------------------- */
    @Test
    void getProblemCount_largeArrayOfHundredProblems() {
        // given – create 100 mocked Problem objects
        problems = IntStream.range(0, 100).mapToObj(i -> mock(Problem.class)).toArray(Problem[]::new);
        exception = new ConfigValidationException(problems);
        int expected = 100;
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expected, actual, "Array with 100 problems should report count 100");
    }

    /* --------------------------------------------------------------
     * Edge case – array containing only null elements.
     * -------------------------------------------------------------- */
    @Test
    void getProblemCount_arrayWithOnlyNullElements() {
        // given
        problems = new Problem[] { null, null };
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ConfigValidationException(problems), "Constructor should reject arrays containing null elements");
    }

    /* --------------------------------------------------------------
     * Edge case – same Problem instance referenced multiple times.
     * -------------------------------------------------------------- */
    @Test
    void getProblemCount_arrayWithDuplicateReferences() {
        // given – a single mock shared across three slots
        Problem sharedProblem = mock(Problem.class);
        problems = new Problem[] { sharedProblem, sharedProblem, sharedProblem };
        exception = new ConfigValidationException(problems);
        int expected = 3;
        // when
        int actual = exception.getProblemCount();
        // then
        assertEquals(expected, actual, "Each array slot is counted, even if it references the same object");
    }

    /* --------------------------------------------------------------
     * Edge case – null array passed to the constructor.
     * The constructor stores the null reference, so calling getProblemCount()
     * must throw a NullPointerException when it tries to read problems.length.
     * -------------------------------------------------------------- */
    @Test
    void getProblemCount_nullArray_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> new ConfigValidationException(null), "Constructor should throw NPE when a null array is supplied");
    }
}
