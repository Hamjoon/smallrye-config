package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigValidationException}
 * and its nested {@link ConfigValidationException.Problem}.
 */
public class ConfigValidationExceptionTest {

    @Test
    public void testProblemMessageConstructor() {
        String msg = "missing property";
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(msg);

        assertEquals("Problem#getMessage() must return the supplied message", msg, problem.getMessage());
        assertFalse("Problem#getException() must be empty when constructed with a message", problem.getException().isPresent());
    }

    @Test
    public void testProblemExceptionConstructor() {
        RuntimeException cause = new IllegalArgumentException("invalid value");
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(cause);

        assertEquals("Problem#getMessage() must return the exception's message",
                cause.getMessage(), problem.getMessage());

        Optional<RuntimeException> opt = problem.getException();
        assertTrue("Problem#getException() must contain the original exception", opt.isPresent());
        assertSame("Problem#getException() must contain the exact same exception instance", cause, opt.get());
    }

    @Test
    public void testEmptyProblemsArray() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);

        // No problems -> count is zero
        assertEquals(0, ex.getProblemCount());

        // Message should contain only the header, no extra line separators
        String expected = "Configuration validation failed:";
        assertEquals("Exception message for empty problems", expected, ex.getMessage());
    }

    @Test
    public void testMultipleProblemsMessageFormatting() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first problem");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second problem");
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] { p1, p2 };

        ConfigValidationException ex = new ConfigValidationException(problems);

        // Verify problem count and retrieval
        assertEquals(2, ex.getProblemCount());
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));

        // Build expected message manually
        String lineSep = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("Configuration validation failed").append(':');
        sb.append(lineSep).append('\t').append(p1.getMessage());
        sb.append(lineSep).append('\t').append(p2.getMessage());
        String expectedMessage = sb.toString();

        assertEquals("Exception message must list all problem messages with proper separators",
                expectedMessage, ex.getMessage());
    }

    @Test
    public void testNullProblemInArrayThrows() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("valid"),
                null,
                new ConfigValidationException.Problem("another")
        };

        try {
            new ConfigValidationException(problems);
            fail("Expected NullPointerException due to null element in problems array");
        } catch (NullPointerException npe) {
            // The Assert.checkNotNullArrayParam implementation throws NPE with a message that
            // contains the parameter name and the offending index. Verify that we get such a message.
            String msg = npe.getMessage();
            assertNotNull("NPE message should not be null", msg);
            assertTrue("NPE message should mention the parameter name 'problems'",
                    msg.contains("problems"));
            assertTrue("NPE message should mention the index of the null element (1)",
                    msg.contains("1"));
        }
    }

    @Test
    public void testGetProblemOutOfBoundsThrowsArrayIndexException() {
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[] {
                new ConfigValidationException.Problem("only one")
        };
        ConfigValidationException ex = new ConfigValidationException(problems);

        try {
            ex.getProblem(5);
            fail("Expected ArrayIndexOutOfBoundsException when accessing invalid index");
        } catch (ArrayIndexOutOfBoundsException aioob) {
            // expected
        }
    }
}
