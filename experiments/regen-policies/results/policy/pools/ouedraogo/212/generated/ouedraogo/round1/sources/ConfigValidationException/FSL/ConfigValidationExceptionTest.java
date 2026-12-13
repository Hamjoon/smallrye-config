package io.smallrye.config;

import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.common.constraint.Assert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Optional;

/**
 * Comprehensive tests for {@link ConfigValidationException} and its nested {@link Problem} class.
 */
public class ConfigValidationExceptionTest {

    // -----------------------------------------------------------------------
    // Tests for the Problem inner class
    // -----------------------------------------------------------------------

    @Test
    public void problemMessageConstructor_shouldStoreMessageAndNoException() {
        String msg = "invalid configuration value";
        Problem p = new Problem(msg);

        assertEquals("Message should be stored as‑is", msg, p.getMessage());
        assertFalse("Exception should be empty", p.getException().isPresent());
    }

    @Test
    public void problemExceptionConstructor_shouldExtractMessageAndExposeException() {
        RuntimeException cause = new IllegalArgumentException("illegal argument");
        Problem p = new Problem(cause);

        assertEquals("Message should be taken from exception", "illegal argument", p.getMessage());
        Optional<RuntimeException> opt = p.getException();
        assertTrue("Exception should be present", opt.isPresent());
        assertSame("Returned exception should be the original one", cause, opt.get());
    }

    @Test
    public void problemNoProblemsConstant_shouldBeEmptyArray() {
        assertNotNull("NO_PROBLEMS should not be null", Problem.NO_PROBLEMS);
        assertEquals("NO_PROBLEMS should have length 0", 0, Problem.NO_PROBLEMS.length);
    }

    // -----------------------------------------------------------------------
    // Tests for ConfigValidationException constructor and message building
    // -----------------------------------------------------------------------

    @Test
    public void constructor_withMultipleProblems_buildsCorrectMessage() {
        Problem p1 = new Problem("first problem");
        Problem p2 = new Problem("second problem");
        Problem p3 = new Problem(new RuntimeException("third problem"));

        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p1, p2, p3});

        // Expected message format:
        // Configuration validation failed:
        // \tfirst problem
        // \tsecond problem
        // \tthird problem
        String lineSep = System.lineSeparator();
        String expected = new StringBuilder()
                .append("Configuration validation failed:")
                .append(lineSep).append("\t").append(p1.getMessage())
                .append(lineSep).append("\t").append(p2.getMessage())
                .append(lineSep).append("\t").append(p3.getMessage())
                .toString();

        assertEquals("Exception message should list all problem messages", expected, ex.getMessage());
    }

    @Test
    public void constructor_withEmptyProblemArray_hasOnlyBaseMessage() {
        ConfigValidationException ex = new ConfigValidationException(Problem.NO_PROBLEMS);
        assertEquals("Message should contain only the base text when no problems are present",
                "Configuration validation failed:", ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_withNullProblemInArray_throwsException() {
        // The Assert.checkNotNullArrayParam used inside list() should throw NPE for a null element.
        Problem[] arrayWithNull = new Problem[]{new Problem("valid"), null};
        new ConfigValidationException(arrayWithNull);
    }

    // -----------------------------------------------------------------------
    // Tests for accessor methods
    // -----------------------------------------------------------------------

    @Test
    public void getProblems_returnsOriginalArrayReference() {
        Problem[] problems = new Problem[]{new Problem("a"), new Problem("b")};
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertSame("getProblems should return the exact array passed to the constructor", problems, ex.getProblems());
    }

    @Test
    public void getProblemCount_returnsArrayLength() {
        Problem[] problems = new Problem[]{new Problem("one"), new Problem("two"), new Problem("three")};
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals("Problem count should match the length of the problems array", problems.length, ex.getProblemCount());
    }

    @Test
    public void getProblem_byIndex_returnsCorrespondingProblem() {
        Problem p1 = new Problem("alpha");
        Problem p2 = new Problem("beta");
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p1, p2});

        assertSame("Index 0 should return first problem", p1, ex.getProblem(0));
        assertSame("Index 1 should return second problem", p2, ex.getProblem(1));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void getProblem_invalidIndex_throwsException() {
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{new Problem("only")});
        // Accessing index 1 when only one element exists should throw.
        ex.getProblem(1);
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -----------------------------------------------------------------------

    @Test
    public void exceptionMessage_containsAllProblemMessages_usingHamcrest() {
        Problem p1 = new Problem("msg1");
        Problem p2 = new Problem("msg2");
        ConfigValidationException ex = new ConfigValidationException(new Problem[]{p1, p2});

        assertThat(ex.getMessage(), allOf(
                containsString("msg1"),
                containsString("msg2"),
                startsWith("Configuration validation failed:")
        ));
    }
}
