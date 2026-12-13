package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Unit tests for {@link ConfigValidationException} and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    @Test
    public void testSingleProblemMessageFormatting() {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("single problem");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{problem});

        // The message should start with the fixed prefix
        String expectedPrefix = "Configuration validation failed:";
        assertTrue(ex.getMessage().startsWith(expectedPrefix));

        // It should contain a line separator and a tab before the problem message
        String lineSep = System.lineSeparator();
        String expectedDetail = lineSep + "\t" + "single problem";
        assertTrue(ex.getMessage().contains(expectedDetail));

        // Problem count should be 1 and the problem should be retrievable
        assertEquals(1, ex.getProblemCount());
        assertSame(problem, ex.getProblem(0));
    }

    @Test
    public void testMultipleProblemsMessageFormatting() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second");
        ConfigValidationException.Problem p3 = new ConfigValidationException.Problem("third");

        ConfigValidationException ex = new ConfigValidationException(
                new ConfigValidationException.Problem[]{p1, p2, p3});

        // Verify problem count
        assertEquals(3, ex.getProblemCount());

        // Build expected message manually
        StringBuilder expected = new StringBuilder();
        expected.append("Configuration validation failed").append(':');
        String lineSep = System.lineSeparator();
        expected.append(lineSep).append("\t").append("first");
        expected.append(lineSep).append("\t").append("second");
        expected.append(lineSep).append("\t").append("third");

        assertEquals(expected.toString(), ex.getMessage());

        // Verify each problem can be accessed by index
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));
        assertSame(p3, ex.getProblem(2));
    }

    @Test
    public void testProblemGetMessageAndException() {
        // Problem created with a simple message – no underlying exception
        ConfigValidationException.Problem simple = new ConfigValidationException.Problem("simple message");
        assertEquals("simple message", simple.getMessage());
        assertFalse(simple.getException().isPresent());

        // Problem created with a RuntimeException – should expose that exception
        RuntimeException cause = new IllegalArgumentException("illegal argument");
        ConfigValidationException.Problem withException = new ConfigValidationException.Problem(cause);
        assertEquals("illegal argument", withException.getMessage());

        Optional<RuntimeException> opt = withException.getException();
        assertTrue(opt.isPresent());
        assertSame(cause, opt.get());
    }

    @Test
    public void testProblemArrayNoProblemsConstant() {
        // The NO_PROBLEMS constant should be an empty array
        assertNotNull(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ConfigValidationException.Problem.NO_PROBLEMS.length);

        // Using the constant should not cause any NPEs when constructing the exception
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ex.getProblemCount());

        // Message should contain only the prefix and no trailing line separators
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test
    public void testConstructorThrowsWhenProblemArrayContainsNull() {
        ConfigValidationException.Problem[] arrayWithNull = new ConfigValidationException.Problem[]{
                new ConfigValidationException.Problem("valid"),
                null,
                new ConfigValidationException.Problem("another")
        };

        try {
            new ConfigValidationException(arrayWithNull);
            fail("Expected an exception due to null element in problems array");
        } catch (RuntimeException e) {
            // The exact exception type is defined by Assert.checkNotNullArrayParam.
            // We assert that the message mentions the parameter name "problems".
            String msg = e.getMessage();
            assertThat(msg, containsString("problems"));
        }
    }

    @Test
    public void testGetProblemIndexOutOfBounds() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("only one");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});

        try {
            ex.getProblem(1); // out of bounds
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
