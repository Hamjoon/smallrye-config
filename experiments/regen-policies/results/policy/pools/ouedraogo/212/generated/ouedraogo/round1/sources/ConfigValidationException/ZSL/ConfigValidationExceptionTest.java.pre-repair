package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.Optional;

/**
 * Comprehensive unit tests for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    @Test
    public void testMessageFormattingWithMultipleProblems() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("first problem"),
                new ConfigValidationException.Problem("second problem")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);

        String expected = "Configuration validation failed:" + System.lineSeparator()
                + "\tfirst problem" + System.lineSeparator()
                + "\tsecond problem";

        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void testMessageFormattingWithNoProblems() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[0];
        ConfigValidationException ex = new ConfigValidationException(problems);

        String expected = "Configuration validation failed:";
        assertEquals(expected, ex.getMessage());
    }

    @Test
    public void testGetProblemsReturnsOriginalArray() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("p1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("p2");
        ConfigValidationException.Problem[] original = new ConfigValidationException.Problem[] { p1, p2 };

        ConfigValidationException ex = new ConfigValidationException(original);
        ConfigValidationException.Problem[] returned = ex.getProblems();

        // The same reference should be returned (no defensive copy)
        assertSame(original, returned);
        assertArrayEquals(original, returned);
    }

    @Test
    public void testProblemCount() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("a"),
                new ConfigValidationException.Problem("b"),
                new ConfigValidationException.Problem("c")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertEquals(3, ex.getProblemCount());
    }

    @Test
    public void testGetProblemByIndex() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("only");
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] { p };
        ConfigValidationException ex = new ConfigValidationException(problems);
        assertSame(p, ex.getProblem(0));
    }

    @Test
    public void testProblemConstructorWithString() {
        String msg = "simple message";
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(msg);

        assertEquals(msg, problem.getMessage());
        assertFalse(problem.getException().isPresent());
    }

    @Test
    public void testProblemConstructorWithException() {
        RuntimeException cause = new RuntimeException("underlying cause");
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(cause);

        assertEquals(cause.getMessage(), problem.getMessage());

        Optional<RuntimeException> opt = problem.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemNoProblemsConstantIsEmptyArray() {
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorFailsWhenProblemArrayContainsNull() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("valid"),
                null
        };
        // The constructor should invoke Assert.checkNotNullArrayParam and throw IllegalArgumentException
        new ConfigValidationException(problems);
    }

    @Test
    public void testExceptionMessageContainsSystemLineSeparator() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("msg")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);
        // Ensure the line separator used in the message matches the platform's line separator
        assertThat(ex.getMessage(), containsString(System.lineSeparator()));
    }
}
