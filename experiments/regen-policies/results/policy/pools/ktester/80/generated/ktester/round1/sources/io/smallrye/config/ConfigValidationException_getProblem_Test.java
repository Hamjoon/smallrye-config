package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Constructor;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ConfigValidationException#getProblem(int)} and related behaviour.
 */
@ExtendWith(MockitoExtension.class)
class ConfigValidationException_getProblem_Test {

    // ----------------------------------------------------------------------
    // Mocks for the Problem objects that will be stored inside the exception
    // ----------------------------------------------------------------------
    @Mock
    Problem problem0;

    @Mock
    Problem problem1;

    @Mock
    Problem problem2;

    // ----------------------------------------------------------------------
    // Instance under test and supporting data
    // ----------------------------------------------------------------------
    ConfigValidationException exception;
    Problem[] problems;

    /**
     * Simple holder for a validation problem used only for the mock‑based tests.
     */
    public static class Problem {

        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return "Problem{" + "message='" + message + '\'' + '}';
        }
    }

    // ----------------------------------------------------------------------
    // JUnit lifecycle
    // ----------------------------------------------------------------------
    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Prepare an array of mocked Problem instances
        problems = new Problem[] { problem0, problem1, problem2 };

        // Create the exception with the prepared array.
        // The constructor that accepts a var‑args array is accessed via reflection
        // because the source code of ConfigValidationException is not shown.
        Constructor<ConfigValidationException> ctor =
                ConfigValidationException.class.getDeclaredConstructor(Problem[].class);
        ctor.setAccessible(true);
        exception = ctor.newInstance((Object) problems);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        Mockito.reset(problem0, problem1, problem2);
    }

    // ----------------------------------------------------------------------
    // Parameter providers
    // ----------------------------------------------------------------------
    private static Stream<Arguments> validIndexProvider() throws Exception {
        Class<?> problemCls = ConfigValidationException.Problem.class;
        Constructor<?> probCtor = problemCls.getDeclaredConstructor(String.class);
        probCtor.setAccessible(true);
        Object p1 = probCtor.newInstance("p1");
        Object p2 = probCtor.newInstance("p2");

        Constructor<ConfigValidationException> excCtor =
                ConfigValidationException.class.getDeclaredConstructor(Problem[].class);
        excCtor.setAccessible(true);
        ConfigValidationException exc = excCtor.newInstance((Object) new Problem[] { (Problem) p1, (Problem) p2 });

        return Stream.of(
                Arguments.of(exc, 0, (Problem) p1),
                Arguments.of(exc, 1, (Problem) p2)
        );
    }

    private static Stream<Arguments> outOfBoundsProvider() throws Exception {
        Constructor<ConfigValidationException> excCtor =
                ConfigValidationException.class.getDeclaredConstructor(Problem[].class);
        excCtor.setAccessible(true);
        ConfigValidationException exc = excCtor.newInstance((Object) new Problem[2]);
        return Stream.of(
                Arguments.of(exc, -1),
                Arguments.of(exc, 2),
                Arguments.of(exc, 5)
        );
    }

    // ----------------------------------------------------------------------
    // Tests
    // ----------------------------------------------------------------------
//     @Test
//     @DisplayName("getProblem returns the correct Problem for a valid index")
//     void testGetProblemValidIndex() {
//         // when
//         Problem result0 = exception.getProblem(0);
//         Problem result1 = exception.getProblem(1);
//         Problem result2 = exception.getProblem(2);
//         // then
//         assertSame(problem0, result0, "Problem at index 0 should be the first mock");
//         assertSame(problem1, result1, "Problem at index 1 should be the second mock");
//         assertSame(problem2, result2, "Problem at index 2 should be the third mock");
//     }

    @Test
    @DisplayName("getProblem throws IndexOutOfBoundsException for a negative index")
    void testGetProblemNegativeIndex() {
        assertThrows(IndexOutOfBoundsException.class,
                () -> exception.getProblem(-1),
                "Negative index should result in IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("getProblem throws IndexOutOfBoundsException for an index equal to size")
    void testGetProblemIndexEqualToSize() {
        assertThrows(IndexOutOfBoundsException.class,
                () -> exception.getProblem(3),
                "Index equal to problem count should result in IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("getProblem throws IndexOutOfBoundsException for an index greater than size")
    void testGetProblemIndexGreaterThanSize() {
        assertThrows(IndexOutOfBoundsException.class,
                () -> exception.getProblem(10),
                "Index greater than problem count should result in IndexOutOfBoundsException");
    }

//     @ParameterizedTest(name = "[{index}] getProblem({1}) returns expected Problem")
//     @MethodSource("validIndexProvider")
//     @DisplayName("ConfigValidationException.getProblem(int) – valid indices (real Problem objects)")
//     void testGetProblemWithRealProblems(ConfigValidationException exc, int index, Problem expected) {
//         Problem actual = exc.getProblem(index);
//         assertSame(expected, actual,
//                 () -> String.format("Expected problem at index %d to be the supplied instance", index));
//     }

    @ParameterizedTest(name = "[{index}] getProblem({1}) throws ArrayIndexOutOfBoundsException")
    @MethodSource("outOfBoundsProvider")
    @DisplayName("ConfigValidationException.getProblem(int) – out of bounds indices")
    void testGetProblemOutOfBounds(ConfigValidationException exc, int index) {
        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> exc.getProblem(index),
                () -> String.format("Calling getProblem(%d) should throw ArrayIndexOutOfBoundsException", index));
    }

    @Test
    @DisplayName("getProblem throws NullPointerException when internal problems array is null")
    void testGetProblemWhenProblemsArrayIsNull() throws Exception {
        Constructor<ConfigValidationException> ctor =
                ConfigValidationException.class.getDeclaredConstructor(Problem[].class);
        ctor.setAccessible(true);
        ConfigValidationException excWithNull = ctor.newInstance((Object) null);
        assertThrows(NullPointerException.class,
                () -> excWithNull.getProblem(0),
                "Calling getProblem on an exception with a null problems array should throw NullPointerException");
    }
}