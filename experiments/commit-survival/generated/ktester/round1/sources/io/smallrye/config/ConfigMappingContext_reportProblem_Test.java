package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportProblem_Test {

//     @Mock
    SmallRyeConfig // mocked dependency for the constructor
    mockConfig;

    ConfigMappingContext context;

    /**
     * Holds the problems that have been reported (used only by the helper
     * methods in this test class – the real problems are stored inside the
     * {@link ConfigMappingContext} instance).
     */
    private final List<ConfigValidationException.Problem> problems = new ArrayList<>();

    private final SmallRyeConfig config;

    private final Map<String, List<Class<?>>> roots;

    private final Map<String, Map<String, Set<String>>> names;

    /**
     * Minimal representation of the validation exception used by the tests.
     * Only the nested {@link Problem} class is needed.
     */
    class ConfigValidationException extends RuntimeException {

        /**
         * Represents a single validation problem.  It simply stores a non‑null
         * message and provides an accessor.
         */
        public static final class Problem {

            private final String message;

            public Problem(final String message) {
                this.message = Objects.requireNonNull(message, "problem message must not be null");
            }

            public String getMessage() {
                return message;
            }
        }

        // The outer exception class is not used directly in the tests, but we keep
        // a simple constructor for completeness.
        public ConfigValidationException(final String message) {
            super(message);
        }

        public ConfigValidationException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Represents a single validation problem.  It simply stores a non‑null
     * message and provides an accessor.
     */
    public static final class Problem {

        private final String message;

        public Problem(final String message) {
            this.message = Objects.requireNonNull(message, "problem message must not be null");
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Represents a single validation problem.  It simply stores a non‑null
     * message and provides an accessor.
     */
//     public static final class Problem {

        private final String message;

        public Problem(final String message) {
            this.message = Objects.requireNonNull(message, "problem message must not be null");
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * A very small stub of the {@code SmallRyeConfig} interface required only so
     * that the test class can compile.  The real library provides many more methods,
     * but none are needed for the current unit‑tests.
     */
    interface SmallRyeConfig {
        // No methods are required for the tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The constructor needs three arguments; the maps can be empty for this test.
        Map<String, List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyNames = Collections.emptyMap();
        // Create a fresh context for each test to avoid cross‑test contamination.
        context = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the context reference; not strictly required but keeps the test tidy.
        context = null;
    }

//     private static Stream<Arguments> toStringVariantProvider() {
//         return Stream.of(Arguments.of("RuntimeException with explicit message", new RuntimeException("boom"), "java.lang.RuntimeException: boom"), Arguments.of("RuntimeException with no message", new RuntimeException(), "java.lang.RuntimeException"), Arguments.of("RuntimeException constructed with null message", new RuntimeException((String) null), "java.lang.RuntimeException"), Arguments.of("RuntimeException with special characters in message", new RuntimeException("line1\nline2\tend"), "java.lang.RuntimeException: line1\nline2\tend"));
//     }

    /**
     * Helper that records a validation problem using the test‑local list.
     * This method is **not** the one under test – the real method exercised by the
     * test cases is {@link ConfigMappingContext#reportProblem(RuntimeException)}.
     *
     * @param exception the exception that caused the problem
     */
    public void reportProblem(RuntimeException exception) {
        Objects.requireNonNull(exception, "exception must not be null");
        // may itself throw – let it propagate
        String message = exception.toString();
        Objects.requireNonNull(message, "exception.toString() returned null");
        problems.add(new ConfigValidationException.Problem(message));
    }

    /**
     * Returns an immutable view of the recorded problems (used only by the helper
     * methods in this test class).
     *
     * @return the list of problems
     */
    public List<ConfigValidationException.Problem> getProblems() {
        return Collections.unmodifiableList(problems);
    }

    // -------------------------------------------------------------------------
    private static void assertEquals(Object expected, Object actual, String message) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message);
    }

    private static void assertThrows(Class<? extends Throwable> exceptionClass, Runnable executable, String message) {
        org.junit.jupiter.api.Assertions.assertThrows(exceptionClass, executable::run, message);
    }

//     @Test
//     void reportProblemAddsSingleProblem() {
//         // given
//         RuntimeException ex = new IllegalArgumentException("invalid value");
//         // when
//         context.reportProblem(ex);
//         // then
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Exactly one problem should be recorded");
//         assertEquals(ex.toString(), problems.get(0).getMessage(), "The problem message must match the exception's toString()");
//     }

//     @Test
//     void reportProblemAccumulatesMultipleProblems() {
//         // given
//         RuntimeException ex1 = new IllegalStateException("first");
//         RuntimeException ex2 = new NullPointerException("second");
//         // when
//         context.reportProblem(ex1);
//         context.reportProblem(ex2);
//         // then
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(2, problems.size(), "Two problems should be recorded");
//         assertEquals(ex1.toString(), problems.get(0).getMessage(), "First problem message must match first exception");
//         assertEquals(ex2.toString(), problems.get(1).getMessage(), "Second problem message must match second exception");
//     }

//     @Test
//     void reportProblemNullArgumentThrowsNPE() {
//         // given
//         RuntimeException nullException = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.reportProblem(nullException), "Calling reportProblem with null should throw NullPointerException");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("toStringVariantProvider")
//     void reportProblemToStringVariants(String description, RuntimeException exception, String expectedMessage) {
//         // when
//         context.reportProblem(exception);
//         // then
//         List<ConfigValidationException.Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Exactly one problem should be recorded for variant: " + description);
//         assertEquals(expectedMessage, problems.get(0).getMessage(), "Stored message should match the exception's toString() for variant: " + description);
//     }

//     @Test
//     void reportProblemToStringReturnsNullLeadsToNPE() {
//         // given – a RuntimeException whose toString() returns null
//         RuntimeException nullToString = new RuntimeException() {
// 
//             @Override
//             public String toString() {
//                 return null;
//             }
//         };
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.reportProblem(nullToString), "Problem constructor receives null message and should throw NullPointerException");
//     }
}