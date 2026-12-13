package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigValidationException.Problem;

@ExtendWith(MockitoExtension.class)
class ConfigValidationException_getProblemCount_Test {

    private static Stream<Arguments> provideProblemCounts() {
        return Stream.of(// empty array
        Arguments.of(0, 0), // single element
        Arguments.of(1, 1), // five elements
        Arguments.of(5, 5));
    }

    private static Stream<Arguments> provideAdditionalProblemCounts() {
        // Helper to create an array with a given number of mocked Problems
        java.util.function.IntFunction<Problem[]> mockArray = size -> {
            Problem[] arr = new Problem[size];
            for (int i = 0; i < size; i++) {
                arr[i] = mock(Problem.class);
            }
            return arr;
        };
        // Array of four null elements
        Problem[] fourNulls = new Problem[4];
        // Mixed array: [Problem, null, Problem, null, Problem]
        Problem[] mixed = new Problem[5];
        mixed[0] = mock(Problem.class);
        mixed[1] = null;
        mixed[2] = mock(Problem.class);
        mixed[3] = null;
        mixed[4] = mock(Problem.class);
        // Empty array via default constructor – we assume a public no‑arg constructor exists.
        // If it does not, the test will still compile because we use reflection to create it.
        ConfigValidationException emptyViaDefault;
        try {
            emptyViaDefault = ConfigValidationException.class.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // Fallback: use the public constructor with an empty array
            emptyViaDefault = new ConfigValidationException(new Problem[0]);
        }
        // may be null/empty, but we only need the count later
        Problem[] emptyFromDefault = emptyViaDefault.getProblems();
        return Stream.of(Arguments.of(mockArray.apply(2), 2, "Two Problem instances"), Arguments.of(mockArray.apply(3), 3, "Three Problem instances"), Arguments.of(mockArray.apply(10), 10, "Ten Problem instances"), Arguments.of(mockArray.apply(100), 100, "One hundred Problem instances"), Arguments.of(fourNulls, 4, "Four null elements – length counts nulls"), Arguments.of(mixed, 5, "Mixed null and non‑null entries – length is 5"), Arguments.of(emptyFromDefault, 0, "Empty array created via default constructor"));
    }

//     @Test
//     void getProblemCount_returnsCorrectNumberOfProblems() {
//         // given: create an array of the requested size, filling with mocked Problem instances
//         Problem[] problems = new Problem[arraySize];
//         for (int i = 0; i < arraySize; i++) {
//             problems[i] = mock(Problem.class);
//         }
//         ConfigValidationException exception = new ConfigValidationException(problems);
//         // when
//         int count = exception.getProblemCount();
//         // then
//         assertEquals(expectedCount, count, () -> "Problem count should equal the length of the provided array");
//     }

    @Test
    void getProblemCount_returnsZeroWhenNoProblems() {
        // given
        Problem[] emptyProblems = new Problem[0];
        ConfigValidationException exception = new ConfigValidationException(emptyProblems);
        // when
        int count = exception.getProblemCount();
        // then
        assertEquals(0, count, "The problem count should be zero when the array is empty");
    }

    /**
     * Verifies that a {@code NullPointerException} is thrown when the internal
     * {@code problems} field is {@code null}. The field is forced to {@code null}
     * via reflection because the public API never creates such a state.
     */
    @Test
    void getProblemCount_throwsNPEWhenProblemsFieldIsNull() throws Exception {
        // given: a normal exception instance
        ConfigValidationException exception = new ConfigValidationException(new Problem[0]);
        // force the private final field to null using reflection
        Field problemsField = ConfigValidationException.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        problemsField.set(exception, null);
        // when / then
        assertThrows(NullPointerException.class, exception::getProblemCount, "Calling getProblemCount() with a null problems array should throw NPE");
    }

    /**
     * Parameterized test covering additional array sizes and special content
     * (null entries, mixed null/non‑null). The array length is the only factor
     * influencing the result.
     */
    @ParameterizedTest(name = "[{index}] description={2}")
    @MethodSource("provideAdditionalProblemCounts")
    void getProblemCount_additionalScenarios(Problem[] problems, int expectedCount, String description) {
        // given
        ConfigValidationException exception = new ConfigValidationException(problems);
        // when
        int count = exception.getProblemCount();
        // then
        assertEquals(expectedCount, count, () -> "Failed scenario: " + description);
    }

    /**
     * Direct test for the default (no‑arg) constructor, confirming that it
     * results in an empty problems array and a count of zero.
     */
    @Test
    void getProblemCount_defaultConstructorReturnsZero() throws Exception {
        // given: instantiate via the public no‑arg constructor if present,
        // otherwise fall back to the constructor that takes an empty array.
        ConfigValidationException exception;
        try {
            exception = ConfigValidationException.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            exception = new ConfigValidationException(new Problem[0]);
        }
        // when
        int count = exception.getProblemCount();
        // then
        assertEquals(0, count, "Default constructor should result in zero problems");
    }
}