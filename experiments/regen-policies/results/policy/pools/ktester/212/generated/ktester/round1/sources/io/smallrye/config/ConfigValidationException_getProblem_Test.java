package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigValidationException_getProblem_Test {

    // The array of problems used for the tests
    private Problem[] problems;

    // Instance of the class under test
    private ConfigValidationException exception;

    @BeforeEach
    void setupBeforeEach() {
        // Create a small set of mock Problem instances
        Problem problem0 = mock(Problem.class);
        Problem problem1 = mock(Problem.class);
        Problem problem2 = mock(Problem.class);
        // Initialise the array and the exception under test
        problems = new Problem[] { problem0, problem1, problem2 };
        exception = new ConfigValidationException(problems);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse
        exception = null;
        problems = null;
    }

    private static Stream<Arguments> validIndexProvider() {
        // Build a fresh fixture for the provider to avoid sharing mocks across tests
        Problem p0 = mock(Problem.class);
        Problem p1 = mock(Problem.class);
        Problem p2 = mock(Problem.class);
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p0, p1, p2 });
        // The provider returns the index together with the expected mock from the freshly built array
        return Stream.of(Arguments.of(0, p0), Arguments.of(1, p1), Arguments.of(2, p2));
    }

    private static Stream<Integer> invalidIndexProvider() {
        // -1 (negative), 2 (size), 5 (far beyond)
        return Stream.of(-1, 2, 5);
    }

    @Test
    void getProblem_returnsCorrectElement_forValidIndex() {
        // given – the set‑up performed in @BeforeEach
        // when
        Problem result0 = exception.getProblem(0);
        Problem result1 = exception.getProblem(1);
        Problem result2 = exception.getProblem(2);
        // then
        assertSame(problems[0], result0, "Problem at index 0 should be returned");
        assertSame(problems[1], result1, "Problem at index 1 should be returned");
        assertSame(problems[2], result2, "Problem at index 2 should be returned");
    }

    @Test
    void getProblem_throwsArrayIndexOutOfBoundsException_forInvalidIndex() {
        // given – the set‑up performed in @BeforeEach
        // one past the last valid index
        int invalidIndex = problems.length;
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(invalidIndex));
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "index {0} should throw IndexOutOfBoundsException")
    @MethodSource("invalidIndexProvider")
    void getProblem_throwsIndexOutOfBoundsException_forInvalidIndex(int invalidIndex) {
        // given – an exception with exactly two elements
        Problem p0 = mock(Problem.class);
        Problem p1 = mock(Problem.class);
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p0, p1 });
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> ex.getProblem(invalidIndex), () -> "Accessing index " + invalidIndex + " should fail with IndexOutOfBoundsException");
    }

    // -------------------------------------------------------------------------
    @Test
    void getProblem_throwsIndexOutOfBoundsException_whenArrayIsEmpty() {
        // given – an exception constructed with an empty array
        ConfigValidationException emptyEx = new ConfigValidationException(new Problem[0]);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> emptyEx.getProblem(0), "Calling getProblem(0) on an empty problems array must throw IndexOutOfBoundsException");
    }

    // -------------------------------------------------------------------------
    @Test
    void getProblem_returnsNull_whenArrayElementIsNull() {
        // given – array containing [null, problem]
        Problem realProblem = mock(Problem.class);
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { null, realProblem });
        // when
        Problem result0 = ex.getProblem(0);
        Problem result1 = ex.getProblem(1);
        // then
        assertNull(result0, "When the internal array entry is null, getProblem should return null");
        assertSame(realProblem, result1, "The non‑null element must be returned unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void getProblem_throwsNullPointerException_whenInternalArrayIsNull() throws Exception {
        // given – a normal exception instance, then force the private field to null
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { mock(Problem.class) });
        Field problemsField = ConfigValidationException.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        // inject null array
        problemsField.set(ex, null);
        // when / then
        assertThrows(NullPointerException.class, () -> ex.getProblem(0), "If the internal problems array is null, getProblem should throw NullPointerException");
    }

    // -------------------------------------------------------------------------
    @Test
    void getProblem_returnsCorrectElement_forValidIndex_originalFixture() {
        // given – the set‑up performed in @BeforeEach (array size 3)
        // when
        Problem result0 = exception.getProblem(0);
        Problem result1 = exception.getProblem(1);
        Problem result2 = exception.getProblem(2);
        // then
        assertSame(problems[0], result0, "Problem at index 0 should be returned");
        assertSame(problems[1], result1, "Problem at index 1 should be returned");
        assertSame(problems[2], result2, "Problem at index 2 should be returned");
    }

    @Test
    void getProblem_throwsArrayIndexOutOfBoundsException_forInvalidIndex_originalFixture() {
        // given – the set‑up performed in @BeforeEach
        // one past the last valid index
        int invalidIndex = problems.length;
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> exception.getProblem(invalidIndex));
    }
}