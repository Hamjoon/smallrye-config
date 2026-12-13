package io.smallrye.config;

import org.junit.Test;

import java.io.Serializable;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConfigValidationExceptionTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private static ConfigValidationException.Problem problem(String msg) {
        return new ConfigValidationException.Problem(msg);
    }

    /* ----------------------------------------------------------------------
     * Tests for ConfigValidationException constructors and message generation
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorWithSingleProblem_buildsCorrectMessage() {
        ConfigValidationException.Problem p = problem("first problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});

        // The message should start with the fixed prefix and contain the problem message on a new line.
        String expectedPrefix = "Configuration validation failed:";
        assertTrue("Message should start with the prefix", ex.getMessage().startsWith(expectedPrefix));

        // There should be exactly one problem line after the prefix.
        String[] lines = ex.getMessage().split(System.lineSeparator());
        assertEquals("There should be two lines (prefix + one problem)", 2, lines.length);
        assertEquals("\tfirst problem", lines[1]);
    }

    @Test
    public void constructorWithMultipleProblems_buildsCorrectMessage() {
        ConfigValidationException.Problem p1 = problem("first");
        ConfigValidationException.Problem p2 = problem("second");
        ConfigValidationException.Problem p3 = problem("third");

        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p1, p2, p3});

        String[] lines = ex.getMessage().split(System.lineSeparator());
        // line 0 = prefix, lines 1‑3 = problem messages
        assertEquals("There should be four lines (prefix + three problems)", 4, lines.length);
        assertEquals("\tfirst", lines[1]);
        assertEquals("\tsecond", lines[2]);
        assertEquals("\tthird", lines[3]);
    }

    @Test
    public void constructorWithEmptyArray_producesOnlyPrefix() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);

        // Only the prefix and the trailing ':' should be present.
        assertEquals("Configuration validation failed:", ex.getMessage());
        assertEquals(0, ex.getProblemCount());
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullArray_throwsNullPointerException() {
        // The implementation calls list(null) which dereferences the array, causing NPE.
        new ConfigValidationException(null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithArrayContainingNull_throwsNullPointerException() {
        ConfigValidationException.Problem[] arr = new ConfigValidationException.Problem[]{problem("ok"), null};
        new ConfigValidationException(arr);
    }

    /* ----------------------------------------------------------------------
     * Tests for getProblemCount()
     * ---------------------------------------------------------------------- */

    @Test
    public void getProblemCount_returnsArrayLength() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[]{
                problem("a"), problem("b"), problem("c")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals(3, ex.getProblemCount());
    }

    @Test
    public void getProblemCount_zeroWhenNoProblems() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ex.getProblemCount());
    }

    /* ----------------------------------------------------------------------
     * Tests for getProblem(int)
     * ---------------------------------------------------------------------- */

    @Test
    public void getProblem_validIndex_returnsCorrectProblem() {
        ConfigValidationException.Problem p1 = problem("one");
        ConfigValidationException.Problem p2 = problem("two");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p1, p2});

        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_negativeIndex_throwsException() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{problem("x")});
        ex.getProblem(-1);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_indexEqualToSize_throwsException() {
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{problem("x")});
        ex.getProblem(1); // size is 1, valid indices are 0
    }

    /* ----------------------------------------------------------------------
     * Tests for the inner static class Problem
     * ---------------------------------------------------------------------- */

    @Test
    public void problemConstructor_setsMessage() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("my message");
        assertEquals("my message", p.getMessage());
    }

    @Test
    public void problemNoExceptionField_isNull() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("msg");
        // getException() is package‑private; we can access it because the test lives in the same package.
        Optional<RuntimeException> maybe = p.getException();
        assertFalse("Exception should be absent for string‑based constructor", maybe.isPresent());
    }

    @Test
    public void problemStaticNoProblemsArray_isEmpty() {
        assertNotNull("NO_PROBLEMS constant must not be null", ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals("NO_PROBLEMS should be an empty array", 0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }
}
