package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValidationExceptionTest {

    /* --------------------------------------------------------------------
     * Public API of ConfigValidationException
     * --------------------------------------------------------------------
     *  - ConfigValidationException(Problem[] problems)
     *  - int getProblemCount()
     *  - Problem getProblem(int index)
     *
     * Public API of ConfigValidationException.Problem
     *  - Problem(String message)
     *  - String getMessage()
     * -------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesExceptionMessage() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("first problem");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("second problem");
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[]{p1, p2};

        ConfigValidationException ex = new ConfigValidationException(problems);

        // basic behaviour
        assertEquals(2, ex.getProblemCount());
        assertSame(p1, ex.getProblem(0));
        assertSame(p2, ex.getProblem(1));

        // message formatting (including line separators and tabs)
        String expectedMessage = "Configuration validation failed:" + System.lineSeparator()
                + "\tfirst problem" + System.lineSeparator()
                + "\tsecond problem";
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    public void testConstructorWithEmptyProblems() {
        ConfigValidationException ex = new ConfigValidationException(ConfigValidationException.Problem.NO_PROBLEMS);
        assertEquals(0, ex.getProblemCount());
        // when there are no problems the message ends after the colon
        assertEquals("Configuration validation failed:", ex.getMessage());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullArray() {
        // Passing a null array should trigger a NPE when the internal list method dereferences it
        new ConfigValidationException(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNullElement() {
        // The list() helper checks each element with Assert.checkNotNullArrayParam and throws
        // IllegalArgumentException for a null entry.
        ConfigValidationException.Problem[] problems = new ConfigValidationException.Problem[]{null};
        new ConfigValidationException(problems);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetProblemOutOfBounds() {
        ConfigValidationException.Problem p = new ConfigValidationException.Problem("only one");
        ConfigValidationException ex = new ConfigValidationException(new ConfigValidationException.Problem[]{p});
        // Index 1 does not exist – should throw the standard array bounds exception
        ex.getProblem(1);
    }

    @Test
    public void testProblemConstructorAndGetMessage() {
        String msg = "sample message";
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(msg);
        assertEquals(msg, problem.getMessage());
    }

    @Test
    public void testProblemConstructorWithNullMessage() {
        // The class allows a null message; getMessage() should simply return null
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem((String) null);
        assertNull(problem.getMessage());
    }
}
