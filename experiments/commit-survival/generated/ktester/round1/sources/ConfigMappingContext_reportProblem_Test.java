package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportProblem_Test {

    @Mock
    SmallRyeConfig // mocked dependency for the constructor
    mockConfig;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs three arguments; the maps can be empty for this test.
        Map<String, List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyNames = Collections.emptyMap();
        // Create a fresh context for each test to avoid cross‑test contamination.
        context = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context reference; not strictly required but keeps the test tidy.
        context = null;
    }

    private static Stream<Arguments> toStringVariantProvider() {
        return Stream.of(Arguments.of("RuntimeException with explicit message", new RuntimeException("boom"), "java.lang.RuntimeException: boom"), Arguments.of("RuntimeException with no message", new RuntimeException(), "java.lang.RuntimeException"), Arguments.of("RuntimeException constructed with null message", new RuntimeException((String) null), "java.lang.RuntimeException"), Arguments.of("RuntimeException with special characters in message", new RuntimeException("line1\nline2\tend"), "java.lang.RuntimeException: line1\nline2\tend"));
    }

    @Test
    void reportProblemAddsSingleProblem() {
        // given
        RuntimeException ex = new IllegalArgumentException("invalid value");
        // when
        context.reportProblem(ex);
        // then
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be recorded");
        assertEquals(ex.toString(), problems.get(0).getMessage(), "The problem message must match the exception's toString()");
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
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be recorded");
        assertEquals(ex1.toString(), problems.get(0).getMessage(), "First problem message must match first exception");
        assertEquals(ex2.toString(), problems.get(1).getMessage(), "Second problem message must match second exception");
    }

    /* --------------------------------------------------------------
     *  Null argument – the method dereferences the argument, so NPE is expected.
     * -------------------------------------------------------------- */
    @Test
    void reportProblemNullArgumentThrowsNPE() {
        // given
        RuntimeException nullException = null;
        // when / then
        assertThrows(NullPointerException.class, () -> context.reportProblem(nullException), "Calling reportProblem with null should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for different toString() variants.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toStringVariantProvider")
    void reportProblemToStringVariants(String description, RuntimeException exception, String expectedMessage) {
        // when
        context.reportProblem(exception);
        // then
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be recorded for variant: " + description);
        assertEquals(expectedMessage, problems.get(0).getMessage(), "Stored message should match the exception's toString() for variant: " + description);
    }

    /* --------------------------------------------------------------
     *  Tests for exceptional toString() implementations.
     * -------------------------------------------------------------- */
    @Test
    void reportProblemToStringThrowsExceptionIsPropagated() {
        // given – a RuntimeException whose toString() throws IllegalStateException
        RuntimeException problematic = new RuntimeException() {

            @Override
            public String toString() {
                throw new IllegalStateException("toString fail");
            }
        };
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.reportProblem(problematic), "Exception from overridden toString() should propagate");
        assertEquals("toString fail", thrown.getMessage(), "Propagated exception should retain original message");
    }

    @Test
    void reportProblemToStringReturnsNullLeadsToNPE() {
        // given – a RuntimeException whose toString() returns null
        RuntimeException nullToString = new RuntimeException() {

            @Override
            public String toString() {
                return null;
            }
        };
        // when / then
        assertThrows(NullPointerException.class, () -> context.reportProblem(nullToString), "Problem constructor receives null message and should throw NullPointerException");
    }
}
