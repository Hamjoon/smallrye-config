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
 */
public class ConfigValidationExceptionTest {

    /* ---------------------------------------------------------------------- */
    /*  Public method extraction (for reference)                              */
    /* ---------------------------------------------------------------------- */
    // public ConfigValidationException(Problem[] problems)
    // public int getProblemCount()
    // public Problem getProblem(int index)
    // public static final class Problem implements Serializable {
    //     public static final Problem[] NO_PROBLEMS;
    //     public Problem(String message);
    //     public String getMessage();
    // }

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesExceptionMessage() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem[] problems = new Problem[] { p1, p2 };

        ConfigValidationException ex = new ConfigValidationException(problems);

        // verify stored problems
        assertEquals(2, ex.getProblemCount());
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));

        // verify exception message format
        String expected = "Configuration validation failed:" +
                System.lineSeparator() + "\tfirst problem" +
                System.lineSeparator() + "\tsecond problem";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void testEmptyProblemsArray() {
        Problem[] empty = Problem.NO_PROBLEMS;
        ConfigValidationException ex = new ConfigValidationException(empty);

        assertEquals(0, ex.getProblemCount());
        // No trailing line separator should be present
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullArrayThrowsNPE() {
        new ConfigValidationException(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorArrayWithNullElementThrowsNPE() {
        Problem[] problems = new Problem[] { new Problem("valid"), null };
        new ConfigValidationException(problems);
    }

    @Test
    public void testProblemMessageConstructor() {
        Problem p = new Problem("a simple message");
        assertEquals("a simple message", p.getMessage());

        // getException() is package‑private, but the test resides in the same package
        Optional<RuntimeException> opt = p.getException();
        assertFalse(opt.isPresent());
    }

    @Test
    public void testProblemRuntimeExceptionConstructor() {
        RuntimeException cause = new RuntimeException("runtime cause");
        // package‑private constructor, accessible because test is in the same package
        Problem p = new ConfigValidationException.Problem(cause);

        assertEquals("runtime cause", p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemNoProblemsConstant() {
        assertNotNull(Problem.NO_PROBLEMS);
        assertEquals(0, Problem.NO_PROBLEMS.length);
    }

    @Test
    public void testProblemWithNullMessage() {
        Problem p = new Problem((String) null);
        assertNull(p.getMessage());
        assertFalse(p.getException().isPresent());
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemInvalidIndexThrowsException() {
        Problem[] problems = new Problem[] { new Problem("only one") };
        ConfigValidationException ex = new ConfigValidationException(problems);
        ex.getProblem(1); // out of bounds
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case checks                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMessageContainsSystemLineSeparator() {
        Problem p = new Problem("msg");
        ConfigValidationException ex = new ConfigValidationException(new Problem[] { p });
        assertThat(ex.getMessage(), containsString(System.lineSeparator()));
        assertThat(ex.getMessage(), startsWith("Configuration validation failed:"));
        assertThat(ex.getMessage(), endsWith("\tmsg"));
    }

    @Test
    public void testMultipleProblemsMessageFormatting() {
        Problem[] problems = new Problem[] {
                new Problem("alpha"),
                new Problem("beta"),
                new Problem("gamma")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        String[] lines = ex.getMessage().split(System.lineSeparator());
        // first line is the header
        assertEquals("Configuration validation failed:", lines[0]);
        // subsequent lines start with a tab and contain the problem message
        assertEquals("\talpha", lines[1]);
        assertEquals("\tbeta", lines[2]);
        assertEquals("\tgamma", lines[3]);
    }
}
