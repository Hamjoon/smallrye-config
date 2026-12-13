package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigValidationException}
 * and its nested {@link ConfigValidationException.Problem} class.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal construction with one or multiple problems.</li>
 *   <li>Message formatting performed by the private {@code list} method.</li>
 *   <li>Edge cases such as an empty problem array.</li>
 *   <li>Validation that {@code null} entries are rejected.</li>
 *   <li>Accessors {@code getProblemCount()} and {@code getProblem(int)}.</li>
 *   <li>Problem constructors (String and RuntimeException) and {@code getException()}.</li>
 *   <li>Behaviour when an invalid index is supplied to {@code getProblem(int)}.</li>
 * </ul>
 *
 * The test class resides in the same package as the class under test,
 * allowing access to the package‑private {@code Problem(RuntimeException)} constructor.
 */
public class ConfigValidationExceptionTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /**
     * Builds the expected exception message for the given array of problems
     * using the same algorithm as {@code ConfigValidationException.list(...)}.
     */
    private static String expectedMessage(Problem[] problems) {
        StringBuilder sb = new StringBuilder();
        sb.append("Configuration validation failed").append(':');
        for (Problem p : problems) {
            sb.append(System.lineSeparator()).append('\t').append(p.getMessage());
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigValidationException
    // -------------------------------------------------------------------------

    @Test
    public void constructor_withMultipleProblems_buildsCorrectMessageAndCount() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[]{p1, p2};

        ConfigValidationException ex = new ConfigValidationException(problems);

        // Verify the message built by the private list method
        assertEquals(expectedMessage(problems), ex.getMessage());

        // Verify problem count accessor
        assertEquals(2, ex.getProblemCount());

        // Verify individual problem retrieval
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));
    }

    @Test
    public void constructor_withEmptyProblemArray_hasOnlyBaseMessage() {
        Problem[] empty = new Problem[0];
        ConfigValidationException ex = new ConfigValidationException(empty);

        // No extra lines should be appended
        assertEquals("Configuration validation failed:", ex.getMessage());
        assertEquals(0, ex.getProblemCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_failsWhenProblemArrayContainsNull() {
        Problem[] problems = new Problem[]{new Problem("valid"), null};
        // The constructor should invoke Assert.checkNotNullArrayParam and throw
        new ConfigValidationException(problems);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_throwsWhenIndexOutOfRange() {
        Problem[] problems = new Problem[]{new Problem("only one")};
        ConfigValidationException ex = new ConfigValidationException(problems);
        ex.getProblem(5); // out of bounds
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigValidationException.Problem
    // -------------------------------------------------------------------------

    @Test
    public void problemStringConstructor_storesMessageAndHasNoException() {
        String msg = "something went wrong";
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(msg);

        assertEquals(msg, problem.getMessage());
        assertFalse(problem.getException().isPresent());
    }

    @Test
    public void problemRuntimeExceptionConstructor_capturesMessageAndException() {
        RuntimeException cause = new RuntimeException("runtime cause");
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(cause);

        // Message should be taken from the exception
        assertEquals(cause.getMessage(), problem.getMessage());

        // The optional should contain the original exception instance
        Optional<RuntimeException> opt = problem.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void problemSerializationId_isConstant() {
        // The serialVersionUID is a compile‑time constant; we just ensure the field exists.
        long uid = ConfigValidationException.Problem.class.getDeclaredField("serialVersionUID")
                .getLong(null);
        assertEquals(5984436393578154541L, uid);
    }

    @Test
    public void problemArrayConstant_NO_PROBLEMS_isEmpty() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    // -------------------------------------------------------------------------
    // Integration style test: ensure the exception message reflects the order of problems
    // -------------------------------------------------------------------------

    @Test
    public void exceptionMessage_preservesProblemOrderAndFormatting() {
        Problem p1 = new Problem("alpha");
        Problem p2 = new Problem("beta");
        Problem p3 = new Problem("gamma");
        Problem[] problems = new Problem[]{p1, p2, p3};

        ConfigValidationException ex = new ConfigValidationException(problems);
        String actual = ex.getMessage();

        // Build expected manually to double‑check order and separators
        StringBuilder expected = new StringBuilder();
        expected.append("Configuration validation failed").append(':');
        expected.append(System.lineSeparator()).append('\t').append("alpha");
        expected.append(System.lineSeparator()).append('\t').append("beta");
        expected.append(System.lineSeparator()).append('\t').append("gamma");

        assertEquals(expected.toString(), actual);
    }
}
