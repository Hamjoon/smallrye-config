package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockitoAnnotations;

/**
 * Unit tests for {@link ConfigValidationException#getProblemCount()}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigValidationExceptionGetProblemCountTest {

    /** Mockito session – closed after each test. */
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        // Initialise any @Mock fields that might be added later.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     Parameter providers for the tests                */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(
                arguments("When the exception is created with an empty Problem array, getProblemCount() should return 0.", 0, 0),
                arguments("When the exception is created with a single Problem element, getProblemCount() should return 1.", 1, 1),
                arguments("When the exception is created with five Problem elements, getProblemCount() should return 5.", 5, 5)
        );
    }

    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(
                // large array (100 elements)
                arguments(
                        "When the exception is created with a large array (100 Problem elements), getProblemCount() should return 100.",
                        (Supplier<ConfigValidationException.Problem[]>) () -> {
                            ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[100];
                            for (int i = 0; i < 100; i++) {
                                arr[i] = mock(ConfigValidationException.Problem.class);
                            }
                            return arr;
                        },
                        100,
                        false),

                // array containing only null entries
                arguments(
                        "When the exception is created with an array containing only null entries, getProblemCount() should return the array length (2).",
                        (Supplier<ConfigValidationException.Problem[]>) () -> new ConfigValidationException.Problem[] { null, null },
                        2,
                        false),

                // mixed array (valid, null, valid)
                arguments(
                        "When the exception is created with a mixed array (two valid Problem objects and one null), getProblemCount() should return 3, counting null elements as well.",
                        (Supplier<ConfigValidationException.Problem[]>) () -> {
                            ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
                            ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
                            return new ConfigValidationException.Problem[] { p1, null, p2 };
                        },
                        3,
                        false),

                // defensive‑copy verification – original array mutated after construction
                arguments(
                        "When the exception is created with an array of three Problem objects and the original array is later modified, getProblemCount() should still return 3, assuming the constructor defensively copies the array.",
                        (Supplier<ConfigValidationException.Problem[]>) () -> {
                            ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
                            ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
                            ConfigValidationException.Problem p3 = mock(ConfigValidationException.Problem.class);
                            return new ConfigValidationException.Problem[] { p1, p2, p3 };
                        },
                        3,
                        true)
        );
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(
                arguments("When the internal 'problems' field is null (e.g., the exception is instantiated via reflection with a null array), calling getProblemCount() should throw NullPointerException.", true),
                arguments("When the exception is created with a non‑null Problem array but the private 'problems' field is later set to null via reflection, getProblemCount() should throw NullPointerException.", true)
        );
    }

    /* --------------------------------------------------------------------- */
    /*                         Tests for getProblemCount()                     */
    /* --------------------------------------------------------------------- */

    @Test
    void getProblemCount_shouldReturnZeroWhenNoProblems() {
        ConfigValidationException.Problem[] empty = new ConfigValidationException.Problem[0];
        ConfigValidationException exception = new ConfigValidationException(empty);
        assertEquals(0, exception.getProblemCount(),
                "Problem count should be 0 when the exception is created with an empty array");
    }

    @Test
    void getProblemCount_shouldReturnArrayLength() {
        ConfigValidationException.Problem p1 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p2 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p3 = mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[] { p1, p2, p3 };
        ConfigValidationException exception = new ConfigValidationException(arr);
        assertEquals(3, exception.getProblemCount(),
                "Problem count should match the length of the supplied problems array");
    }

    @Test
    void getProblemCount_shouldCountNullElements() {
        ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[] { null, null };
        ConfigValidationException exception = new ConfigValidationException(arr);
        assertEquals(2, exception.getProblemCount(),
                "Problem count should be the array length even if the array contains null entries");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicScenariosProvider")
    void getProblemCount_basicScenarios(String description, int arraySize, int expectedCount) {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[arraySize];
        for (int i = 0; i < arraySize; i++) {
            problems[i] = mock(ConfigValidationException.Problem.class);
        }
        ConfigValidationException exception = new ConfigValidationException(problems);
        assertEquals(expectedCount, exception.getProblemCount(), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalScenariosProvider")
    void getProblemCount_additionalScenarios(String description,
                                             Supplier<ConfigValidationException.Problem[]> arraySupplier,
                                             int expectedCount,
                                             boolean modifyOriginalAfterConstruction) throws Exception {
        ConfigValidationException.Problem[] original = arraySupplier.get();
        ConfigValidationException exception = new ConfigValidationException(original);

        // If the test wants to verify defensive copying, mutate the original array after construction.
        if (modifyOriginalAfterConstruction && original.length > 0) {
            original[0] = null;
        }

        assertEquals(expectedCount, exception.getProblemCount(), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenariosProvider")
    void getProblemCount_exceptionScenarios(String description, boolean setToNullViaReflection) throws Exception {
        // Build a normal exception first.
        ConfigValidationException.Problem[] initial = new ConfigValidationException.Problem[] {
                mock(ConfigValidationException.Problem.class),
                mock(ConfigValidationException.Problem.class)
        };
        ConfigValidationException exception = new ConfigValidationException(initial);

        // Force the private 'problems' field to null via reflection.
        Field problemsField = ConfigValidationException.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        problemsField.set(exception, null);

        // The method must now throw NPE.
        assertThrows(NullPointerException.class, exception::getProblemCount, description);
    }
}