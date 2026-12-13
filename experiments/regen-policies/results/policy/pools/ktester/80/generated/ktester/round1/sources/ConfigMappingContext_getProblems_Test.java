package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getProblems_Test {

    /**
     * Mocked configuration used only to satisfy the constructor contract.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * Instance under test.
     */
    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // An empty roots map is sufficient – the constructor will not try to
        // construct any mapping objects and therefore does not need any real
        // configuration sources or converters.
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        // Create the context with the mocked config and the empty roots map.
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        context = null;
    }

    /**
     * Extracts the error message from a {@code Problem} instance.
     * The {@code Problem} class does not expose a public API in this test
     * suite, therefore we use reflection to call a possible {@code getMessage()}
     * method or fall back to {@code toString()}.
     */
    private static String getProblemMessage(Object problem) {
        try {
            Method m = problem.getClass().getMethod("getMessage");
            Object result = m.invoke(problem);
            return result == null ? null : result.toString();
        } catch (Exception ignored) {
            // No getMessage() – use toString as a best‑effort fallback.
            return problem.toString();
        }
    }

    @Test
    @DisplayName("getProblems() should return an empty list for a fresh context")
    void testGetProblemsInitiallyEmpty() {
        assertNotNull(context.getProblems(), "Problems list must never be null");
        assertTrue(context.getProblems().isEmpty(), "A newly created ConfigMappingContext should have no problems");
    }

    @Test
    @DisplayName("reportProblem(RuntimeException) should add a problem to the list")
    void testReportProblemAddsProblem() {
        // Pre‑condition: list is empty
        assertTrue(context.getProblems().isEmpty(), "Pre‑condition failed – list not empty");
        // Act: report a problem
        RuntimeException problem = new RuntimeException("test problem");
        context.reportProblem(problem);
        // Assert: list now contains exactly one entry
        assertEquals(1, context.getProblems().size(), "After reporting a problem the list should contain one entry");
        // The actual Problem instance type is internal; we only verify that it is not null.
        assertNotNull(context.getProblems().get(0), "Stored problem should not be null");
    }

    @Test
    @DisplayName("reportProblem should store a Problem whose message matches the exception")
    void testReportSingleProblemMessage() {
        RuntimeException ex = new RuntimeException("test error");
        context.reportProblem(ex);
        List<?> problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be stored");
        Object problem = problems.get(0);
        assertNotNull(problem, "Stored problem must not be null");
        String message = getProblemMessage(problem);
        assertEquals("test error", message, "Problem message should match the exception message");
    }

    @Test
    @DisplayName("reportProblem called multiple times stores problems in insertion order")
    void testReportMultipleProblemsOrder() {
        RuntimeException first = new RuntimeException("first error");
        RuntimeException second = new RuntimeException("second error");
        context.reportProblem(first);
        context.reportProblem(second);
        List<?> problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be stored");
        String firstMsg = getProblemMessage(problems.get(0));
        String secondMsg = getProblemMessage(problems.get(1));
        assertEquals("first error", firstMsg, "First problem message should be 'first error'");
        assertEquals("second error", secondMsg, "Second problem message should be 'second error'");
    }

    @Test
    @DisplayName("The list returned by getProblems() is mutable and reflects external modifications")
    void testListMutabilityExternalModification() {
        // Add a problem via the public API first.
        context.reportProblem(new RuntimeException("initial"));
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> external = (List<ConfigValidationException.Problem>) context.getProblems();
        int sizeBefore = external.size();
        // Add a mocked Problem directly to the returned list.
        ConfigValidationException.Problem mockedProblem = Mockito.mock(ConfigValidationException.Problem.class);
        external.add(mockedProblem);
        // The internal list should now reflect the added element.
        List<?> internal = context.getProblems();
        assertEquals(sizeBefore + 1, internal.size(), "Internal list size should increase after external addition");
        assertSame(mockedProblem, internal.get(internal.size() - 1), "The last element should be the one added externally");
    }

    @Test
    @DisplayName("Clearing the list obtained from getProblems() clears the internal state")
    void testListImmutabilityProtectionClear() {
        // Populate with two problems.
        context.reportProblem(new RuntimeException("one"));
        context.reportProblem(new RuntimeException("two"));
        assertEquals(2, context.getProblems().size(), "Setup: two problems should be present");
        // Clear the list via the reference returned by getProblems().
        List<?> list = context.getProblems();
        list.clear();
        // The internal list must now be empty.
        assertTrue(context.getProblems().isEmpty(), "Clearing the returned list should empty the internal problems list");
    }

    @Test
    @DisplayName("Successive calls to getProblems() return the same List instance")
    void testReferenceEquality() {
        List<?> firstCall = context.getProblems();
        List<?> secondCall = context.getProblems();
        assertSame(firstCall, secondCall, "Both calls should return the exact same List object (reference equality)");
    }
}
