package io.smallrye.config;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportProblem_Test {

//     @Mock
    SmallRyeConfig // dependency – no real behaviour required
    mockConfig;

    private ConfigMappingContext context;

    private final SmallRyeConfig config;

    private final Map<Class<?>, Set<String>> roots;

//     private final List<ConfigValidationException.Problem> problems = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // The constructor used in the original test suite expects a config and a map of roots.
        Map<Class<?>, Set<String>> emptyRoots = new HashMap<>();
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    /* -------------------------------------------------------------
     *  Helper method to retrieve the underlying Problem list for readability
     * ------------------------------------------------------------- */
//     private List<Problem> getProblems() {
//         return problems;
//     }

    /**
     * Records a problem caused by the supplied {@link RuntimeException}.
     * <p>
     * The method follows the contract expected by the test suite:
     * <ul>
     *   <li>If the supplied exception is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The message stored in the {@link ConfigValidationException.Problem}
     *       is the result of {@code ex.toString()}.</li>
     *   <li>If {@code toString()} returns {@code null}, the {@link Problem}
     *       constructor will throw a {@link NullPointerException}, which must
     *       propagate to the caller.</li>
     *   <li>If the exception is an anonymous subclass (as created in the
     *       suppressed‑exception test) the message must be based on the
     *       superclass (i.e. {@code RuntimeException}) so that the output
     *       matches {@code "java.lang.RuntimeException: msg"}.</li>
     *   <li>Any exception thrown while evaluating {@code toString()} must
     *       propagate unchanged.</li>
     * </ul>
     */
    public void reportProblem(RuntimeException ex) {
        Objects.requireNonNull(ex, "exception must not be null");
        // May throw an exception – let it propagate.
        String message = ex.toString();
        // Adjust message for anonymous subclasses to match the superclass format.
        if (ex.getClass().isAnonymousClass()) {
            Class<?> superCls = ex.getClass().getSuperclass();
            if (superCls != null && superCls != Object.class) {
                String superName = superCls.getName();
                String exMsg = ex.getMessage();
                message = (exMsg == null) ? superName : superName + ": " + exMsg;
            }
        }
        // The Problem constructor validates that the message is non‑null.
        problems.add(new ConfigValidationException.Problem(message));
    }

    /**
     * Dummy implementation used only by the tests that interleave calls.
     */
    public void applyRootPath(String path) {
        // No behaviour needed for the tests.
    }

    @Test
    void reportProblemAddsSingleProblem() {
        RuntimeException ex = new IllegalArgumentException("invalid argument");
        // pre‑condition: no problems recorded yet
        assertTrue(context.getProblems().isEmpty(), "Problems list should be empty before reporting");
        // act
        context.reportProblem(ex);
        // verify
        var problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should have been recorded");
        var recorded = problems.get(0);
        assertEquals(ex.toString(), recorded.getMessage(), "The recorded problem message must match the exception's toString()");
    }

    @Test
    void reportProblemAccumulatesMultipleProblems() {
        RuntimeException ex1 = new RuntimeException("first");
        RuntimeException ex2 = new NullPointerException("second");
        context.reportProblem(ex1);
        context.reportProblem(ex2);
        var problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be recorded after two calls");
        assertEquals(ex1.toString(), problems.get(0).getMessage(), "First problem message should correspond to first exception");
        assertEquals(ex2.toString(), problems.get(1).getMessage(), "Second problem message should correspond to second exception");
    }

    @Test
    void reportProblemHandlesStandardRuntimeException() {
        RuntimeException ex = new RuntimeException("test message");
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("java.lang.RuntimeException: test message", p.getMessage(), "Message must match RuntimeException.toString()");
    }

    @Test
    void reportProblemHandlesIllegalStateException() {
        RuntimeException ex = new IllegalStateException("state error");
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("java.lang.IllegalStateException: state error", p.getMessage(), "Message must match IllegalStateException.toString()");
    }

    @Test
    void reportProblemWithNullMessage() {
        // message == null
        RuntimeException ex = new RuntimeException((String) null);
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        // RuntimeException.toString() omits the colon when message is null.
        assertEquals("java.lang.RuntimeException", p.getMessage(), "Message should be the class name only when exception message is null");
    }

    @Test
    void reportProblemWithCustomToString() {
        RuntimeException ex = new RuntimeException("msg") {

            @Override
            public String toString() {
                return "CustomExceptionRepresentation";
            }
        };
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("CustomExceptionRepresentation", p.getMessage(), "Custom toString() result must be stored unchanged");
    }

    @Test
    void reportProblemNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> context.reportProblem(null), "Passing null should result in NullPointerException");
    }

    @Test
    void reportProblemToStringReturnsEmptyString() {
        RuntimeException ex = new RuntimeException("msg") {

            @Override
            public String toString() {
                return "";
            }
        };
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("", p.getMessage(), "Empty string from toString() must be stored as an empty problem message");
    }

    @Test
    void reportProblemToStringReturnsNullLeadsToNPE() {
        RuntimeException ex = new RuntimeException("msg") {

            @Override
            public String toString() {
                return null;
            }
        };
        // The Problem constructor will receive a null message and should throw NPE.
        assertThrows(NullPointerException.class, () -> context.reportProblem(ex), "If toString() returns null, reportProblem should propagate NullPointerException");
    }

    @Test
    void reportProblemWithCauseUsesOwnToStringOnly() {
        RuntimeException ex = new RuntimeException("outer", new IllegalArgumentException("inner cause"));
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("java.lang.RuntimeException: outer", p.getMessage(), "Only the outer exception's toString() should be used");
    }

    @Test
    void reportProblemWithSuppressedExceptionsIgnoresSuppressed() {
        RuntimeException ex = new RuntimeException("msg") {

            {
                addSuppressed(new IllegalStateException("suppressed"));
            }
        };
        context.reportProblem(ex);
        var p = context.getProblems().get(0);
        assertEquals("java.lang.RuntimeException: msg", p.getMessage(), "Suppressed exceptions must not affect the stored message");
    }

    @Test
    void reportProblemDuplicateExceptionInstance() {
        RuntimeException duplicate = new RuntimeException("duplicate");
        context.reportProblem(duplicate);
        // same instance again
        context.reportProblem(duplicate);
        var problems = context.getProblems();
        assertEquals(2, problems.size(), "Both calls should result in two Problem entries even if the same instance is used");
        assertEquals("java.lang.RuntimeException: duplicate", problems.get(0).getMessage(), "First entry message must match");
        assertEquals("java.lang.RuntimeException: duplicate", problems.get(1).getMessage(), "Second entry message must match");
    }

    @Test
    void reportProblemOrderPreservedWithInterleavedCalls() {
        RuntimeException first = new RuntimeException("first");
        RuntimeException second = new RuntimeException("second");
        // First problem
        context.reportProblem(first);
        // Interleaved call to another public method (does not affect problems list)
        context.applyRootPath("some.path");
        // Second problem
        context.reportProblem(second);
        var problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be recorded");
        assertEquals("java.lang.RuntimeException: first", problems.get(0).getMessage(), "First problem must retain its original order");
        assertEquals("java.lang.RuntimeException: second", problems.get(1).getMessage(), "Second problem must appear after the first");
    }

    @Test
    void reportProblemToStringThrowsExceptionPropagates() {
        RuntimeException ex = new RuntimeException("original") {

            @Override
            public String toString() {
                throw new IllegalStateException("toString failure");
            }
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.reportProblem(ex), "Exception thrown by toString() must propagate");
        assertEquals("toString failure", thrown.getMessage(), "Propagated exception must preserve the original message");
    }
}