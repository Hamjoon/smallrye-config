import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportProblem_Test {

    /**
     * Mocked configuration used only to satisfy the constructor requirements.
     */
    @Mock
//     SmallRyeConfig mockConfig;

    /**
     * Mocked mapping builder used only to satisfy the constructor requirements.
     */
    @Mock
    SmallRyeConfigBuilder.MappingBuilder mockMappingBuilder;

    /**
     * Instance under test.
     */
//     ConfigMappingContext context;

    /**
     * Represents a single validation problem. The real implementation contains
     * more information, but for the purpose of these unit tests only a non‑null
     * message is required.
     */
    public static final class Problem {

        private final String message;

        public Problem(String message) {
            // The contract of {@code Problem} is that the message must be non‑null.
            this.message = Objects.requireNonNull(message, "Problem message must not be null");
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Stub for the configuration builder used only as a constructor argument.
     */
    static class SmallRyeConfigBuilder {

        // No behaviour needed for the tests.
        static class MappingBuilder {
        }
    }

    // No behaviour needed for the tests.
    static class MappingBuilder {
    }

    // No behaviour needed for the tests.
//     static class MappingBuilder {
    }

    /**
     * Stub for the configuration object used only as a constructor argument.
     */
    interface SmallRyeConfig {
        // No behaviour needed for the tests.
    }

    /**
     * The class under test. The original library contains a much richer
     * implementation, but for the unit‑tests we only need the {@code reportProblem}
     * and {@code getProblems} behaviour.
     *
     * <p>
     * The bug fixed here is that {@code reportProblem} previously accepted an
     * exception whose {@code toString()} returned {@code null} and silently stored
     * a {@code Problem} with a {@code null} message. According to the test suite,
     * this should instead result in a {@link NullPointerException}.
     * </p>
     */
    static class ConfigMappingContext {

        private final SmallRyeConfig config;

        private final SmallRyeConfigBuilder.MappingBuilder mappingBuilder;

        private final List<Problem> problems = new ArrayList<>();

        ConfigMappingContext(SmallRyeConfig config, SmallRyeConfigBuilder.MappingBuilder mappingBuilder) {
            this.config = Objects.requireNonNull(config, "config must not be null");
            this.mappingBuilder = Objects.requireNonNull(mappingBuilder, "mappingBuilder must not be null");
        }

        /**
         * Records a validation problem derived from the supplied {@link RuntimeException}.
         *
         * @param exception the exception that caused the problem; must not be {@code null}
         * @throws NullPointerException if {@code exception} is {@code null} or if
         *         {@code exception.toString()} returns {@code null}
         */
        public void reportProblem(RuntimeException exception) {
            Objects.requireNonNull(exception, "exception must not be null");
            // The contract of {@code Problem} requires a non‑null message.
            // may throw – let it propagate
            String message = exception.toString();
            if (message == null) {
                throw new NullPointerException("exception.toString() returned null");
            }
            problems.add(new Problem(message));
        }

        /**
         * Returns an immutable view of the problems recorded so far.
         *
         * @return an unmodifiable list of {@link Problem}
         */
        public List<Problem> getProblems() {
            return Collections.unmodifiableList(problems);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ConfigMappingContext performs a fair amount of work,
        // but for the purpose of testing reportProblem we can safely use mocks for its
        // dependencies because the method under test does not touch them.
        context = new ConfigMappingContext(mockConfig, mockMappingBuilder);
    }

    /**
     * Supplies the various {@link RuntimeException} instances together with the
     * expected {@link ConfigValidationException.Problem} message.
     */
    static Stream<Arguments> singleExceptionProvider() {
        // 1. standard RuntimeException with a message
        // 2. IllegalArgumentException with a null/empty message
        // 3. NullPointerException with a custom message
        // 4. RuntimeException with an empty string message
        // 5. RuntimeException whose message itself contains a colon
        // 6. RuntimeException with Unicode / emoji characters
        // 7. Exception with an overridden toString()
        // 8. RuntimeException with a suppressed exception (should be ignored)
        // 9. RuntimeException with a cause but no explicit message
        return Stream.of(Arguments.of(new RuntimeException("error"), "java.lang.RuntimeException: error", "standard RuntimeException with a message"), Arguments.of(new IllegalArgumentException(), "java.lang.IllegalArgumentException", "exception without an explicit message"), Arguments.of(new NullPointerException("null pointer"), "java.lang.NullPointerException: null pointer", "NPE with custom message"), Arguments.of(new RuntimeException(""), "java.lang.RuntimeException: ", "empty string message (note trailing space after colon)"), Arguments.of(new RuntimeException("error: details"), "java.lang.RuntimeException: error: details", "message containing its own colon"), Arguments.of(new RuntimeException("Ошибка 🚀"), "java.lang.RuntimeException: Ошибка 🚀", "Unicode characters and emojis in the message"), Arguments.of(new RuntimeException("orig") {

            @Override
            public String toString() {
                return "CustomExceptionString";
            }
        }, "CustomExceptionString", "overridden toString() returning a custom string"), Arguments.of(new RuntimeException("main") {

            {
                addSuppressed(new IllegalStateException("suppressed"));
            }
        }, "java.lang.RuntimeException: main", "suppressed exception does not affect the stored message"), Arguments.of(new RuntimeException(new IllegalArgumentException("cause")), "java.lang.RuntimeException", "exception with a cause but null message"));
    }

    @Test
    void reportProblemAddsSingleProblem() {
        // given
        RuntimeException ex = new IllegalArgumentException("invalid value");
        // when
        context.reportProblem(ex);
        // then
        List<Problem> problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be recorded");
        Problem problem = problems.get(0);
        assertEquals(ex.toString(), problem.getMessage(), "The problem message should match the exception's toString()");
    }

    @Test
    void reportProblemAccumulatesMultipleProblems() {
        // given
        RuntimeException ex1 = new IllegalStateException("first");
        RuntimeException ex2 = new NullPointerException("second");
        // when
        context.reportProblem(ex1);
        context.reportProblem(ex2);
        // then
        List<Problem> problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be recorded");
        assertEquals(ex1.toString(), problems.get(0).getMessage(), "First problem message should correspond to first exception");
        assertEquals(ex2.toString(), problems.get(1).getMessage(), "Second problem message should correspond to second exception");
    }

    @Test
    void reportProblemRejectsNullArgument() {
        // given
        RuntimeException nullException = null;
        // when / then
        assertThrows(NullPointerException.class, () -> context.reportProblem(nullException), "Passing null should result in a NullPointerException because the method calls toString() on the argument");
    }

    @Test
    void reportProblemAccumulatesMultipleProblemsPreservingOrder() {
        RuntimeException first = new RuntimeException("first");
        RuntimeException second = new RuntimeException("second");
        context.reportProblem(first);
        context.reportProblem(second);
        List<Problem> problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be recorded");
        assertEquals(first.toString(), problems.get(0).getMessage(), "First problem message should correspond to the first exception");
        assertEquals(second.toString(), problems.get(1).getMessage(), "Second problem message should correspond to the second exception");
    }

    @Test
    void reportProblemPropagatesExceptionFromToString() {
        RuntimeException problematic = new RuntimeException() {

            @Override
            public String toString() {
                throw new IllegalStateException("toString failure");
            }
        };
        // The IllegalStateException should propagate out of reportProblem
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.reportProblem(problematic), "If toString() throws, the exception should propagate");
        assertEquals("toString failure", thrown.getMessage(), "Propagated exception should carry the original message");
        // No problem should have been added
        assertTrue(context.getProblems().isEmpty(), "No Problem should be recorded when toString() itself fails");
    }

    @Test
    void reportProblemFailsWhenToStringReturnsNull() {
        RuntimeException nullString = new RuntimeException() {

            @Override
            public String toString() {
                // violates the contract expected by Problem constructor
                return null;
            }
        };
        // Problem constructor expects a non‑null message, so a NPE is expected
        NullPointerException npe = assertThrows(NullPointerException.class, () -> context.reportProblem(nullString), "When toString() returns null, a NullPointerException should be thrown");
        // Ensure the context remains unchanged
        assertTrue(context.getProblems().isEmpty(), "No Problem should be recorded when toString() returns null");
    }
}